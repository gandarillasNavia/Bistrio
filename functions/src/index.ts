import { onDocumentCreated, onDocumentUpdated } from "firebase-functions/v2/firestore";
import { initializeApp } from "firebase-admin/app";
import { getFirestore } from "firebase-admin/firestore";
import { notifyCustomerOrderReady, notifyStaffOfPaidOrder } from "./notifications";
import { OrderLine, ProductData, serverTotal } from "./pricing";

initializeApp();

const REGION = "us-central1";

/**
 * Cross-checks the total the app sent against the prices stored in Firestore: the customer cannot set their own
 * price. The QR (HU-38) is generated from `serverTotalCents`. No notification here: a new order is still unpaid.
 */
export const onOrderCreated = onDocumentCreated({ document: "orders/{id}", region: REGION }, async (event) => {
  const order = event.data?.data();
  if (!order) return;
  const db = getFirestore();
  const lines: OrderLine[] = order.items;
  const snapshots = await db.getAll(...lines.map((line) => db.doc(`products/${line.productId}`)));
  const products = snapshots.map((s) => (s.exists ? (s.data() as ProductData) : undefined));
  const total = serverTotal(lines, products, Date.now());
  await event.data!.ref.update({
    serverTotalCents: total,
    totalMatches: total === order.totalCents,
  });
});

/** Sends the push notifications that depend on a status change. It only fires when `status` changes. */
export const onOrderUpdated = onDocumentUpdated({ document: "orders/{id}", region: REGION }, async (event) => {
  const before = event.data?.before.data();
  const after = event.data?.after.data();
  if (!before || !after || before.status === after.status) return;
  const orderId = event.params.id;
  if (after.status === "CONFIRMED") {
    await notifyStaffOfPaidOrder(orderId, after as never);
  } else if (after.status === "READY") {
    await notifyCustomerOrderReady(orderId, after.customerId);
  }
});
