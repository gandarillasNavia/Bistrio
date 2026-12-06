import { getMessaging } from "firebase-admin/messaging";
import { getFirestore, FieldValue } from "firebase-admin/firestore";

export const STAFF_TOPIC = "staff";
const CHANNEL_ID = "orders";

export interface SentStore {
  tryCreate(key: string): Promise<boolean>;
  remove(key: string): Promise<void>;
}

export function firestoreSentStore(): SentStore {
  const col = () => getFirestore().collection("sentNotifications");
  return {
    async tryCreate(key) {
      try {
        await col().doc(key).create({ createdAt: Date.now() });
        return true;
      } catch (e) {
        if ((e as { code?: number }).code === 6) return false; // ALREADY_EXISTS
        throw e;
      }
    },
    async remove(key) {
      await col().doc(key).delete();
    },
  };
}

export async function sendOnce(key: string, send: () => Promise<void>, store: SentStore): Promise<boolean> {
  if (!(await store.tryCreate(key))) return false;
  try {
    await send();
  } catch (e) {
    await store.remove(key);
    throw e;
  }
  return true;
}

export function staffMessage(orderId: string, order: OrderNotificationData) {
  return {
    topic: STAFF_TOPIC,
    notification: { title: "Pedido pagado", body: `${order.customerName} · ${formatBolivianos(order.totalCents)}` },
    data: { orderId, type: "NEW_ORDER" },
    android: { priority: "high" as const, notification: { channelId: CHANNEL_ID } },
  };
}

export interface OrderNotificationData {
  customerId: string;
  customerName: string;
  totalCents: number;
}

export function formatBolivianos(cents: number): string {
  return `Bs ${(cents / 100).toFixed(2)}`;
}

export async function notifyStaffOfPaidOrder(orderId: string, order: OrderNotificationData): Promise<boolean> {
  return sendOnce(`${orderId}_NEW_ORDER`, async () => {
    await getMessaging().send(staffMessage(orderId, order));
  }, firestoreSentStore());
}

export function readyMessage(orderId: string, tokens: string[]) {
  return {
    tokens,
    notification: { title: "Tu pedido está listo", body: "Puedes pasar a recogerlo" },
    data: { orderId, type: "ORDER_READY" },
    android: { priority: "high" as const, notification: { channelId: CHANNEL_ID } },
  };
}

export async function notifyCustomerOrderReady(orderId: string, customerId: string): Promise<boolean> {
  return sendOnce(`${orderId}_ORDER_READY`, async () => {
    const userRef = getFirestore().doc(`users/${customerId}`);
    const user = await userRef.get();
    const tokens: string[] = user.data()?.fcmTokens ?? [];
    if (tokens.length === 0) return;
    const result = await getMessaging().sendEachForMulticast(readyMessage(orderId, tokens));
    const dead = tokens.filter((_, i) => !result.responses[i].success);
    if (dead.length > 0) {
      await userRef.update({
        fcmTokens: FieldValue.arrayRemove(...dead),
        lastModifiedAt: Date.now(),
        lastModifiedBy: "system",
      });
    }
  }, firestoreSentStore());
}
