export interface Promotion {
  discountPct: number;
  from: number;
  to: number;
  active: boolean;
}

export interface ProductData {
  priceCents: number;
  promotion?: Promotion | null;
}

export interface OrderLine {
  productId: string;
  quantity: number;
}

/** Current price of a product: the promotion applies only if it is active and inside its dates (same rule as the app). */
export function currentPrice(product: ProductData, now: number): number {
  const promo = product.promotion;
  const applies = !!promo && promo.active && promo.from <= now && now <= promo.to;
  return applies ? Math.round((product.priceCents * (100 - promo.discountPct)) / 100) : product.priceCents;
}

/** Total of an order with the prices the server knows. A missing product counts as zero, so the totals will not match. */
export function serverTotal(lines: OrderLine[], products: Array<ProductData | undefined>, now: number): number {
  return lines.reduce((sum, line, i) => {
    const product = products[i];
    return product ? sum + currentPrice(product, now) * line.quantity : sum;
  }, 0);
}
