import { test } from "node:test";
import assert from "node:assert/strict";
import { stockAfterSale } from "./stock";

test("only products that track their quantity are decremented", () => {
  const lines = [
    { productId: "a", quantity: 2 },
    { productId: "b", quantity: 1 },
  ];
  const result = stockAfterSale(lines, [{ trackStock: true, stock: 5 }, { trackStock: false, stock: 9 }]);
  assert.deepEqual([...result], [["a", 3]]);
});

test("the quantity never goes below zero", () => {
  const result = stockAfterSale([{ productId: "a", quantity: 4 }], [{ trackStock: true, stock: 1 }]);
  assert.equal(result.get("a"), 0);
});

test("a repeated product is decremented once with the sum of its lines", () => {
  const lines = [
    { productId: "a", quantity: 1 },
    { productId: "a", quantity: 2 },
  ];
  const result = stockAfterSale(lines, [{ trackStock: true, stock: 10 }, { trackStock: true, stock: 10 }]);
  assert.deepEqual([...result], [["a", 7]]);
});

test("a deleted product is ignored", () => {
  assert.equal(stockAfterSale([{ productId: "a", quantity: 1 }], [undefined]).size, 0);
});
