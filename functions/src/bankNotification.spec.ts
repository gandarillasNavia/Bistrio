import { test } from "node:test";
import assert from "node:assert/strict";
import { parseNotification } from "./bankNotification";

const payment = { qrId: "Q1", transactionId: "T1", amount: 1.2 };

test("accepts the payment as an object or as a list", () => {
  assert.equal(parseNotification({ payment })?.qrId, "Q1");
  assert.equal(parseNotification({ payment: [payment] })?.qrId, "Q1");
  assert.equal(parseNotification({ Payment: payment })?.qrId, "Q1");
});

test("rejects bodies without a usable payment", () => {
  for (const body of [null, "x", 3, {}, { payment: null }, { payment: {} }, { payment: [] }, { payment: { qrId: 5 } }]) {
    assert.equal(parseNotification(body), null);
  }
});
