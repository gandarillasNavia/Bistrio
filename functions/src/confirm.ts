import { DocumentReference, getFirestore } from "firebase-admin/firestore";
import { BankPayment } from "./bank/client";
import { StockData, stockAfterSale } from "./stock";

export type ConfirmResult = "CONFIRMED" | "ALREADY_CONFIRMED" | "TO_REVIEW";

export const PAID_STATUSES = ["CONFIRMED", "IN_PREPARATION", "READY", "DELIVERED"];

export function decidePayment(
  order: { status: string; serverTotalCents?: number; paymentId?: string },
  payment: Pick<BankPayment, "amount">,
): ConfirmResult {
  if (order.paymentId) return "ALREADY_CONFIRMED";
  const amountOk = Math.round(Number(payment.amount) * 100) === order.serverTotalCents;
  return order.status === "PENDING_PAYMENT" && amountOk ? "CONFIRMED" : "TO_REVIEW";
}

export async function confirmPayment(orderRef: DocumentReference, payment: BankPayment): Promise<ConfirmResult> {
  return getFirestore().runTransaction(async (tx) => {
    const order = (await tx.get(orderRef)).data();
    if (!order) return "TO_REVIEW";
    const decision = decidePayment(order as Parameters<typeof decidePayment>[0], payment);
    const paymentId = payment.transactionId ?? payment.qrId;
    const stamp = { lastModifiedAt: Date.now(), lastModifiedBy: "system" };
    if (decision === "CONFIRMED") {
      const db = getFirestore();
      const productRefs = order.items.map((i: { productId: string }) => db.doc(`products/${i.productId}`));
      const snapshots = await tx.getAll(...productRefs);
      const newStock = stockAfterSale(order.items, snapshots.map((s) => (s.exists ? (s.data() as StockData) : undefined)));
      newStock.forEach((stock, productId) => tx.update(db.doc(`products/${productId}`), { stock, ...stamp }));
      tx.update(orderRef, {
        status: "CONFIRMED",
        paymentId,
        paidAt: Date.now(),
        paidAmountCents: order.serverTotalCents,
        ...stamp,
      });
    } else if (decision === "TO_REVIEW") {
      tx.update(orderRef, { paymentToReview: true, paymentId, ...stamp });
    }
    return decision;
  });
}
