import { Link } from "react-router"
import Container from "@/components/Container"
import { useCart } from "@/context/cartContext"
import {
  artistNames,
  conditionLabel,
  formatPrice,
  outlineHeading,
  primaryButton,
  SHIPPING_COST,
  tag,
  textLink,
} from "./shared"

export default function CartPage() {
  const { items, totalCount, totalPrice, removeFromCart } = useCart()

  if (items.length === 0) {
    return (
      <Container>
        <h1 className={outlineHeading}>Varukorg</h1>
        <div className="mt-8 border-t-[1.5px] border-ink pt-20 pb-24">
          <h2 className="font-display text-6xl font-extrabold uppercase">Tomt. Inte ens en singel.</h2>
          <p className="mt-3 text-lg">Det finns gott om skivor som behöver ett hem.</p>
          <Link to="/skivor" className={`${primaryButton} mt-8 w-fit`}>
            Till skivorna
          </Link>
        </div>
      </Container>
    )
  }

  return (
    <Container>
      <h1 className={outlineHeading}>Varukorg</h1>

      <div className="mt-8 grid items-start gap-12 lg:grid-cols-[1fr_300px]">
        <ul className="border-t-[1.5px] border-ink">
          {items.map((item) => (
            <li
              key={item.stockItemId}
              className="grid grid-cols-[120px_1fr] gap-5 border-b border-line py-5 sm:grid-cols-[120px_1fr_160px_100px]"
            >
              {item.coverImageUrl ? (
                <img src={item.coverImageUrl} alt="" className="size-[120px] border border-line object-cover" />
              ) : (
                <div className="size-[120px] border border-line bg-sand-dark" />
              )}

              <div>
                <h2 className="font-display text-xl font-bold uppercase">{artistNames(item.artists)}</h2>
                <p>{item.albumTitle}</p>
                <span className={`${tag} mt-2`}>{item.articleNumber}</span>
                <div className="mt-4">
                  <button
                    type="button"
                    onClick={() => removeFromCart(item.stockItemId)}
                    aria-label={`Ta bort ${item.albumTitle}`}
                    className={textLink}
                  >
                    Ta bort
                  </button>
                </div>
              </div>

              <div className="col-start-2 sm:col-start-auto">
                <p className="font-display font-bold uppercase">Skiva {conditionLabel(item.mediaCondition)}</p>
                <p className="font-display font-bold uppercase">Omslag {conditionLabel(item.sleeveCondition)}</p>
                <p className="mt-2 text-sm">{item.quantity} st</p>
              </div>

              <p className="col-start-2 text-lg sm:col-start-auto sm:text-right">
                {formatPrice(item.price * item.quantity)}
              </p>
            </li>
          ))}
        </ul>

        <aside className="border-[1.5px] border-ink bg-sand-dark p-6">
          <dl className="grid grid-cols-[1fr_auto] gap-y-1 text-sm">
            <dt>
              {totalCount} {totalCount === 1 ? "skiva" : "skivor"}
            </dt>
            <dd className="text-right">{formatPrice(totalPrice)}</dd>
            <dt>Frakt</dt>
            <dd className="text-right">{formatPrice(SHIPPING_COST)}</dd>
          </dl>
          <h2 className="mt-4 border-t-[1.5px] border-ink pt-4 font-display text-sm font-bold uppercase tracking-wider">
            Summa
          </h2>
          <p className="font-display text-6xl font-extrabold text-orange">{formatPrice(totalPrice + SHIPPING_COST)}</p>
          <Link to="/kassa" className={`${primaryButton} mt-4 w-full`}>
            Till kassan
          </Link>
          <div className="mt-3 text-center">
            <Link to="/skivor" className={textLink}>
              Fortsätt bläddra
            </Link>
          </div>
        </aside>
      </div>
    </Container>
  )
}
