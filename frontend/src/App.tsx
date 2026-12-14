import { Route, Routes } from "react-router"
import Navbar from "@/components/Navbar"
import ProtectedRoute from "@/components/ProtectedRoute"
import HomePage from "@/pages/shop/HomePage"
import ProductsPage from "@/pages/shop/ProductsPage"
import ProductPage from "@/pages/shop/ProductPage"
import CartPage from "@/pages/cart/CartPage"
import CheckoutPage from "@/pages/cart/CheckoutPage"
import LoginPage from "@/pages/account/LoginPage"
import ProfilePage from "@/pages/account/ProfilePage"

function App() {
  return (
    <>
      <Navbar />
      <main className="p-6">
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/skivor" element={<ProductsPage />} />
          <Route path="/skivor/:id" element={<ProductPage />} />
          <Route path="/varukorg" element={<CartPage />} />
          <Route
            path="/kassa"
            element={
              <ProtectedRoute>
                <CheckoutPage />
              </ProtectedRoute>
            }
          />
          <Route path="/logga-in" element={<LoginPage />} />
          <Route
            path="/profil"
            element={
              <ProtectedRoute>
                <ProfilePage />
              </ProtectedRoute>
            }
          />
        </Routes>
      </main>
    </>
  )
}

export default App