import { defineSecret, defineString } from "firebase-functions/params";

export const BANK_USER = defineSecret("BANK_USER");
export const BANK_PASSWORD = defineSecret("BANK_PASSWORD");
export const BANK_AES_KEY = defineSecret("BANK_AES_KEY");
export const BANK_ACCOUNT = defineSecret("BANK_ACCOUNT");

export const BANK_SECRETS = [BANK_USER, BANK_PASSWORD, BANK_AES_KEY, BANK_ACCOUNT];

export const BANK_BASE_URL = defineString("BANK_BASE_URL", {
  default: "https://apimktdesa.baneco.com.bo/ApiGateway/",
});
