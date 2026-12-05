import { defineSecret } from "firebase-functions/params";

/**
 * Secrets live in Secret Manager, never in the app or in the repository.
 * Create each one with `firebase functions:secrets:set NAME` and bind it to the functions that use it
 * (`onCall({ secrets: [BANK_API_KEY] }, ...)`). The bank functions (HU-38, HU-72) are the first consumers.
 */
export const BANK_API_KEY = defineSecret("BANK_API_KEY");
