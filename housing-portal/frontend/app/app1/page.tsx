'use client'

import { useState, useEffect } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import * as z from 'zod'
import { toast } from 'react-hot-toast'
import { Loader2, History, TrendingUp, ArrowLeftRight } from 'lucide-react'
import { PropertyForm } from './components/PropertyForm'
import { PredictionResults } from './components/PredictionResults'
import { PredictionHistory } from './components/PredictionHistory'
import { ComparisonView } from './components/ComparisonView'
import { usePropertyEstimates } from './hooks/usePropertyEstimates'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'

const schema = z.object({
  features: z.array(z.number()).min(1, 'At least one feature is required'),
})

type FormData = z.infer<typeof schema>

export default function App1Page() {
  const [activeTab, setActiveTab] = useState('estimate')
  const [featureNames, setFeatureNames] = useState<string[]>([])
  const {
    predict,
    isLoading,
    prediction,
    history,
    comparisonData,
    addToComparison,
    removeFromComparison,
    clearComparison
  } = usePropertyEstimates()

  useEffect(() => {
    // Fetch feature names from the API
    fetch('http://localhost:8001/feature-names')
      .then(res => res.json())
      .then(data => setFeatureNames(data.features))
      .catch(err => console.error('Failed to fetch feature names:', err))
  }, [])

  const onSubmit = async (data: FormData) => {
    try {
      await predict(data.features)
      toast.success('Prediction completed successfully!')
    } catch (error) {
      toast.error('Failed to get prediction. Please try again.')
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold text-gray-900 dark:text-white">
          Property Value Estimator
        </h1>
      </div>

      <Tabs value={activeTab} onValueChange={setActiveTab} className="space-y-6">
        <TabsList>
          <TabsTrigger value="estimate" className="flex items-center gap-2">
            <TrendingUp className="h-4 w-4" />
            Estimate Property
          </TabsTrigger>
          <TabsTrigger value="history" className="flex items-center gap-2">
            <History className="h-4 w-4" />
            History
          </TabsTrigger>
          <TabsTrigger value="compare" className="flex items-center gap-2">
            <ArrowLeftRight className="h-4 w-4" />
            Compare
          </TabsTrigger>
        </TabsList>

        <TabsContent value="estimate">
          <div className="grid lg:grid-cols-2 gap-6">
            <div className="bg-white dark:bg-gray-800 p-6 rounded-xl shadow-lg">
              <PropertyForm
                featureNames={featureNames}
                onSubmit={onSubmit}
                isLoading={isLoading}
              />
            </div>
            <div className="bg-white dark:bg-gray-800 p-6 rounded-xl shadow-lg">
              <PredictionResults
                prediction={prediction}
                isLoading={isLoading}
                onAddToComparison={addToComparison}
              />
            </div>
          </div>
        </TabsContent>

        <TabsContent value="history">
          <PredictionHistory history={history} />
        </TabsContent>

        <TabsContent value="compare">
          <ComparisonView
            data={comparisonData}
            onRemove={removeFromComparison}
            onClear={clearComparison}
          />
        </TabsContent>
      </Tabs>
    </div>
  )
}