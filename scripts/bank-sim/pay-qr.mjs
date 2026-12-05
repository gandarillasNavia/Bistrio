import { readFileSync } from 'node:fs';
import { encrypt } from './crypto.mjs';
import { readQrText } from './qr.mjs';

const BASE = (process.env.BANK_BASE_URL ?? 'https://apimktdesa.baneco.com.bo/ApiGateway/').replace(/\/?$/, '/');
const { BANK_USER, BANK_PASSWORD, BANK_AES_KEY, BANK_PAYER_ACCOUNT } = process.env;
const file = process.argv[2];

if (!file || !BANK_USER || !BANK_PASSWORD || !BANK_AES_KEY || !BANK_PAYER_ACCOUNT) {
  console.error('Uso: node pay-qr.mjs <qr.png>  (con BANK_USER, BANK_PASSWORD, BANK_AES_KEY y BANK_PAYER_ACCOUNT definidos)');
  process.exit(1);
}
if (!BASE.includes('apimktdesa')) {
  console.error('Este script solo se usa contra certificación (apimktdesa). Abortado.');
  process.exit(1);
}

async function call(path, body, token) {
  const res = await fetch(new URL(path, BASE), {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
    body: JSON.stringify(body),
  });
  const json = await res.json();
  if (!res.ok || (json.responseCode ?? 0) !== 0) throw new Error(`${path}: ${json.message ?? res.status}`);
  return json;
}

const { token } = await call('api/authentication/authenticate', {
  userName: BANK_USER,
  password: encrypt(BANK_PASSWORD, BANK_AES_KEY),
});
const hashQR = readQrText(readFileSync(file));
const data = await call('api/qrsimple/dataQR', { hashQR }, token);
console.log(`QR ${data.qrID}: ${data.beneficiaryName}, ${data.amount} ${data.currency}`);
const paid = await call('api/qrsimple/payQR', {
  hashQR,
  accountCode: encrypt(BANK_PAYER_ACCOUNT, BANK_AES_KEY),
  currency: data.currency,
  amount: data.amount,
  AMLData: { AMLSource: 'Prueba de certificación', AMLDestination: 'Pago de pedido de prueba' },
}, token);
console.log(`Pago simulado. Transacción del banco: ${paid.transactionId}`);
