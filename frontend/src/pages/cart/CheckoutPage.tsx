import { useEffect, useRef, useState } from "react"
import type { ReactNode } from "react"
import { Link, Navigate } from "react-router"
import { cancelOrder, confirmOrder, createOrder, createReceipt } from "@/api/orderApi"
import { getMusicStock } from "@/api/productApi"
import { ApiError } from "@/api/client"
import Container from "@/components/Container"
import { useCart } from "@/context/cartContext"
import type { CartItem } from "@/context/cartContext"
import type { OrderDto, ReceiptDto } from "@/types/order"
import type { Condition } from "@/types/product"
import {
  artistNames,
  conditionLabel,
  formatPrice,
  outlineButton,
  outlineHeading,
  primaryButton,
  SHIPPING_COST,
  stripDiscogsNumber,
  tag,
  textLink,
} from "./shared"

type SoldOut = {
  snapshot: CartItem[]
  items: CartItem[]
}

type Line = {
  key: number
  coverImageUrl: string | null
  artists: string[]
  title: string
  mediaCondition: Condition | null
  sleeveCondition: Condition | null
  quantity: number
  lineTotal: number
  soldOut?: boolean
}

function fromCart(item: CartItem, soldOut = false): Line {
  return {
    key: item.stockItemId,
    coverImageUrl: item.coverImageUrl,
    artists: item.artists,
    title: item.albumTitle,
    mediaCondition: item.mediaCondition,
    sleeveCondition: item.sleeveCondition,
    quantity: item.quantity,
    lineTotal: item.price * item.quantity,
    soldOut,
  }
}

function fromOrder(order: OrderDto): Line[] {
  return order.lines.map((line) => ({
    key: line.stockItemId,
    coverImageUrl: line.coverImageUrl,
    artists: line.artists,
    title: line.albumTitle ?? line.productName,
    mediaCondition: line.mediaCondition,
    sleeveCondition: line.sleeveCondition,
    quantity: line.quantity,
    lineTotal: line.price * line.quantity,
  }))
}

async function findSoldOut(items: CartItem[]) {
  const productIds = [...new Set(items.map((item) => item.productId))]
  const stock = (await Promise.all(productIds.map(getMusicStock))).flat()
  return items.filter((item) => {
    const stockItem = stock.find((s) => s.stockItemId === item.stockItemId)
    return !stockItem || stockItem.availableQuantity < item.quantity
  })
}

function describe(item: CartItem) {
  return `${item.albumTitle} (${conditionLabel(item.mediaCondition)} / ${conditionLabel(item.sleeveCondition)})`
}

function formatDate(iso: string) {
  return new Date(iso)
    .toLocaleDateString("sv-SE", { day: "numeric", month: "short", year: "numeric" })
    .replace(".", "")
}

const STEPS = ["Reserverat", "Köp", "Klart"]

function StepIndicator({ current }: { current: number }) {
  return (
    <ol className="flex gap-6 font-display font-bold uppercase tracking-wider">
      {STEPS.map((step, index) => {
        const box =
          index < current
            ? "border-ink bg-ink text-sand"
            : index === current
              ? "border-orange bg-orange text-sand"
              : "border-ink"
        return (
          <li key={step} aria-current={index === current ? "step" : undefined} className="flex items-center gap-2">
            <span className={`flex size-6 items-center justify-center border-[1.5px] ${box}`}>{index + 1}</span>
            {step}
          </li>
        )
      })}
    </ol>
  )
}

function LineList({ lines }: { lines: Line[] }) {
  return (
    <ul className="border-t-[1.5px] border-ink">
      {lines.map((line) => (
        <li
          key={line.key}
          className="grid grid-cols-[88px_1fr] items-center gap-5 border-b border-line py-4 sm:grid-cols-[88px_1fr_200px_90px]"
        >
          {line.coverImageUrl ? (
            <img src={line.coverImageUrl} alt="" className="size-[88px] border border-line object-cover" />
          ) : (
            <div className="size-[88px] border border-line bg-sand-dark" />
          )}
          <div className={line.soldOut ? "line-through" : undefined}>
            <h2 className="font-display text-lg font-bold uppercase">{artistNames(line.artists)}</h2>
            <p className="text-sm">{line.title}</p>
          </div>
          <div className="col-start-2 font-display text-sm font-bold uppercase sm:col-start-auto">
            <p>
              {conditionLabel(line.mediaCondition)} / {conditionLabel(line.sleeveCondition)}
            </p>
            <p>{line.quantity} st</p>
          </div>
          <p className="col-start-2 sm:col-start-auto sm:text-right">
            {line.soldOut ? (
              <span className={`${tag} border-orange bg-orange text-sand`}>Slutsåld</span>
            ) : (
              <span className="text-lg">{formatPrice(line.lineTotal)}</span>
            )}
          </p>
        </li>
      ))}
    </ul>
  )
}

