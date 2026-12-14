import { Link } from "react-router"
import { Button } from "@/components/ui/button"
import { useAuth } from "@/context/authContext"
import { useCart } from "@/context/cartContext"

function Navbar() {
  const { isAuthenticated, logout } = useAuth()
  const { totalCount } = useCart()

  return (
    <nav className="flex items-center justify-between border-b px-6 py-4">
      <Link to="/" className="text-lg font-bold">Record Store</Link>
      <div className="flex items-center gap-4">
        <Link to="/varukorg">Varukorg ({totalCount})</Link>
        {isAuthenticated ? (
          <>
            <Link to="/profil">Min profil</Link>
            <Button variant="outline" onClick={logout}>Logga ut</Button>
          </>
        ) : (
          <Link to="/logga-in">Logga in</Link>
        )}
      </div>
    </nav>
  )
}

export default Navbar