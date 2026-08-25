'use client'

import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import * as z from 'zod'
import { Loader2, Info } from 'lucide-react'
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip'

const formSchema = z.object({
  CRIM: z.number().min(0, 'Must be positive').default(0),
  ZN: z.number().min(0).max(100).default(0),
  INDUS: z.number().min(0).max(100).default(0),
  CHAS: z.number().min(0).max(1).default(0),
  NOX: z.number().min(0).max(1).default(0),
  RM: z.number().min(0).max(10).default(0),
  AGE: z.number().min(0).max(100).default(0),
  DIS: z.number().min(0).max(20).default(0),
  RAD: z.number().min(0).max(24).default(0),
  TAX: z.number().min(0).max(1000).default(0),
  PTRATIO: z.number().min(0).max(30).default(0),
  B: z.number().min(0).max(500).default(0),
  LSTAT: z.number().min(0).max(100).default(0),
})

type FormValues = z.infer<typeof formSchema>

interface PropertyFormProps {
  featureNames: string[]
  onSubmit: (data: { features: number[] }) => void
  isLoading: boolean
}

const fieldDescriptions: Record<string, string> = {
  CRIM: 'Per capita crime rate by town',
  ZN: 'Proportion of residential land zoned for lots over 25,000 sq.ft',
  INDUS: 'Proportion of non-retail business acres per town',
  CHAS: 'Charles River dummy variable (1 if tract bounds river; 0 otherwise)',
  NOX: 'Nitric oxides concentration (parts per 10 million)',
  RM: 'Average number of rooms per dwelling',
  AGE: 'Proportion of owner-occupied units built prior to 1940',
  DIS: 'Weighted distances to five Boston employment centres',
  RAD: 'Index of accessibility to radial highways',
  TAX: 'Full-value property-tax rate per $10,000',
  PTRATIO: 'Pupil-teacher ratio by town',
  B: '1000(Bk - 0.63)^2 where Bk is the proportion of Black people by town',
  LSTAT: 'Percentage of lower status of the population',
}

export function PropertyForm({ featureNames, onSubmit, isLoading }: PropertyFormProps) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<FormValues>({
    resolver: zodResolver(formSchema),
    defaultValues: {
      CRIM: 0.00632,
      ZN: 18.0,
      INDUS: 2.31,
      CHAS: 0,
      NOX: 0.538,
      RM: 6.575,
      AGE: 65.2,
      DIS: 4.09,
      RAD: 1,
      TAX: 296,
      PTRATIO: 15.3,
      B: 396.9,
      LSTAT: 4.98,
    },
  })

  const onSubmitForm = (data: FormValues) => {
    const features = Object.values(data)
    onSubmit({ features })
  }

  // Use the provided feature names or fallback to default
  const displayFields = featureNames.length > 0 ? featureNames : Object.keys(formSchema.shape)

  return (
    <form onSubmit={handleSubmit(onSubmitForm)} className="space-y-4">
      <div className="grid grid-cols-2 gap-4 max-h-[400px] overflow-y-auto pr-2">
        {displayFields.map((field) => {
          const fieldKey = field as keyof FormValues
          return (
            <div key={field} className="space-y-1">
              <label className="flex items-center gap-1 text-sm font-medium text-gray-700 dark:text-gray-300">
                {field}
                <TooltipProvider>
                  <Tooltip>
                    <TooltipTrigger asChild>
                      <Info className="h-3 w-3 text-gray-400 cursor-help" />
                    </TooltipTrigger>
                    <TooltipContent>
                      <p className="max-w-xs text-xs">
                        {fieldDescriptions[field] || `Enter ${field} value`}
                      </p>
                    </TooltipContent>
                  </Tooltip>
                </TooltipProvider>
              </label>
              <input
                {...register(fieldKey, { valueAsNumber: true })}
                type="number"
                step="any"
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md shadow-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white"
                disabled={isLoading}
              />
              {errors[fieldKey] && (
                <p className="text-xs text-red-600">{errors[fieldKey]?.message}</p>
              )}
            </div>
          )
        })}
      </div>

      <button
        type="submit"
        disabled={isLoading}
        className="w-full py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
      >
        {isLoading ? (
          <>
            <Loader2 className="h-5 w-5 animate-spin" />
            Estimating...
          </>
        ) : (
          'Estimate Property Value'
        )}
      </button>
    </form>
  )
}