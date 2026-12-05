import { randomUUID } from "node:crypto";
import { HttpsError, onCall } from "firebase-functions/v2/https";
import { logger } from "firebase-functions/v2";
import { getFirestore } from "firebase-admin/firestore";
import { getStorage } from "firebase-admin/storage";
import { MAX_MEDIUM_BYTES, MAX_THUMBNAIL_BYTES, checkImage, downloadUrl } from "./imageValidation";

interface UploadRequest {
  productId?: unknown;
  thumbnail?: unknown;
  medium?: unknown;
}

function decode(value: unknown, field: string, maxBytes: number): Buffer {
  if (typeof value !== "string" || value.length === 0) throw new HttpsError("invalid-argument", `${field} is required`);
  const bytes = Buffer.from(value, "base64");
  const check = checkImage(bytes, maxBytes);
  if (check === "NOT_JPEG") throw new HttpsError("invalid-argument", "IMAGE_INVALID");
  if (check === "TOO_LARGE") throw new HttpsError("invalid-argument", "IMAGE_TOO_LARGE");
  return bytes;
}

async function save(path: string, bytes: Buffer): Promise<string> {
  const bucket = getStorage().bucket();
  const token = randomUUID();
  await bucket.file(path).save(bytes, {
    contentType: "image/jpeg",
    resumable: false,
    metadata: { cacheControl: "public, max-age=31536000", metadata: { firebaseStorageDownloadTokens: token } },
  });
  return downloadUrl(bucket.name, path, token);
}

export const uploadProductImage = onCall({ region: "us-central1" }, async (request) => {
  const uid = request.auth?.uid;
  if (!uid) throw new HttpsError("unauthenticated", "Sign in first");
  const user = (await getFirestore().doc(`users/${uid}`).get()).data();
  if (user?.role !== "ADMIN" || user?.active === false) throw new HttpsError("permission-denied", "Admins only");

  const data = (request.data ?? {}) as UploadRequest;
  const productId = typeof data.productId === "string" ? data.productId : "";
  if (!productId) throw new HttpsError("invalid-argument", "productId is required");
  const productRef = getFirestore().doc(`products/${productId}`);
  if (!(await productRef.get()).exists) throw new HttpsError("not-found", "PRODUCT_NOT_FOUND");

  const thumbnail = decode(data.thumbnail, "thumbnail", MAX_THUMBNAIL_BYTES);
  const medium = decode(data.medium, "medium", MAX_MEDIUM_BYTES);
  try {
    const thumbnailUrl = await save(`products/${productId}/mini.jpg`, thumbnail);
    const imageUrl = await save(`products/${productId}/media.jpg`, medium);
    await productRef.update({ thumbnailUrl, imageUrl, lastModifiedAt: Date.now(), lastModifiedBy: uid });
    return { thumbnailUrl, imageUrl };
  } catch (e) {
    logger.error("Product image upload failed", { message: e instanceof Error ? e.message : String(e) });
    throw new HttpsError("internal", "INTERNAL");
  }
});
