import { useState, useEffect } from "react"
import { useNavigate } from "react-router-dom"
import { useMutation } from "@tanstack/react-query"
import { authApi } from "../lib/api"

interface AuthResponse {
  code: number
  msg: string | null
  data: { id: string; merchantId: string; email: string; name: string; apiKey: string }
}

export function LoginPage() {
  const navigate = useNavigate()
  const [merchantId, setMerchantId] = useState("")
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")
  const [error, setError] = useState("")
  const [isRegistering, setIsRegistering] = useState(false)
  const [registerEmail, setRegisterEmail] = useState("")
  const [registerName, setRegisterName] = useState("")
  const [registerPassword, setRegisterPassword] = useState("")
  const [registerError, setRegisterError] = useState("")

  useEffect(() => {
    const mid = localStorage.getItem("merchantId")
    if (mid) setMerchantId(mid)
  }, [])

  const loginMutation = useMutation({
    mutationFn: async () => {
      const result = await authApi.login(email, password, merchantId)
      return result as unknown as AuthResponse
    },
    onSuccess: (data) => {
      if (data.code === 1) {
        localStorage.setItem("token", data.data.apiKey)
        localStorage.setItem("customer", JSON.stringify(data.data))
        const hasItems = localStorage.getItem("cart")
        navigate(hasItems ? "/cart" : "/")
      } else {
        setError(data.msg || "Login failed")
      }
    },
    onError: () => setError("Invalid email or password"),
  })

  const registerMutation = useMutation({
    mutationFn: async () => {
      const result = await authApi.register(registerEmail, registerName, registerPassword, merchantId)
      return result as unknown as AuthResponse
    },
    onSuccess: (data) => {
      if (data.code === 1) {
        localStorage.setItem("token", data.data.apiKey)
        localStorage.setItem("customer", JSON.stringify(data.data))
        const hasItems = localStorage.getItem("cart")
        navigate(hasItems ? "/cart" : "/")
      } else {
        setRegisterError(data.msg || "Registration failed")
      }
    },
    onError: () => setRegisterError("Registration failed"),
  })

  const handleLogin = (e: React.FormEvent) => {
    e.preventDefault()
    if (!merchantId.trim()) {
      setError("Store ID is required")
      return
    }
    if (email.trim() && password.trim()) {
      loginMutation.mutate()
    }
  }

  const handleRegister = (e: React.FormEvent) => {
    e.preventDefault()
    if (!merchantId.trim()) {
      setRegisterError("Store ID is required")
      return
    }
    if (registerEmail.trim() && registerName.trim() && registerPassword.trim()) {
      registerMutation.mutate()
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50">
      <div className="max-w-md w-full p-8 bg-white rounded-lg shadow-md">
        <h1 className="text-2xl font-bold text-center mb-6">
          {isRegistering ? "Register" : "Login"}
        </h1>

        {isRegistering ? (
          <form onSubmit={handleRegister} className="space-y-4">
            <input
              type="text"
              value={merchantId}
              onChange={(e) => setMerchantId(e.target.value)}
              placeholder="Store ID (Merchant ID)"
              className="w-full p-3 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
            />
            <input
              type="text"
              value={registerName}
              onChange={(e) => setRegisterName(e.target.value)}
              placeholder="Your Name"
              className="w-full p-3 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
            />
            <input
              type="email"
              value={registerEmail}
              onChange={(e) => setRegisterEmail(e.target.value)}
              placeholder="Email"
              className="w-full p-3 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
            />
            <input
              type="password"
              value={registerPassword}
              onChange={(e) => setRegisterPassword(e.target.value)}
              placeholder="Password"
              className="w-full p-3 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
            />
            {registerError && <p className="text-red-500 text-sm">{registerError}</p>}
            <button
              type="submit"
              disabled={registerMutation.isPending}
              className="w-full bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700 disabled:opacity-50"
            >
              {registerMutation.isPending ? "Registering..." : "Register"}
            </button>
            <button
              type="button"
              onClick={() => setIsRegistering(false)}
              className="w-full text-gray-600 py-2 hover:underline text-sm"
            >
              Already have an account? Login
            </button>
          </form>
        ) : (
          <form onSubmit={handleLogin} className="space-y-4">
            <input
              type="text"
              value={merchantId}
              onChange={(e) => setMerchantId(e.target.value)}
              placeholder="Store ID (Merchant ID)"
              className="w-full p-3 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
            />
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="Email"
              className="w-full p-3 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
            />
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Password"
              className="w-full p-3 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
            />
            {error && <p className="text-red-500 text-sm">{error}</p>}
            <button
              type="submit"
              disabled={loginMutation.isPending}
              className="w-full bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700 disabled:opacity-50"
            >
              {loginMutation.isPending ? "Logging in..." : "Login"}
            </button>
            <button
              type="button"
              onClick={() => setIsRegistering(true)}
              className="w-full text-gray-600 py-2 hover:underline text-sm"
            >
              Don't have an account? Register
            </button>
          </form>
        )}
      </div>
    </div>
  )
}