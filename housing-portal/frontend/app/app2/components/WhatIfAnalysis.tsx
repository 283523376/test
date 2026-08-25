'use client'

import { useState } from 'react'
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts'
import { Loader2, TrendingUp, Zap } from 'lucide-react'
import axios from 'axios'
import toast from 'react-hot-toast'

export function WhatIfAnalysis() {
  const [isLoading, setIsLoading] = useState(false)
  const [baseFeatures, setBaseFeatures] = useState<number[]>([])
  const [scenarios, setScenarios] = useState<any[]>([])
  const [results, setResults] = useState<any[]>([])

  const handleScenarioAnalysis = async () => {
    if (baseFeatures.length === 0) {
      toast.error('Please enter base property features first')
      return
    }

    setIsLoading(true)
    try {
      // Generate scenarios by varying key features
      const scenariosList = [
        { name: 'Base', features: baseFeatures },
        { name: '+10% Rooms', features: baseFeatures.map((v, i) => i === 5 ? v * 1.1 : v) },
        { name: '-10% Crime', features: baseFeatures.map((v, i) => i === 0 ? v * 0.9 : v) },
        { name: '+20% Location', features: baseFeatures.map((v, i) => i === 10 ? v * 1.2 : v) },
        { name: 'Best Case', features: baseFeatures.map((v, i) => {
          if (i === 0) return v * 0.7 // Lower crime
          if (i === 5) return v * 1.3 // More rooms
          if (i === 10) return v * 1.5 // Better location
          return v
        })},
        { name: 'Worst Case', features: baseFeatures.map((v, i) => {
          if (i === 0) return v * 1.5 // Higher crime
          if (i === 5) return v * 0.7 // Fewer rooms
          if (i === 10) return v * 0.7 // Worse location
          return v
        })},
      ]

      // Get predictions for all scenarios
      const predictions = await Promise.all(
        scenariosList.map(async (scenario) => {
          const response = await axios.post('http://localhost:8001/predict', {
            features: scenario.features,
          })
          return {
            name: scenario.name,
            price: response.data.prediction,
          }
        })
      )

      setScenarios(scenariosList)
      setResults(predictions)
      toast.success('What-if analysis completed!')
    } catch (error) {
      console.error('What-if analysis error:', error)
      toast.error('Failed to complete analysis')
    } finally {
      setIsLoading(false)
    }
  }

  return (
    <div className="space-y-6">
      <div className="bg-white dark:bg-gray-800 p-6 rounded-xl shadow-lg">
        <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
          What-If Scenario Analysis
        </h3>
        <p className="text-sm text-gray-600 dark:text-gray-300 mb-4">
          Enter base property features to generate scenarios and see how changes affect property value
        </p>

        <div className="grid grid-cols-3 gap-4 mb-4">
          {['CRIM', 'RM', 'PTRATIO', 'TAX', 'LSTAT', 'NOX'].map((field, index) => (
            <div key={field}>
              <label className="block text-sm text-gray-700 dark:text-gray-300 mb-1">
                {field}
              </label>
              <input
                type="number"
                step="any"
                onChange={(e) => {
                  const newFeatures = [...baseFeatures]
                  newFeatures[index] = parseFloat(e.target.value) || 0
                  setBaseFeatures(newFeatures)
                }}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white"
                placeholder="0"
              />
            </div>
          ))}
        </div>

        <button
          onClick={handleScenarioAnalysis}
          disabled={isLoading || baseFeatures.length === 0}
          className="w-full py-3 bg-purple-600 text-white rounded-lg hover:bg-purple-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
        >
          {isLoading ? (
            <>
              <Loader2 className="h-5 w-5 animate-spin" />
              Analyzing...
            </>
          ) : (
            <>
              <Zap className="h-5 w-5" />
              Run What-If Analysis
            </>
          )}
        </button>
      </div>

      {results.length > 0 && (
        <div className="bg-white dark:bg-gray-800 p-6 rounded-xl shadow-lg">
          <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
            Scenario Results
          </h3>

          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={results}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E5E7EB" />
                <XAxis dataKey="name" stroke="#6B7280" />
                <YAxis stroke="#6B7280" />
                <Tooltip
                  contentStyle={{
                    backgroundColor: '#1F2937',
                    border: 'none',
                    borderRadius: '8px',
                    color: '#F3F4F6',
                  }}
                />
                <Legend />
                <Line
                  type="monotone"
                  dataKey="price"
                  stroke="#8B5CF6"
                  strokeWidth={2}
                  dot={{ fill: '#8B5CF6', r: 6 }}
                />
              </LineChart>
            </ResponsiveContainer>
          </div>

          <div className="grid grid-cols-3 gap-4 mt-4">
            <div className="bg-green-50 dark:bg-green-900 p-4 rounded-lg">
              <p className="text-sm text-green-600 dark:text-green-300">Best Case</p>
              <p className="text-lg font-bold text-green-700 dark:text-green-200">
                ${Math.max(...results.map(r => r.price)).toLocaleString()}
              </p>
            </div>
            <div className="bg-purple-50 dark:bg-purple-900 p-4 rounded-lg">
              <p className="text-sm text-purple-600 dark:text-purple-300">Base Case</p>
              <p className="text-lg font-bold text-purple-700 dark:text-purple-200">
                ${results.find(r => r.name === 'Base')?.price.toLocaleString()}
              </p>
            </div>
            <div className="bg-red-50 dark:bg-red-900 p-4 rounded-lg">
              <p className="text-sm text-red-600 dark:text-red-300">Worst Case</p>
              <p className="text-lg font-bold text-red-700 dark:text-red-200">
                ${Math.min(...results.map(r => r.price)).toLocaleString()}
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}