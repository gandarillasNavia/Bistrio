import { test } from "node:test";
import assert from "node:assert/strict";
import { checkImage, downloadUrl, isJpeg } from "./imageValidation";

const jpeg = (size: number) => Buffer.concat([Buffer.from([0xff, 0xd8, 0xff, 0xe0]), Buffer.alloc(size)]);

test("recognizes a JPEG by its first bytes", () => {
  assert.equal(isJpeg(jpeg(10)), true);
  assert.equal(isJpeg(Buffer.from("GIF89a....")), false);
  assert.equal(isJpeg(Buffer.alloc(0)), false);
  assert.equal(isJpeg(Buffer.from([0x89, 0x50, 0x4e, 0x47])), false);
});

test("rejects what is not a JPEG or is too large", () => {
  assert.equal(checkImage(jpeg(100), 1000), "OK");
  assert.equal(checkImage(jpeg(2000), 1000), "TOO_LARGE");
  assert.equal(checkImage(Buffer.from("not an image at all"), 1000), "NOT_JPEG");
});

test("builds the download address with the path encoded", () => {
  assert.equal(
    downloadUrl("b.appspot.com", "products/p1/mini.jpg", "tok"),
    "https://firebasestorage.googleapis.com/v0/b/b.appspot.com/o/products%2Fp1%2Fmini.jpg?alt=media&token=tok",
  );
});
