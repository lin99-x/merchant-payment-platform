import { useState, useEffect } from "react"
import { useNavigate } from "react-router-dom"
import { useMutation } from "@tanstack/react-query"
import { ShoppingCart, CreditCard } from "lucide-react"
import { ordersApi, formatCurrency } from "../lib/api"
import { Header } from "../components/Header"
import { CartItem as CartItemComponent } from "../components/CartItem"
import { useCart } from "../context/CartContext"
import { CheckoutPage } from "./CheckoutPage"
import type { Customer } from "../lib/types"

export function CartPage() {
  const navigate = useNavigate()
  const { items, removeItem, updateQuantity, total } = useCart()
  const [customer, setCustomer] = useState<Customer | null>(null)
  const [orderId, setOrderId] = useState<string | null>(null)
  const [checkoutError, setCheckoutError] = useState("")

  console.log("Current customer: ", customer)


  useEffect(() => {
    const cust = localStorage.getItem("customer")
    if (cust) setCustomer(JSON.parse(cust))
  }, [])

  const createOrderMutation = useMutation({
    mutationFn: async () => {
      if (!customer?.merchantId) throw new Error("No merchant ID")

      const currency = items[0]?.currency || "SEK"
      const orderItems = items.map((item) => ({
        productId: item.id,
        quantity: item.quantity,
        unitPrice: item.price,
      }))

      const result = await ordersApi.create({
        merchantId: customer.merchantId,
        customerId: customer.id,
        total,
        currency,
        orderItems
      }) as unknown as { code: number; msg: string | null; data: { id: string } }

      if (result.code !== 1) {
        throw new Error(result.msg || "Failed to create order")
      }
      return result.data
    },
    onSuccess: (order) => {
      console.log("Order created successfully, orderId:", order.id)
      setOrderId(order.id)
    },
    onError: (error) => {
      setCheckoutError((error as Error).message || "Failed to create order")
    },
  })

  const handleCheckout = () => {
    if (!customer) {
      navigate("/login")
      return
    }
    createOrderMutation.mutate()
  }

  if (orderId) {
    return <CheckoutPage orderId={orderId} />
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <Header customer={customer} showBack />

      <main className="max-w-2xl mx-auto px-4 py-8">
        <h1 className="text-2xl font-bold mb-6">Shopping Cart</h1>

        {items.length === 0 ? (
          <div className="text-center py-8">
            <ShoppingCart className="w-16 h-16 mx-auto text-gray-300 mb-4" />
            <p className="text-gray-500 mb-4">Your cart is empty</p>
            <a href="/" className="text-blue-600 hover:underline">Continue Shopping</a>
          </div>
        ) : (
          <>
            <div className="bg-white rounded-lg shadow-sm divide-y">
              {items.map((item) => (
                <CartItemComponent
                  key={item.id}
                  item={item}
                  onUpdateQuantity={updateQuantity}
                  onRemove={removeItem}
                />
              ))}
            </div>

            <div className="mt-6 bg-white rounded-lg shadow-sm p-4">
              <div className="flex justify-between text-xl font-bold mb-4">
                <span>Total</span>
                <span>{formatCurrency(total)}</span>
              </div>
              {checkoutError && (
                <p className="text-red-500 text-sm mb-4">{checkoutError}</p>
              )}
              <button
                onClick={handleCheckout}
                disabled={createOrderMutation.isPending}
                className="w-full bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700 disabled:opacity-50 flex items-center justify-center gap-2"
              >
                <CreditCard className="w-5 h-5" />
                {createOrderMutation.isPending ? "Processing..." : customer ? "Checkout" : "Login to Checkout"}
              </button>
            </div>
          </>
        )}
      </main>
    </div>
  )
}