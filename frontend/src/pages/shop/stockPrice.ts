import type { ShopStock } from "./shopApi"

export function stockPrice(stock: ShopStock) {
    return stock.effectivePrice ?? stock.price
}

export function hasDiscount(stock: ShopStock) {
    return stockPrice(stock) < stock.price
}
