import { OrderLine } from "./pricing";

export interface StockData {
  trackStock?: boolean;
  stock?: number;
}

export function stockAfterSale(
  lines: OrderLine[],
  products: Array<StockData | undefined>,
): Map<string, number> {
  const sold = new Map<string, number>();
  lines.forEach((line) => sold.set(line.productId, (sold.get(line.productId) ?? 0) + line.quantity));
  const result = new Map<string, number>();
  lines.forEach((line, i) => {
    const product = products[i];
    if (!product?.trackStock || result.has(line.productId)) return;
    result.set(line.productId, Math.max(0, (product.stock ?? 0) - (sold.get(line.productId) ?? 0)));
  });
  return result;
}
