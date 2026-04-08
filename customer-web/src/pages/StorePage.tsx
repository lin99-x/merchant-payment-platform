import { useState, useEffect } from "react"
import { useQuery } from "@tanstack/react-query"
import { productsApi } from "../lib/api"
import { Header } from "../components/Header"
import { ProductCard } from "../components/ProductCard"
import { useCart } from "../context/CartContext"
import type { Customer, Product, CartItem } from "../lib/types"

export function StorePage() {
  const [customer, setCustomer] = useState<Customer | null>(null)
  const [merchantIdInput, setMerchantIdInput] = useState("")
  const [merchantIdSaved, setMerchantIdSaved] = useState("")
  const [isLoaded, setIsLoaded] = useState(false)

  useEffect(() => {
    const saved = localStorage.getItem("merchantId")
    if (saved) setMerchantIdSaved(saved)
    const cust = localStorage.getItem("customer")
    if (cust) setCustomer(JSON.parse(cust))
    setIsLoaded(true)
  }, [])

  const merchantId = merchantIdSaved || merchantIdInput

  const handleSaveMerchantId = (e: React.FormEvent) => {
    e.preventDefault()
    if (merchantIdInput.trim()) {
      localStorage.setItem("merchantId", merchantIdInput.trim())
      setMerchantIdSaved(merchantIdInput.trim())
    }
  }

  const { data: productsData, isLoading } = useQuery({
    queryKey: ["products", merchantId],
    queryFn: () => productsApi.list(merchantId),
    enabled: !!merchantId,
  })

  const products = (productsData?.data as Product[]) || []
  const { addItem } = useCart()

  const handleAddToCart = (item: CartItem) => {
    addItem(item)
  }

  const handleLogout = () => {
    localStorage.removeItem("token")
    localStorage.removeItem("customer")
    setCustomer(null)
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <Header customer={customer} onLogout={handleLogout} />

      <main className="max-w-4xl mx-auto px-4 py-8">
        {!isLoaded ? (
          <div className="text-center py-20">Loading...</div>
        ) : !merchantId ? (
          <div className="max-w-md mx-auto mt-20">
            <div className="bg-white rounded-lg shadow-md p-8">
              <h2 className="text-xl font-semibold mb-4 text-center">Enter Store ID</h2>
              <form onSubmit={handleSaveMerchantId} className="space-y-4">
                <input
                  type="text"
                  value={merchantIdInput}
                  onChange={(e) => setMerchantIdInput(e.target.value)}
                  placeholder="Merchant ID"
                  className="w-full p-3 border rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
                />
                <button
                  type="submit"
                  className="w-full bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700"
                >
                  Continue
                </button>
              </form>
            </div>
          </div>
        ) : (
          <>
            <h2 className="text-2xl font-semibold mb-6">Products</h2>
            {isLoading ? (
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            {[...Array(4)].map((_, i) => (
              <div key={i} className="bg-white p-4 rounded-lg shadow-sm animate-pulse">
                <div className="h-40 bg-gray-200 rounded mb-4" />
                <div className="h-4 bg-gray-200 rounded mb-2" />
                <div className="h-4 bg-gray-200 rounded w-1/2" />
              </div>
            ))}
          </div>
        ) : products.length === 0 ? (
          <p className="text-gray-500 text-center py-8">No products available</p>
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            {products.map((product) => (
              <ProductCard
                key={product.id}
                product={product}
                onAddToCart={handleAddToCart}
              />
            ))}
          </div>
        )}
          </>
        )}
      </main>
    </div>
  )
}