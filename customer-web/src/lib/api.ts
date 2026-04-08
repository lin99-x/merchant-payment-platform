import axios, { type AxiosError } from "axios"

const API_BASE_URL = import.meta.env.VITE_API_URL || "http://localhost:8081"

export interface Result<T> {
  code: number
  msg: string | null
  data: T
}

export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token")
  if (token) {
    config.headers["X-API-Key"] = token
  }
  return config
})

api.interceptors.response.use(
  (response) => response.data,
  (error: AxiosError) => {
    if (error.response?.status === 401) {
      localStorage.removeItem("token")
      localStorage.removeItem("customer")
    }
    return Promise.reject(error)
  }
)

export const formatCurrency = (amount: number, currency = "SEK") => {
  return new Intl.NumberFormat("sv-SE", {
    style: "currency",
    currency,
  }).format(amount / 100)
}

export const productsApi = {
  list: async (merchantId: string) => {
    return api.get("/api/products", { params: { merchantId } })
  },
}

export const authApi = {
  register: async (email: string, name: string, password: string, merchantId: string) => {
    return api.post("/api/auth/register", { email, name, password, merchantId })
  },
  login: async (email: string, password: string, merchantId: string) => {
    return api.post("/api/auth/login", { email, password, merchantId })
  },
}

export const ordersApi = {
  create: async (data: {
    merchantId: string
    customerId: string
    total: number
    currency: string
    orderItems: Array<{ productId: string; quantity: number; unitPrice: number }>
  }) => {
    return api.post("/api/orders", data)
  },
  checkout: async (orderId: string, paymentMethodId: string) => {
    return api.post(`/api/orders/${orderId}/checkout`, {
      paymentMethodId,
      idempotencyKey: crypto.randomUUID(),
    })
  },
  list: async () => {
    return api.get("/api/orders")
  },
  get: async (orderId: string) => {
    return api.get(`/api/orders/${orderId}`)
  },
}

export const paymentsApi = {
  getStatus: async (paymentId: string) => {
    return api.get(`/api/payments/${paymentId}/status`)
  },
}