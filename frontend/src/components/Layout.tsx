import { Outlet } from "react-router"
import Header from "@/components/Header"
import Footer from "@/components/Footer"

export default function Layout() {
    return (
        <div className="flex min-h-screen flex-col">
            <Header />
            <main className="mx-auto w-full max-w-[1280px] flex-1 px-10 py-10">
                <Outlet />
            </main>
            <Footer />
        </div>
    )
}