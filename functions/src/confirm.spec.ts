import { test } from "node:test";
import assert from "node:assert/strict";
import { decidePayment } from "./confirm";

const pending = { status: "PENDING_PAYMENT", serverTotalCents: 1250 };

test("a payment with the right amount confirms a pending order", () => {
  assert.equal(decidePayment(pending, { amount: 12.5 }), "CONFIRMED");
});

test("a payment that was already registered is not confirmed twice", () => {
  assert.equal(decidePayment({ ...pending, paymentId: "T1" }, { amount: 12.5 }), "ALREADY_CONFIRMED");
});

test("a payment with another amount goes to review", () => {
  assert.equal(decidePayment(pending, { amount: 10 }), "TO_REVIEW");
});

test("a payment for a cancelled order goes to review, it is never discarded", () => {
  assert.equal(decidePayment({ ...pending, status: "CANCELLED" }, { amount: 12.5 }), "TO_REVIEW");
});

test("the amount is compared in cents without floating point errors", () => {
  assert.equal(decidePayment({ status: "PENDING_PAYMENT", serverTotalCents: 110 }, { amount: 1.1 }), "CONFIRMED");
});
