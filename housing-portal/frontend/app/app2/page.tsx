'use client'

import { useState, useEffect } from 'react'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { DashboardOverview } from './components/DashboardOverview'
import { MarketFilters } from './components/MarketFilters'
import { WhatIfAnalysis } from './components/WhatIfAnalysis'
import { DataTable } from './components/DataTable'
import { useMarketData } from './hooks/useMarketData'

export default function App2Page() {
  const [activeTab, setActiveTab] = useState('overview')
  const [filters, setFilters] = useState({
    minPrice: 0,
    maxPrice: 1000000,
    minRooms: 0,
    maxRooms: 10,
    location: '',
  })

  const { data, isLoading, stats, fetchMarketData } = useMarketData()

  useEffect(() => {
    fetchMarketData(filters)
  }, [filters])

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold text-gray-900 dark:text-white">
          Property Market Analysis
        </h1>
      </div>

      <div className="bg-white dark:bg-gray-800 p-4 rounded-xl shadow-lg">
        <MarketFilters filters={filters} onFilterChange={setFilters} />
      </div>

      <Tabs value={activeTab} onValueChange={setActiveTab} className="space-y-6">
        <TabsList>
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="data">Data Explorer</TabsTrigger>
          <TabsTrigger value="whatif">What-If Analysis</TabsTrigger>
        </TabsList>

        <TabsContent value="overview">
          <DashboardOverview stats={stats} isLoading={isLoading} />
        </TabsContent>

        <TabsContent value="data">
          <DataTable data={data} isLoading={isLoading} />
        </TabsContent>

        <TabsContent value="whatif">
          <WhatIfAnalysis />
        </TabsContent>
      </Tabs>
    </div>
  )
}