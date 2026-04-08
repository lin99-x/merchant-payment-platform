import { formatCurrency } from "../lib/api"
import type { CartItem as CartItemType } from "../lib/types"

interface CartItemProps {
  item: CartItemType
  onUpdateQuantity: (id: string, quantity: number) => void
  onRemove: (id: string) => void
}

export function CartItem({ item, onUpdateQuantity, onRemove }: CartItemProps) {
  return (
    <div className="p-4 flex gap-4">
      {item.imageUrl && (
        <img src={item.imageUrl} alt={item.name} className="w-20 h-20 object-cover rounded" />
      )}
      <div className="flex-1">
        <h3 className="font-semibold">{item.name}</h3>
        <p className="text-gray-500">{formatCurrency(item.price, item.currency)}</p>
      </div>
      <div className="flex items-center gap-2">
        <button
          onClick={() => onUpdateQuantity(item.id, item.quantity - 1)}
          className="w-8 h-8 border rounded hover:bg-gray-50"
        >
          -
        </button>
        <span className="w-8 text-center">{item.quantity}</span>
        <button
          onClick={() => onUpdateQuantity(item.id, item.quantity + 1)}
          className="w-8 h-8 border rounded hover:bg-gray-50"
        >
          +
        </button>
        <button
          onClick={() => onRemove(item.id)}
          className="ml-2 text-red-500 hover:text-red-700"
        >
          ×
        </button>
      </div>
    </div>
  )
}