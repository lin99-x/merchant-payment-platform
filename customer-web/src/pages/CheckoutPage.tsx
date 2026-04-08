import { useState, useEffect } from "react"
import { CheckCircle } from "lucide-react"
import { paymentsApi } from "../lib/api"

interface CheckoutPageProps {
  orderId: string
}

export function CheckoutPage({ orderId }: CheckoutPageProps) {
  const [paymentStatus, setPaymentStatus] = useState<string>("PENDING")
  const [polling, setPolling] = useState(true)

  useEffect(() => {
    const checkPayment = async () => {
      try {
        const result = await paymentsApi.getStatus(orderId)
        if (result.data?.status === "SUCCEEDED") {
          setPaymentStatus("SUCCEEDED")
          setPolling(false)
        } else if (result.data?.status === "FAILED") {
          setPaymentStatus("FAILED")
          setPolling(false)
        }
      } catch (error) {
        console.error("Payment check error:", error)
      }
    }

    if (polling) {
      const interval = setInterval(checkPayment, 3000)
      return () => clearInterval(interval)
    }
  }, [orderId, polling])

  return (
    <div className="min-h-screen bg-gray-50 flex items-center justify-center">
      <div className="max-w-md w-full p-8 bg-white rounded-lg shadow-md text-center">
        {paymentStatus === "PENDING" && (
          <>
            <div className="w-16 h-16 mx-auto mb-4 border-4 border-blue-500 border-t-transparent rounded-full animate-spin" />
            <h2 className="text-xl font-semibold mb-2">Payment Pending</h2>
            <p className="text-gray-500 mb-4">Please complete your payment...</p>
            <a href="/" className="text-blue-600 hover:underline text-sm">
              Return to store
            </a>
          </>
        )}

        {paymentStatus === "SUCCEEDED" && (
          <>
            <CheckCircle className="w-16 h-16 mx-auto mb-4 text-green-500" />
            <h2 className="text-xl font-semibold mb-2">Payment Successful!</h2>
            <p className="text-gray-500 mb-4">Thank you for your purchase</p>
            <a href="/" className="text-blue-600 hover:underline">
              Continue Shopping
            </a>
          </>
        )}

        {paymentStatus === "FAILED" && (
          <>
            <div className="w-16 h-16 mx-auto mb-4 text-red-500">✕</div>
            <h2 className="text-xl font-semibold mb-2">Payment Failed</h2>
            <p className="text-gray-500 mb-4">Please try again</p>
            <a href="/cart" className="text-blue-600 hover:underline">
              Back to Cart
            </a>
          </>
        )}
      </div>
    </div>
  )
}