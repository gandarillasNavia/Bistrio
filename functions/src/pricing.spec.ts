import { test } from "node:test";
import assert from "node:assert/strict";
import { currentPrice, serverTotal } from "./pricing";

const promo = { discountPct: 20, from: 100, to: 200, active: true };

test("the promotion applies inside its dates", () => {
  assert.equal(currentPrice({ priceCents: 1000, promotion: promo }, 150), 800);
});

test("the promotion does not apply outside its dates or when inactive", () => {
  assert.equal(currentPrice({ priceCents: 1000, promotion: promo }, 99), 1000);
  assert.equal(currentPrice({ priceCents: 1000, promotion: promo }, 201), 1000);
  assert.equal(currentPrice({ priceCents: 1000, promotion: { ...promo, active: false } }, 150), 1000);
});

test("a product without promotion keeps its price", () => {
  assert.equal(currentPrice({ priceCents: 1000 }, 150), 1000);
  assert.equal(currentPrice({ priceCents: 1000, promotion: null }, 150), 1000);
});

test("the discount is rounded to the nearest cent", () => {
  assert.equal(currentPrice({ priceCents: 333, promotion: { ...promo, discountPct: 10 } }, 150), 300);
});

test("the server total multiplies by quantity and ignores unknown products", () => {
  const lines = [
    { productId: "a", quantity: 2 },
    { productId: "b", quantity: 1 },
    { productId: "gone", quantity: 5 },
  ];
  const products = [{ priceCents: 500 }, { priceCents: 300, promotion: promo }, undefined];
  assert.equal(serverTotal(lines, products, 150), 1000 + 240);
});
