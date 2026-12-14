import { Link } from "react-router"

export default function Footer() {
    return (
        <footer className="border-t-[1.5px] border-ink bg-sand-dark">
            <div className="mx-auto flex max-w-[1280px] items-center justify-between px-10 py-8 font-display font-bold uppercase">
                <span className="text-2xl font-extrabold">Skivhugget</span>
                <Link to="/profil" className="hover:text-orange">Min profil</Link>
            </div>
        </footer>
    )
}