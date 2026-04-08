import { formatCurrency } from "../lib/api"
import type { Product, CartItem } from "../lib/types"

interface ProductCardProps {
  product: Product
  onAddToCart: (item: CartItem) => void
}

export function ProductCard({ product, onAddToCart }: ProductCardProps) {
  return (
    <div className="bg-white rounded-lg shadow-sm overflow-hidden">
      {product.imageUrl ? (
        <img
          src={product.imageUrl}
          alt={product.name}
          className="w-full h-48 object-cover"
        />
      ) : (
        <div className="w-full h-48 bg-gray-100 flex items-center justify-center">
          <span className="text-gray-400">No Image</span>
        </div>
      )}
      <div className="p-4">
        <h3 className="font-semibold text-lg">{product.name}</h3>
        <p className="text-gray-500 text-sm mb-3">
          {product.description || "No description"}
        </p>
        <div className="flex items-center justify-between">
          <span className="text-xl font-bold">
            {formatCurrency(product.price, product.currency)}
          </span>
          <button
            onClick={() => onAddToCart({
              id: product.id,
              name: product.name,
              price: product.price,
              currency: product.currency,
              quantity: 1,
              imageUrl: product.imageUrl,
            })}
            className="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700"
          >
            Add to Cart
          </button>
        </div>
      </div>
    </div>
  )
}