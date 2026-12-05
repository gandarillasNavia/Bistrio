export const MAX_THUMBNAIL_BYTES = 300 * 1024;
export const MAX_MEDIUM_BYTES = 2 * 1024 * 1024;

export function isJpeg(bytes: Buffer): boolean {
  return bytes.length > 3 && bytes[0] === 0xff && bytes[1] === 0xd8 && bytes[2] === 0xff;
}

export type ImageCheck = "OK" | "NOT_JPEG" | "TOO_LARGE";

export function checkImage(bytes: Buffer, maxBytes: number): ImageCheck {
  if (!isJpeg(bytes)) return "NOT_JPEG";
  return bytes.length > maxBytes ? "TOO_LARGE" : "OK";
}

export function downloadUrl(bucket: string, path: string, token: string): string {
  return `https://firebasestorage.googleapis.com/v0/b/${bucket}/o/${encodeURIComponent(path)}?alt=media&token=${token}`;
}
