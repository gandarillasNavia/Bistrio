import { BankClient } from "./client";
import { BANK_ACCOUNT, BANK_AES_KEY, BANK_BASE_URL, BANK_PASSWORD, BANK_USER } from "../secrets";

let client: BankClient | undefined;

export function bank(): BankClient {
  client ??= new BankClient({
    baseUrl: BANK_BASE_URL.value(),
    user: BANK_USER.value(),
    password: BANK_PASSWORD.value(),
    aesKey: BANK_AES_KEY.value(),
    account: BANK_ACCOUNT.value(),
  });
  return client;
}
