import { BankPayment } from "./bank/client";

export function parseNotification(body: unknown): BankPayment | null {
  if (typeof body !== "object" || body === null) return null;
  const raw = (body as { payment?: unknown; Payment?: unknown }).payment ?? (body as { Payment?: unknown }).Payment;
  const payment = Array.isArray(raw) ? raw[0] : raw;
  if (typeof payment !== "object" || payment === null) return null;
  const qrId = (payment as { qrId?: unknown }).qrId;
  if (typeof qrId !== "string" || qrId.length === 0) return null;
  return payment as BankPayment;
}
