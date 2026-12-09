import { Link } from "react-router"
import { useCart } from "@/context/cartContext"
import { Button } from "@/components/ui/button"

export default function CartPage() {
  const { items, totalPrice, removeItem } = useCart()

  if (items.length === 0) {
    return <p>Varukorgen är tom.</p>
  }

  return (
    <div className="max-w-lg space-y-4">
      <h1 className="text-2xl font-bold">Varukorg</h1>
      <ul className="space-y-2">
        {items.map((item) => (
          <li key={item.stockItemId} className="flex items-center justify-between border-b pb-2">
            <span>
              {item.productName} × {item.quantity} = {item.price * item.quantity} kr
            </span>
            <Button variant="outline" onClick={() => removeItem(item.stockItemId)}>
              Ta bort
            </Button>
          </li>
        ))}
      </ul>
      <p className="font-bold">Summa: {totalPrice} kr</p>
      <Link to="/checkout">Till kassan</Link>
    </div>
  )
}