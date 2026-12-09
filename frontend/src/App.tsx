import { Route, Routes } from "react-router"
import Navbar from "@/components/Navbar"
import HomePage from "@/pages/HomePage"
import LoginPage from "@/pages/LoginPage"
import ProfilePage from "@/pages/ProfilePage"
import ProtectedRoute from "@/components/ProtectedRoute"
import CartPage from "@/pages/CartPage"

function App() {
  return (
    <>
      <Navbar />
      <main className="p-6">
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/profile"
            element={
              <ProtectedRoute>
                <ProfilePage />
              </ProtectedRoute>
            }
          />
          <Route path="/cart" element={<CartPage />} />
        </Routes>
      </main>
    </>
  )
}

export default App