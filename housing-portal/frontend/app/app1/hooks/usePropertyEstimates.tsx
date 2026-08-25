'use client'

import { useState, useCallback } from 'react'
import { v4 as uuidv4 } from 'uuid'
import axios from 'axios'

interface PredictionResult {
  prediction: number
  features: number[]
  timestamp: string
}

interface HistoryItem extends PredictionResult {
  id: string
}

export function usePropertyEstimates() {
  const [isLoading, setIsLoading] = useState(false)
  const [prediction, setPrediction] = useState<PredictionResult | null>(null)
  const [history, setHistory] = useState<HistoryItem[]>([])
  const [comparisonData, setComparisonData] = useState<HistoryItem[]>([])

  const predict = useCallback(async (features: number[]) => {
    setIsLoading(true)
    try {
      const response = await axios.post('http://localhost:8001/predict', {
        features,
      })

      const result: PredictionResult = {
        prediction: response.data.prediction,
        features: response.data.features || features,
        timestamp: new Date().toISOString(),
      }

      setPrediction(result)

      // Add to history
      const historyItem: HistoryItem = {
        ...result,
        id: uuidv4(),
      }
      setHistory(prev => [historyItem, ...prev].slice(0, 50)) // Keep last 50

      return result
    } catch (error) {
      console.error('Prediction error:', error)
      throw error
    } finally {
      setIsLoading(false)
    }
  }, [])

  const addToComparison = useCallback((result: PredictionResult) => {
    const item: HistoryItem = {
      ...result,
      id: uuidv4(),
    }
    setComparisonData(prev => [...prev, item])
  }, [])

  const removeFromComparison = useCallback((id: string) => {
    setComparisonData(prev => prev.filter(item => item.id !== id))
  }, [])

  const clearComparison = useCallback(() => {
    setComparisonData([])
  }, [])

  return {
    isLoading,
    prediction,
    history,
    comparisonData,
    predict,
    addToComparison,
    removeFromComparison,
    clearComparison,
  }
}