function Totals({ subtotal, shipping, total }: { subtotal: number; shipping: number; total: number }) {
  return (
    <>
      <dl className="grid grid-cols-[1fr_auto] gap-y-1 text-sm">
        <dt>Varor</dt>
        <dd className="text-right">{formatPrice(subtotal)}</dd>
        <dt>Frakt</dt>
        <dd className="text-right">{formatPrice(shipping)}</dd>
      </dl>
      <h2 className="mt-4 border-t-[1.5px] border-ink pt-4 font-display text-sm font-bold uppercase tracking-wider">
        Summa
      </h2>
      <p className="font-display text-6xl font-extrabold text-orange">{formatPrice(total)}</p>
    </>
  )
}

function Alert({ label, title, children }: { label: string; title: string; children: ReactNode }) {
  return (
    <div role="alert" className="mt-8 flex flex-wrap items-start gap-6 border-[1.5px] border-orange bg-error-bg p-6">
      <span className={`${tag} border-orange bg-orange text-sand`}>{label}</span>
      <div className="flex-1">
        <h2 className="font-display text-2xl font-extrabold uppercase">{title}</h2>
        <p className="mt-1">{children}</p>
      </div>
    </div>
  )
}

function Countdown({ expiresAt, onExpire }: { expiresAt: number; onExpire: () => void }) {
  const [now, setNow] = useState(() => Date.now())

  useEffect(() => {
    const id = setInterval(() => {
      const current = Date.now()
      setNow(current)
      if (current >= expiresAt) {
        clearInterval(id)
        onExpire()
      }
    }, 1000)
    return () => clearInterval(id)
  }, [expiresAt, onExpire])

  const seconds = Math.max(0, Math.ceil((expiresAt - now) / 1000))
  const minutes = String(Math.floor(seconds / 60)).padStart(2, "0")
  const rest = String(seconds % 60).padStart(2, "0")

  return (
    <div className="text-center" aria-hidden="true">
      <p className="font-display text-8xl leading-none font-extrabold tabular-nums">
        {minutes}:{rest}
      </p>
      <p className="font-display text-sm font-bold uppercase tracking-wider">Kvar</p>
    </div>
  )
}

function ReceiptView({ receipt }: { receipt: ReceiptDto }) {
  const discCount = receipt.lines.reduce((sum, line) => sum + line.quantity, 0)
  return (
    <div className="border-b-[1.5px] border-ink bg-peach">
      <Container>
        <StepIndicator current={2} />
        <div className="mt-10 grid items-center gap-12 lg:grid-cols-[1fr_400px]">
          <div>
            <span className={`${tag} border-ink bg-ink text-sand`}>Din order är genomförd</span>            <h1 className="mt-4 font-display text-outline text-[160px] leading-none font-extrabold uppercase">Tack!</h1>
            <p className="mt-6 max-w-[500px] text-lg">
              Köpet gick igenom och skivorna är dina nu. Hoppas de låter precis så bra som du tänkt dig, och glöm inte
              att vända på dem ibland. B-sidorna blir lätt ensamma.
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <Link to="/profil" className={primaryButton}>
                Se mina kvitton
              </Link>
              <Link to="/skivor" className={outlineButton}>
                Fortsätt bläddra
              </Link>
            </div>
          </div>

          <section className="border-[1.5px] border-ink bg-paper p-6" aria-labelledby="receipt-heading">
            <div className="flex items-center justify-between border-b-[1.5px] border-ink pb-4">
              <h2 id="receipt-heading" className="font-display text-2xl font-extrabold uppercase">
                Kvitto
              </h2>
              <span className={tag}>{receipt.receiptNumber}</span>
            </div>
            <dl className="grid grid-cols-[100px_1fr] gap-y-2 border-b-[1.5px] border-ink py-4 text-sm">
              <dt className="font-display font-bold uppercase">Order</dt>
              <dd>{receipt.orderNumber}</dd>
              <dt className="font-display font-bold uppercase">Datum</dt>
              <dd>{formatDate(receipt.issuedAt)}</dd>
              <dt className="font-display font-bold uppercase">Skivor</dt>
              <dd>{discCount} st</dd>
            </dl>
            <ul className="border-b-[1.5px] border-ink py-2 text-sm">
              {receipt.lines.map((line, index) => (
                <li key={index} className="flex justify-between gap-4 border-b border-line py-2 last:border-b-0">
                  <div>
                    <p>{stripDiscogsNumber(line.productName)}</p>
                    <p className="text-xs">
                      {line.quantity} st à {formatPrice(line.unitPrice)}
                    </p>
                  </div>
                  <span className="shrink-0">{formatPrice(line.lineTotal)}</span>
                </li>
              ))}
              {receipt.shippingCost != null && (
                <li className="flex justify-between gap-4 py-2">
                  <p>Frakt</p>
                  <span className="shrink-0">{formatPrice(receipt.shippingCost)}</span>
                </li>
              )}
            </ul>
            <div className="flex items-end justify-between pt-4">
              <span className="font-display text-sm font-bold uppercase tracking-wider">Summa</span>
              <span className="font-display text-5xl font-extrabold text-orange">{formatPrice(receipt.total)}</span>
            </div>
          </section>
        </div>
      </Container>
    </div>
  )
}

