import { Link, NavLink } from "react-router"
import { useAuth } from "@/context/authContext"
import { useCart } from "@/context/cartContext"

function navClass({ isActive }: { isActive: boolean }) {
    return isActive ? "text-orange" : "hover:text-orange"
}

export default function Header() {
    const { isAuthenticated, logout } = useAuth()
    const { totalCount } = useCart()

    return (
        <header className="border-b-[1.5px] border-ink">
            <div className="mx-auto flex min-h-[72px] max-w-[1280px] flex-wrap items-center justify-between gap-x-6 gap-y-2 px-5 py-3 sm:px-10">
                <Link to="/" className="font-display text-[32px] font-extrabold uppercase">
                    Skivhugget
                </Link>
                <nav aria-label="Huvudmeny" className="flex flex-wrap items-center gap-x-4 gap-y-2 font-display text-lg font-bold uppercase sm:gap-x-8">
                    <NavLink to="/skivor" className={navClass}>Skivor</NavLink>
                    <NavLink to="/kampanjer" className={navClass}>Kampanjer</NavLink>
                    <NavLink to="/varukorg" className={navClass}>Varukorg ({totalCount})</NavLink>
                    {isAuthenticated ? (
                        <>
                            <NavLink to="/profil" className={navClass}>Min profil</NavLink>
                            <button
                                onClick={logout}
                                className="h-11 border-[1.5px] border-ink px-5 uppercase hover:bg-ink hover:text-sand"
                            >
                                Logga ut
                            </button>
                        </>
                    ) : (
                        <Link to="/logga-in" className="flex h-11 items-center bg-ink px-5 text-sand hover:bg-orange">
                            Logga in
                        </Link>
                    )}
                </nav>
            </div>
        </header>
    )
}
