import { useState } from "react"
import LoginForm from "@/pages/account/LoginForm"
import RegisterForm from "@/pages/account/RegisterForm"

function LoginPage() {
  const [isRegistering, setIsRegistering] = useState(false)

  return (
    <div className="border-b-[1.5px] border-ink bg-peach px-10 py-24">
      <div className="mx-auto w-full max-w-[400px] border-[1.5px] border-ink bg-paper p-10">
        <h1 className="mb-6 font-display text-6xl font-extrabold uppercase leading-none text-outline">
          {isRegistering ? "Skapa konto" : "Logga in"}
        </h1>

        {isRegistering ? <RegisterForm /> : <LoginForm />}

        <p className="mt-6 border-t-[1.5px] border-ink pt-6 text-sm">
          {isRegistering ? "Har du redan ett konto? " : "Har du inget konto? "}
          <button
            type="button"
            className="text-orange underline underline-offset-4 transition-colors hover:text-ink hover:decoration-2" onClick={() => setIsRegistering(!isRegistering)}>
            {isRegistering ? "Logga in här" : "Registrera dig här"}
          </button>
        </p>
      </div>
    </div>
  )
}

export default LoginPage