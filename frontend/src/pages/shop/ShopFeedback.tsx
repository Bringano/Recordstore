import { outlineButton } from "@/pages/cart/shared"

export function ShopFeedback({ children, retry }: { children: string; retry?: () => void }) {
    return (
        <div className="border-[1.5px] border-ink bg-paper p-6 sm:p-8">
            <p role={retry ? "alert" : "status"}>{children}</p>
            {retry && <button type="button" className={`${outlineButton} mt-4 w-fit`} onClick={retry}>Försök igen</button>}
        </div>
    )
}
