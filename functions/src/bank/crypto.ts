import { createCipheriv, createDecipheriv, randomBytes } from "node:crypto";

const IV_LENGTH = 16;

export function encrypt(text: string, key: string): string {
  const iv = randomBytes(IV_LENGTH);
  const cipher = createCipheriv("aes-256-cbc", Buffer.from(key, "utf8"), iv);
  return Buffer.concat([iv, cipher.update(text, "utf8"), cipher.final()]).toString("base64");
}

export function decrypt(encoded: string, key: string): string {
  const raw = Buffer.from(encoded, "base64");
  const decipher = createDecipheriv("aes-256-cbc", Buffer.from(key, "utf8"), raw.subarray(0, IV_LENGTH));
  return Buffer.concat([decipher.update(raw.subarray(IV_LENGTH)), decipher.final()]).toString("utf8");
}
