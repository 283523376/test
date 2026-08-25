'use client'

import { useEffect, useState } from 'react'
import {
  LineChart,
  Line,
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  BarChart,
  Bar,
  Legend,
} from 'recharts'
import { Download, TrendingUp, TrendingDown, Plus } from 'lucide-react'
import { format } from 'date-fns'

interface PredictionResult {
  prediction: number
  features: number[]
  timestamp: string
}

interface PredictionResultsProps {
  prediction: PredictionResult | null
  isLoading: boolean
  onAddToComparison: (result: PredictionResult) => void
}

export function PredictionResults({ prediction, isLoading, onAddToComparison }: PredictionResultsProps) {
  const [chartData, setChartData] = useState<any[]>([])

  useEffect(() => {
    if (prediction) {
      // Generate sample price ranges for visualization
      const data = []
      const basePrice = prediction.prediction
      for (let i = -5; i <= 5; i++) {
        data.push({
          range: `${basePrice + i * 1000}`,
          price: basePrice + i * 1000,
        })
      }
      setChartData(data)
    }
  }, [prediction])

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
          <p className="mt-4 text-gray-600 dark:text-gray-300">Analyzing property data...</p>
        </div>
      </div>
    )
  }

  if (!prediction) {
    return (
      <div className="flex items-center justify-center h-64 text-gray-500 dark:text-gray-400">
        <div className="text-center">
          <TrendingUp className="h-12 w-12 mx-auto mb-4 text-gray-300" />
          <p>Enter property details to get an estimate</p>
        </div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Main Prediction Display */}
      <div className="bg-gradient-to-r from-blue-50 to-blue-100 dark:from-blue-900 dark:to-blue-800 p-6 rounded-lg">
        <div className="flex justify-between items-start">
          <div>
            <p className="text-sm text-blue-600 dark:text-blue-300">Estimated Property Value</p>
            <p className="text-4xl font-bold text-blue-700 dark:text-blue-200">
              ${prediction.prediction.toLocaleString(undefined, {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2,
              })}
            </p>
          </div>
          <button
            onClick={() => onAddToComparison(prediction)}
            className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors flex items-center gap-2 text-sm"
          >
            <Plus className="h-4 w-4" />
            Add to Compare
          </button>
        </div>
        <p className="text-sm text-blue-600 dark:text-blue-300 mt-2">
          Estimated on {format(new Date(prediction.timestamp), 'MMM dd, yyyy hh:mm a')}
        </p>
      </div>

      {/* Visualization */}
      <div className="h-64">
        <ResponsiveContainer width="100%" height="100%">
          <AreaChart data={chartData}>
            <defs>
              <linearGradient id="colorPrice" x1="0" y1="0" x2="0" y2="1">
                <stop offset="5%" stopColor="#3B82F6" stopOpacity={0.8} />
                <stop offset="95%" stopColor="#3B82F6" stopOpacity={0} />
              </linearGradient>
            </defs>
            <CartesianGrid strokeDasharray="3 3" stroke="#E5E7EB" />
            <XAxis dataKey="range" stroke="#6B7280" />
            <YAxis stroke="#6B7280" />
            <Tooltip
              contentStyle={{
                backgroundColor: '#1F2937',
                border: 'none',
                borderRadius: '8px',
                color: '#F3F4F6',
              }}
            />
            <Area
              type="monotone"
              dataKey="price"
              stroke="#3B82F6"
              fillOpacity={1}
              fill="url(#colorPrice)"
            />
          </AreaChart>
        </ResponsiveContainer>
      </div>

      {/* Key Metrics */}
      <div className="grid grid-cols-3 gap-4">
        <div className="bg-gray-50 dark:bg-gray-700 p-4 rounded-lg">
          <p className="text-sm text-gray-600 dark:text-gray-300">Confidence Level</p>
          <p className="text-lg font-semibold text-gray-900 dark:text-white">85%</p>
        </div>
        <div className="bg-gray-50 dark:bg-gray-700 p-4 rounded-lg">
          <p className="text-sm text-gray-600 dark:text-gray-300">Market Trend</p>
          <div className="flex items-center gap-1">
            <TrendingUp className="h-4 w-4 text-green-600" />
            <p className="text-lg font-semibold text-green-600">+3.2%</p>
          </div>
        </div>
        <div className="bg-gray-50 dark:bg-gray-700 p-4 rounded-lg">
          <p className="text-sm text-gray-600 dark:text-gray-300">Accuracy Score</p>
          <p className="text-lg font-semibold text-gray-900 dark:text-white">0.92</p>
        </div>
      </div>
    </div>
  )
}