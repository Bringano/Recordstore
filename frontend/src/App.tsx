import { Route, Routes } from "react-router"
import Navbar from "@/components/Navbar"
import HomePage from "@/pages/HomePage"
import LoginPage from "@/pages/LoginPage"

function App() {
  return (
    <>
      <Navbar />
      <main className="p-6">
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/login" element={<LoginPage />} />
        </Routes>
      </main>
    </>
  )
}

export default App