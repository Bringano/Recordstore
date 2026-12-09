import { Link } from "react-router"
import { Button } from "@/components/ui/button"
import { useAuth } from "@/context/authContext"

function Navbar() {
  const { isAuthenticated, logout } = useAuth()

  return (
    <nav className="flex items-center justify-between border-b px-6 py-4">
      <Link to="/" className="text-lg font-bold">Record Store</Link>
      {isAuthenticated ? (
        <Button variant="outline" onClick={logout}>Logga ut</Button>
      ) : (
        <Link to="/login">Logga in</Link>
      )}
    </nav>
  )
}

export default Navbar