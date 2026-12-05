import { getMessaging } from "firebase-admin/messaging";
import { getFirestore, FieldValue } from "firebase-admin/firestore";

export const STAFF_TOPIC = "staff";
const CHANNEL_ID = "orders";

export interface OrderNotificationData {
  customerId: string;
  customerName: string;
  totalCents: number;
}

export function formatBolivianos(cents: number): string {
  return `Bs ${(cents / 100).toFixed(2)}`;
}

/** Tells every staff device that a paid order arrived. */
export async function notifyStaffOfPaidOrder(orderId: string, order: OrderNotificationData): Promise<void> {
  await getMessaging().send({
    topic: STAFF_TOPIC,
    notification: { title: "Pedido pagado", body: `${order.customerName} · ${formatBolivianos(order.totalCents)}` },
    data: { orderId, type: "NEW_ORDER" },
    android: { notification: { channelId: CHANNEL_ID } },
  });
}

/** Tells the customer that the order is ready, on every device that has a token, and prunes the dead tokens. */
export async function notifyCustomerOrderReady(orderId: string, customerId: string): Promise<void> {
  const userRef = getFirestore().doc(`users/${customerId}`);
  const user = await userRef.get();
  const tokens: string[] = user.data()?.fcmTokens ?? [];
  if (tokens.length === 0) return;
  const result = await getMessaging().sendEachForMulticast({
    tokens,
    notification: { title: "Tu pedido está listo", body: "Puedes pasar a recogerlo" },
    data: { orderId, type: "ORDER_READY" },
    android: { notification: { channelId: CHANNEL_ID } },
  });
  const dead = tokens.filter((_, i) => !result.responses[i].success);
  if (dead.length > 0) {
    await userRef.update({
      fcmTokens: FieldValue.arrayRemove(...dead),
      lastModifiedAt: Date.now(),
      lastModifiedBy: "system",
    });
  }
}