export default function CheckoutPage() {
  const { items, totalPrice, removeFromCart, clearCart } = useCart()
  const [order, setOrder] = useState<OrderDto | null>(null)
  const [receipt, setReceipt] = useState<ReceiptDto | null>(null)
  const [soldOut, setSoldOut] = useState<SoldOut | null>(null)
  const [expired, setExpired] = useState(false)
  const [error, setError] = useState("")
  // Börjar som true när det finns varor, eftersom reservationen startar direkt
  const [isWorking, setIsWorking] = useState(() => items.length > 0)
  const hasReserved = useRef(false)

  async function reserve() {
    setError("")
    setIsWorking(true)
    try {
      const lines = items.map((item) => ({
        productId: item.productId,
        stockItemId: item.stockItemId,
        quantity: item.quantity,
      }))
      setOrder(await createOrder({ lines }))
      setSoldOut(null)
      setExpired(false)
    } catch (err) {
      setOrder(null)
      setExpired(false)
      const gone = err instanceof ApiError && err.status === 409 ? await findSoldOut(items).catch(() => []) : []
      if (gone.length > 0) {
        setSoldOut({ snapshot: items, items: gone })
        gone.forEach((item) => removeFromCart(item.stockItemId))
      } else {
        setError("Det gick inte att reservera skivorna. Försök igen om en liten stund.")
      }
    } finally {
      setIsWorking(false)
    }
  }

  // Reservera automatiskt när man kommer till kassan.
  // useRef gör att det bara sker en gång, även när React kör effekten två gånger i utvecklingsläge.
  useEffect(() => {
    if (hasReserved.current || items.length === 0) return
    hasReserved.current = true
    reserve()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  async function handleBuy() {
    if (!order) return
    setError("")
    setIsWorking(true)
    try {
      await confirmOrder(order.orderNumber)
    } catch (err) {
      setError(
        err instanceof ApiError && err.status === 409
          ? "Reservationen hann gå ut innan köpet gick igenom. Reservera igen."
          : "Köpet gick inte igenom. Försök igen."
      )
      setIsWorking(false)
      return
    }

    // Köpet är genomfört. Visa kvittot först, töm varukorgen sedan,
    // annars hinner sidan skicka tillbaka användaren till en tom varukorg.
    try {
      setReceipt(await createReceipt(order.orderNumber))
    } catch {
      setError(`Köpet gick igenom (order ${order.orderNumber}), men kvittot kunde inte visas. Du hittar det under Mitt konto.`)
    } finally {
      clearCart()
      setIsWorking(false)
    }
  }

  async function handleCancel() {
    if (!order) return
    setError("")
    setIsWorking(true)
    try {
      await cancelOrder(order.orderNumber)
      setOrder(null)
    } catch {
      setError("Det gick inte att avbryta ordern. Försök igen.")
    } finally {
      setIsWorking(false)
    }
  }

  function handleExpire() {
    if (!order) return
    setExpired(true)
    cancelOrder(order.orderNumber).catch(() => {})
  }

  if (receipt) {
    return <ReceiptView receipt={receipt} />
  }

  if (order) {
    const expiresAt = Math.min(...order.lines.map((line) => new Date(line.reservationExpiresAt).getTime()))
    const expiresAtText = new Date(expiresAt).toLocaleTimeString("sv-SE", { hour: "2-digit", minute: "2-digit" })
    const shipping = order.shippingCost ?? SHIPPING_COST
    const subtotal = order.subtotal ?? order.total

    return (
      <Container>
        <StepIndicator current={1} />
        <h1 className={`${outlineHeading} mt-8`}>Kassan</h1>

        {expired ? (
          <Alert label="Släppt" title="Tiden gick ut">
            Reservationen har släppts och skivorna har gått tillbaka till lagret. Din varukorg finns kvar, så du kan
            reservera igen.
          </Alert>
        ) : (
          <div className="mt-8 flex flex-wrap items-center justify-between gap-6 border-[1.5px] border-ink bg-mustard p-6">
            <div className="max-w-[560px]">
              <h2 className="font-display text-3xl font-extrabold uppercase">Skivorna är reserverade</h2>
              <p className="mt-1">
                De är dina i 15 minuter. Tryck på Köp innan tiden går ut, annars släpps reservationen och skivorna går
                tillbaka till lagret.
              </p>
              <p className="sr-only">Reservationen gäller till klockan {expiresAtText}.</p>
            </div>
            <Countdown expiresAt={expiresAt} onExpire={handleExpire} />
          </div>
        )}

        {error && (
          <Alert label="Fel" title="Något gick fel">
            {error}
          </Alert>
        )}

        <div className="mt-8 grid items-start gap-12 lg:grid-cols-[1fr_320px]">
          <LineList lines={fromOrder(order)} />
          <aside className="border-[1.5px] border-ink bg-sand-dark p-6">
            <Totals subtotal={subtotal} shipping={shipping} total={order.total} />
            {expired ? (
              <button type="button" onClick={reserve} disabled={isWorking} className={`${primaryButton} mt-5 w-full`}>
                Reservera igen
              </button>
            ) : (
              <>
                <button type="button" onClick={handleBuy} disabled={isWorking} className={`${primaryButton} mt-5 w-full`}>
                  {isWorking ? "Genomför köpet…" : "Köp"}
                </button>
                <button
                  type="button"
                  onClick={handleCancel}
                  disabled={isWorking}
                  className={`${outlineButton} mt-3 w-full`}
                >
                  Avbryt
                </button>
              </>
            )}
          </aside>
        </div>
      </Container>
    )
  }

  if (items.length === 0 && !soldOut && !error) {
    return <Navigate to="/varukorg" replace />
  }

  const lines = soldOut
    ? soldOut.snapshot.map((item) => fromCart(item, soldOut.items.includes(item)))
    : items.map((item) => fromCart(item))
  const hasItems = items.length > 0

  // Visas medan reservationen pågår, eller om den misslyckades
  return (
    <Container>
      <StepIndicator current={0} />
      <h1 className={`${outlineHeading} mt-8`}>Kassan</h1>

      {soldOut && (
        <Alert label="Slutsåld" title="Någon hann före">
          {soldOut.items.map(describe).join(" och ")} såldes precis innan du hann reservera, och{" "}
          {soldOut.items.length === 1 ? "är borttagen" : "är borttagna"} ur din order.{" "}
          {hasItems ? "Resten kan du reservera som vanligt." : "Det finns inget kvar att reservera."}
        </Alert>
      )}

      {error && (
        <Alert label="Fel" title="Något gick fel">
          {error}
        </Alert>
      )}

      <div className="mt-8 grid items-start gap-12 lg:grid-cols-[1fr_320px]">
        <LineList lines={lines} />
        <aside className="border-[1.5px] border-ink bg-sand-dark p-6">
          <Totals
            subtotal={totalPrice}
            shipping={hasItems ? SHIPPING_COST : 0}
            total={hasItems ? totalPrice + SHIPPING_COST : 0}
          />
          {isWorking ? (
            <p className="mt-5 font-display font-bold uppercase tracking-wider">Reserverar skivorna…</p>
          ) : (
            <button
              type="button"
              onClick={reserve}
              disabled={!hasItems}
              className={`${primaryButton} mt-5 w-full`}
            >
              Försök igen
            </button>
          )}
          <div className="mt-3 text-center">
            <Link to="/varukorg" className={textLink}>
              Tillbaka till varukorgen
            </Link>
          </div>
        </aside>
      </div>
    </Container>
  )
}
