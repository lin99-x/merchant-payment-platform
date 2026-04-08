import { Link } from "react-router-dom"
import { ShoppingCart, LogOut } from "lucide-react"
import { useCart } from "../context/CartContext"
import type { Customer } from "../lib/types"

interface HeaderProps {
  customer: Customer | null
  onLogout?: () => void
  showBack?: boolean
}

export function Header({ customer, onLogout, showBack }: HeaderProps) {
  const { items } = useCart()
  const cartCount = items.reduce((sum, item) => sum + item.quantity, 0)

  return (
    <header className="bg-white shadow-sm sticky top-0 z-10">
      <div className="max-w-4xl mx-auto px-4 py-4 flex items-center justify-between">
        {showBack ? (
          <Link to="/" className="text-xl font-bold">← Back to Store</Link>
        ) : (
          <h1 className="text-xl font-bold">My Store</h1>
        )}
        <div className="flex items-center gap-4">
          {customer ? (
            <>
              <span className="text-sm text-gray-600">{customer.name}</span>
              <button onClick={onLogout} className="p-2 hover:bg-gray-100 rounded-full">
                <LogOut className="w-5 h-5" />
              </button>
            </>
          ) : (
            <Link to="/login" className="text-sm text-blue-600 hover:underline">
              Login
            </Link>
          )}
          <Link to="/cart" className="relative p-2 hover:bg-gray-100 rounded-full">
            <ShoppingCart className="w-6 h-6" />
            {cartCount > 0 && (
              <span className="absolute -top-1 -right-1 bg-red-500 text-white text-xs w-5 h-5 rounded-full flex items-center justify-center">
                {cartCount}
              </span>
            )}
          </Link>
        </div>
      </div>
    </header>
  )
}