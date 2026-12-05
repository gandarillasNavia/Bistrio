import { HttpsError, onCall, onRequest } from "firebase-functions/v2/https";
import { logger } from "firebase-functions/v2";
import { DocumentReference, getFirestore } from "firebase-admin/firestore";
import { bank } from "./bank";
import { BankError } from "./bank/client";
import { QR_VALIDITY_MS, bankAmount, boliviaDate, clientStatusOf, ClientPaymentStatus, BANK_PAID } from "./bank/qr";
import { confirmPayment, PAID_STATUSES } from "./confirm";
import { ProductData, OrderLine, serverTotal } from "./pricing";
import { parseNotification } from "./bankNotification";
import { BANK_SECRETS } from "./secrets";

const OPTIONS = { region: "us-central1", secrets: BANK_SECRETS } as const;

interface OrderRequest {
  orderId?: unknown;
}

async function ownOrder(auth: { uid: string } | undefined, data: OrderRequest) {
  if (!auth) throw new HttpsError("unauthenticated", "Sign in first");
  const orderId = typeof data?.orderId === "string" ? data.orderId : "";
  if (!orderId) throw new HttpsError("invalid-argument", "orderId is required");
  const ref = getFirestore().doc(`orders/${orderId}`);
  const snapshot = await ref.get();
  if (!snapshot.exists || snapshot.data()?.customerId !== auth.uid) {
    throw new HttpsError("permission-denied", "That order is not yours");
  }
  return { ref, orderId, order: snapshot.data()! };
}

function asHttpsError(e: unknown): HttpsError {
  if (e instanceof HttpsError) return e;
  if (e instanceof BankError) {
    logger.error("Bank error", { message: e.message, code: e.code });
    return new HttpsError("unavailable", "BANK_UNAVAILABLE");
  }
  logger.error("Unexpected payment error", e);
  return new HttpsError("internal", "INTERNAL");
}

async function currentServerTotal(lines: OrderLine[]): Promise<number> {
  const db = getFirestore();
  const snapshots = await db.getAll(...lines.map((line) => db.doc(`products/${line.productId}`)));
  const products = snapshots.map((s) => (s.exists ? (s.data() as ProductData) : undefined));
  return serverTotal(lines, products, Date.now());
}

export const createQrCharge = onCall(OPTIONS, async (request) => {
  try {
    const { ref, orderId, order } = await ownOrder(request.auth, request.data);
    if (order.status !== "PENDING_PAYMENT") throw new HttpsError("failed-precondition", "ORDER_NOT_PENDING");
    const chargeRef = getFirestore().doc(`qrCharges/${orderId}`);
    const now = Date.now();
    const existing = (await chargeRef.get()).data();
    if (existing && existing.expiresAt > now) {
      return { qrId: existing.qrId, qrImage: existing.qrImage, expiresAt: existing.expiresAt };
    }
    const totalCents = await currentServerTotal(order.items);
    if (totalCents <= 0) throw new HttpsError("failed-precondition", "ORDER_WITHOUT_TOTAL");
    const attempt = (existing?.attempt ?? 0) + 1;
    const expiresAt = now + QR_VALIDITY_MS;
    const { qrId, qrImage } = await bank().generateQr({
      transactionId: `${orderId}-${attempt}`,
      amount: bankAmount(totalCents),
      description: `Pedido ${orderId.slice(0, 8)}`,
      dueDate: boliviaDate(expiresAt),
    });
    await chargeRef.set({ qrId, qrImage, expiresAt, attempt, createdAt: now });
    await ref.update({
      qrId,
      qrExpiresAt: expiresAt,
      serverTotalCents: totalCents,
      totalMatches: totalCents === order.totalCents,
      lastModifiedAt: now,
      lastModifiedBy: "system",
    });
    return { qrId, qrImage, expiresAt };
  } catch (e) {
    throw asHttpsError(e);
  }
});

export const cancelQrCharge = onCall(OPTIONS, async (request) => {
  try {
    const { ref, order } = await ownOrder(request.auth, request.data);
    if (order.status === "CANCELLED") return { status: "CANCELLED" };
    if (order.status !== "PENDING_PAYMENT") return { status: "PAID" };
    if (order.qrId) {
      const status = await bank().statusQr(order.qrId);
      if (status.statusCode === BANK_PAID && status.payment) {
        await confirmPayment(ref, status.payment);
        return { status: "PAID" };
      }
      if (status.statusCode !== 9) await bank().cancelQr(order.qrId);
    }
    await markCancelled(ref);
    return { status: "CANCELLED" };
  } catch (e) {
    throw asHttpsError(e);
  }
});

async function markCancelled(ref: DocumentReference): Promise<void> {
  const now = Date.now();
  await ref.update({ status: "CANCELLED", cancelledAt: now, lastModifiedAt: now, lastModifiedBy: "system" });
}

export const verifyQrPayment = onCall(OPTIONS, async (request) => {
  try {
    const { ref, order } = await ownOrder(request.auth, request.data);
    const status = await verifiedStatus(ref, order);
    return { status };
  } catch (e) {
    throw asHttpsError(e);
  }
});

async function verifiedStatus(
  ref: DocumentReference,
  order: FirebaseFirestore.DocumentData,
): Promise<ClientPaymentStatus> {
  if (PAID_STATUSES.includes(order.status)) return "PAID";
  if (order.status === "CANCELLED") return "CANCELLED";
  if (!order.qrId) return "PENDING";
  const status = await bank().statusQr(order.qrId);
  if (status.statusCode === BANK_PAID && status.payment) {
    const result = await confirmPayment(ref, status.payment);
    return result === "TO_REVIEW" ? "PENDING" : "PAID";
  }
  return clientStatusOf(status.statusCode);
}

export const notifyQrPayment = onRequest(OPTIONS, async (req, res) => {
  const ok = { responseCode: 0, message: "" };
  try {
    const notified = parseNotification(req.body);
    if (!notified) {
      logger.warn("Bank notification without a usable payment");
      res.json(ok);
      return;
    }
    const orders = await getFirestore().collection("orders").where("qrId", "==", notified.qrId).limit(1).get();
    if (orders.empty) {
      logger.warn("Bank notification for an unknown QR", { qrId: notified.qrId });
      res.json(ok);
      return;
    }
    const status = await bank().statusQr(notified.qrId);
    if (status.statusCode === BANK_PAID && status.payment) {
      const result = await confirmPayment(orders.docs[0].ref, status.payment);
      logger.info("Bank notification processed", { qrId: notified.qrId, result });
    }
  } catch (e) {
    logger.error("Bank notification failed", { message: e instanceof Error ? e.message : String(e) });
  }
  res.json(ok);
});
