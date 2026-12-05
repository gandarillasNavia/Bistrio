const BOLIVIA_OFFSET_MS = 4 * 3_600_000;
export const QR_VALIDITY_MS = 15 * 60_000;

export function bankAmount(cents: number): number {
  return Number((cents / 100).toFixed(2));
}

export function boliviaDate(millis: number): string {
  return new Date(millis - BOLIVIA_OFFSET_MS).toISOString().slice(0, 10);
}

export type ClientPaymentStatus = "PENDING" | "PAID" | "CANCELLED" | "EXPIRED" | "FAILED";

export const BANK_ACTIVE = 0;
export const BANK_PAID = 1;
export const BANK_CANCELLED = 9;

export function clientStatusOf(bankCode: number): ClientPaymentStatus {
  if (bankCode === BANK_PAID) return "PAID";
  if (bankCode === BANK_CANCELLED) return "EXPIRED";
  return "PENDING";
}
