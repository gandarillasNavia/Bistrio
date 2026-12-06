import { test } from "node:test";
import assert from "node:assert/strict";
import { readyMessage, sendOnce, SentStore, staffMessage } from "./notifications";

function memoryStore(): SentStore & { keys: Set<string> } {
  const keys = new Set<string>();
  return {
    keys,
    async tryCreate(key) {
      if (keys.has(key)) return false;
      keys.add(key);
      return true;
    },
    async remove(key) {
      keys.delete(key);
    },
  };
}

test("the same order and kind is sent once even if the trigger runs twice", async () => {
  const store = memoryStore();
  let sent = 0;
  const send = async () => { sent++; };
  assert.equal(await sendOnce("o1_NEW_ORDER", send, store), true);
  assert.equal(await sendOnce("o1_NEW_ORDER", send, store), false);
  assert.equal(sent, 1);
});

test("another order is sent independently", async () => {
  const store = memoryStore();
  let sent = 0;
  const send = async () => { sent++; };
  await sendOnce("o1_NEW_ORDER", send, store);
  await sendOnce("o2_NEW_ORDER", send, store);
  assert.equal(sent, 2);
});

test("when sending fails the key is released so the retry sends it", async () => {
  const store = memoryStore();
  await assert.rejects(sendOnce("o1_NEW_ORDER", async () => { throw new Error("fcm down"); }, store));
  assert.equal(store.keys.size, 0);
  let sent = 0;
  assert.equal(await sendOnce("o1_NEW_ORDER", async () => { sent++; }, store), true);
  assert.equal(sent, 1);
});

test("the staff notice goes to the staff topic with the order id and the orders channel", () => {
  const m = staffMessage("o1", { customerId: "c", customerName: "Ana", totalCents: 4550 });
  assert.equal(m.topic, "staff");
  assert.equal(m.notification.body, "Ana · Bs 45.50");
  assert.deepEqual(m.data, { orderId: "o1", type: "NEW_ORDER" });
  assert.equal(m.android.notification.channelId, "orders");
  assert.equal(m.android.priority, "high");
});

test("the ready notice goes to the customer tokens and carries the order id so the app opens its tracking", () => {
  const m = readyMessage("o7", ["t1", "t2"]);
  assert.deepEqual(m.tokens, ["t1", "t2"]);
  assert.deepEqual(m.data, { orderId: "o7", type: "ORDER_READY" });
  assert.equal(m.android.notification.channelId, "orders");
  assert.equal(m.android.priority, "high");
});

test("the ready notice and the staff notice of the same order do not block each other", async () => {
  const store = memoryStore();
  let sent = 0;
  const send = async () => { sent++; };
  await sendOnce("o1_NEW_ORDER", send, store);
  await sendOnce("o1_ORDER_READY", send, store);
  assert.equal(sent, 2);
});
