import { test } from "node:test";
import assert from "node:assert/strict";
import { decrypt, encrypt } from "./crypto";
import { BankClient, BankError } from "./client";
import { BANK_ACTIVE, BANK_CANCELLED, BANK_PAID, bankAmount, boliviaDate, clientStatusOf } from "./qr";

const KEY = "40A318B299F245C2B697176723088629";

test("decrypts the example of the bank specification", () => {
  assert.equal(decrypt("KJAzqjmwjxIOqVo5J3IH0/7fGmNdzuyszrlqexVSeos=", KEY), "1234");
});

test("encrypts with a random IV placed in front and decrypts back", () => {
  const a = encrypt("1234567890", KEY);
  const b = encrypt("1234567890", KEY);
  assert.notEqual(a, b);
  assert.equal(Buffer.from(a, "base64").length, 32);
  assert.equal(decrypt(a, KEY), "1234567890");
});

test("amounts and dates use the bank's format", () => {
  assert.equal(bankAmount(1250), 12.5);
  assert.equal(bankAmount(110), 1.1);
  assert.equal(bankAmount(5), 0.05);
  assert.equal(boliviaDate(Date.UTC(2026, 11, 6, 2, 0)), "2026-12-05");
  assert.equal(boliviaDate(Date.UTC(2026, 11, 6, 5, 0)), "2026-12-06");
});

test("bank status codes map to the app's statuses", () => {
  assert.equal(clientStatusOf(BANK_ACTIVE), "PENDING");
  assert.equal(clientStatusOf(BANK_PAID), "PAID");
  assert.equal(clientStatusOf(BANK_CANCELLED), "EXPIRED");
});

interface Call {
  url: string;
  method: string;
  headers: Record<string, string>;
  body?: Record<string, unknown>;
}

function fakeBank(handler: (call: Call) => { status?: number; body: unknown }) {
  const calls: Call[] = [];
  const fetchFn = (async (url: string, init: RequestInit) => {
    const call: Call = {
      url,
      method: String(init.method),
      headers: init.headers as Record<string, string>,
      body: init.body ? JSON.parse(String(init.body)) : undefined,
    };
    calls.push(call);
    const { status = 200, body } = handler(call);
    return new Response(JSON.stringify(body), { status });
  }) as unknown as typeof fetch;
  return { calls, fetchFn };
}

const config = {
  baseUrl: "https://bank.test/ApiGateway",
  user: "user",
  password: "secret",
  aesKey: KEY,
  account: "1234567890",
};

function normalHandler(call: Call) {
  if (call.url.endsWith("authenticate")) return { body: { token: "t1", responseCode: 0, message: "" } };
  if (call.url.endsWith("generateQR")) return { body: { qrId: "Q1", qrImage: "IMG", responseCode: 0, message: "" } };
  return { body: { responseCode: 0, message: "" } };
}

test("generateQr authenticates once, encrypts the credentials and the account, and reuses the token", async () => {
  const { calls, fetchFn } = fakeBank(normalHandler);
  const client = new BankClient(config, fetchFn);
  const request = { transactionId: "o1-1", amount: 12.5, description: "Pedido", dueDate: "2026-12-05" };
  assert.deepEqual(await client.generateQr(request), { qrId: "Q1", qrImage: "IMG" });
  await client.generateQr(request);
  assert.equal(calls.filter((c) => c.url.endsWith("authenticate")).length, 1);
  assert.equal(calls[0].url, "https://bank.test/ApiGateway/api/authentication/authenticate");
  assert.equal(decrypt(String(calls[0].body?.password), KEY), "secret");
  const generate = calls[1];
  assert.equal(generate.headers.Authorization, "Bearer t1");
  assert.equal(decrypt(String(generate.body?.accountCredit), KEY), "1234567890");
  assert.equal(generate.body?.amount, 12.5);
  assert.equal(generate.body?.singleUse, true);
  assert.equal(generate.body?.modifyAmount, false);
});

test("asks for a new token after it expires", async () => {
  const { calls, fetchFn } = fakeBank(normalHandler);
  let now = 0;
  const client = new BankClient(config, fetchFn, () => now);
  await client.cancelQr("Q1");
  now = 26 * 60_000;
  await client.cancelQr("Q1");
  assert.equal(calls.filter((c) => c.url.endsWith("authenticate")).length, 2);
});

test("a rejected token is renewed and the call retried once", async () => {
  let tokens = 0;
  const { calls, fetchFn } = fakeBank((call) => {
    if (call.url.endsWith("authenticate")) return { body: { token: `t${++tokens}`, responseCode: 0 } };
    return call.headers.Authorization === "Bearer t1" ? { status: 401, body: {} } : { body: { responseCode: 0 } };
  });
  await new BankClient(config, fetchFn).cancelQr("Q1");
  assert.equal(calls.length, 4);
});

test("a bank error code becomes a BankError with the bank's message", async () => {
  const { fetchFn } = fakeBank((call) =>
    call.url.endsWith("authenticate")
      ? { body: { token: "t1", responseCode: 0 } }
      : { body: { responseCode: 12, message: "QR already paid" } },
  );
  await assert.rejects(new BankClient(config, fetchFn).cancelQr("Q1"), (e: unknown) => {
    assert.ok(e instanceof BankError);
    assert.equal(e.code, 12);
    assert.equal(e.message, "QR already paid");
    return true;
  });
});

test("an unreachable bank becomes a BankError", async () => {
  const fetchFn = (async () => {
    throw new Error("network down");
  }) as unknown as typeof fetch;
  await assert.rejects(new BankClient(config, fetchFn).cancelQr("Q1"), BankError);
});

test("statusQr reads both spellings of the code and a payment as object or list", async () => {
  const payment = { qrId: "Q1", amount: 12.5, transactionId: "T9" };
  for (const body of [
    { statusQrCode: 1, payment: [payment], responseCode: 0 },
    { statusQRCode: 1, payment, responseCode: 0 },
  ]) {
    const { fetchFn } = fakeBank((call) =>
      call.url.endsWith("authenticate") ? { body: { token: "t", responseCode: 0 } } : { body },
    );
    const status = await new BankClient(config, fetchFn).statusQr("Q1");
    assert.equal(status.statusCode, 1);
    assert.equal(status.payment?.transactionId, "T9");
  }
});
