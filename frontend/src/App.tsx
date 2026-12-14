import { Route, Routes } from "react-router"
import Layout from "@/components/Layout"
import ProtectedRoute from "@/components/ProtectedRoute"
import HomePage from "@/pages/shop/HomePage"
import ProductsPage from "@/pages/shop/ProductsPage"
import ProductPage from "@/pages/shop/ProductPage"
import CampaignsPage from "@/pages/shop/CampaignsPage"
import CartPage from "@/pages/cart/CartPage"
import CheckoutPage from "@/pages/cart/CheckoutPage"
import LoginPage from "@/pages/account/LoginPage"
import ProfilePage from "@/pages/account/ProfilePage"

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/skivor" element={<ProductsPage />} />
        <Route path="/skivor/:id" element={<ProductPage />} />
        <Route path="/kampanjer" element={<CampaignsPage />} />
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
      </Route>
    </Routes>
  )
}

export default App
