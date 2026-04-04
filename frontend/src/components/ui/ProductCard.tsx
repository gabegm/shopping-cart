import { Link } from 'react-router-dom'
import { StarRating } from '../ui/StarRating'
import type { ProductResponse } from '../../types'

interface Props {
  product: ProductResponse
}

export function ProductCard({ product }: Props) {
  const hasDiscount = product.saleValue != null
  return (
    <Link to={`/products/${product.id}`}
      className="group border border-gray-200 rounded-lg overflow-hidden hover:shadow-md transition-shadow bg-white flex flex-col">
      <div className="aspect-square bg-gray-100 overflow-hidden">
        <img
          src={`/images/${product.imageUrl}`}
          alt={product.name}
          className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-200"
          onError={(e) => { (e.target as HTMLImageElement).src = '/placeholder.png' }}
        />
      </div>
      <div className="p-3 flex flex-col gap-1 flex-1">
        <p className="text-xs text-gray-400">{product.categoryName}</p>
        <h3 className="text-sm font-medium text-gray-800 line-clamp-2">{product.name}</h3>
        <StarRating rating={product.avgRating} count={product.reviewCount} />
        <div className="mt-auto pt-2 flex items-baseline gap-2">
          <span className="text-base font-semibold text-gray-900">
            €{product.effectivePrice.toFixed(2)}
          </span>
          {hasDiscount && (
            <span className="text-xs line-through text-gray-400">€{product.price.toFixed(2)}</span>
          )}
          {hasDiscount && (
            <span className="text-xs text-green-600 font-medium">-{product.saleValue}%</span>
          )}
        </div>
      </div>
    </Link>
  )
}
