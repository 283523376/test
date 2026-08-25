import { ArrowRight, Building2, BarChart3, Shield } from 'lucide-react'
import Link from 'next/link'

export default function HomePage() {
  return (
    <div className="space-y-12">
      {/* Hero Section */}
      <section className="text-center py-12">
        <h1 className="text-4xl md:text-5xl font-bold text-gray-900 dark:text-white mb-4">
          Intelligent Property Management Platform
        </h1>
        <p className="text-xl text-gray-600 dark:text-gray-300 max-w-3xl mx-auto">
          Leverage advanced machine learning models to estimate property values
          and analyze market trends
        </p>
        <div className="mt-8 flex flex-wrap justify-center gap-4">
          <Link
            href="/app1"
            className="inline-flex items-center px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
          >
            Start Estimating <ArrowRight className="ml-2 h-5 w-5" />
          </Link>
        </div>
      </section>

      {/* Features Grid */}
      <section className="grid md:grid-cols-3 gap-8">
        <div className="bg-white dark:bg-gray-800 p-6 rounded-xl shadow-lg">
          <Building2 className="h-12 w-12 text-blue-600 mb-4" />
          <h3 className="text-xl font-semibold text-gray-900 dark:text-white mb-2">
            Property Value Estimator
          </h3>
          <p className="text-gray-600 dark:text-gray-300">
            Get instant property valuations using our ML-powered regression model.
            Analyze multiple properties side-by-side.
          </p>
          <Link
            href="/app1"
            className="inline-flex items-center mt-4 text-blue-600 hover:text-blue-700"
          >
            Try it now <ArrowRight className="ml-2 h-4 w-4" />
          </Link>
        </div>

        <div className="bg-white dark:bg-gray-800 p-6 rounded-xl shadow-lg">
          <BarChart3 className="h-12 w-12 text-green-600 mb-4" />
          <h3 className="text-xl font-semibold text-gray-900 dark:text-white mb-2">
            Market Analysis
          </h3>
          <p className="text-gray-600 dark:text-gray-300">
            Explore market trends, visualize property distributions, and run
            what-if scenarios for investment decisions.
          </p>
          <Link
            href="/app2"
            className="inline-flex items-center mt-4 text-green-600 hover:text-green-700"
          >
            Explore now <ArrowRight className="ml-2 h-4 w-4" />
          </Link>
        </div>

        <div className="bg-white dark:bg-gray-800 p-6 rounded-xl shadow-lg">
          <Shield className="h-12 w-12 text-purple-600 mb-4" />
          <h3 className="text-xl font-semibold text-gray-900 dark:text-white mb-2">
            Data-Driven Insights
          </h3>
          <p className="text-gray-600 dark:text-gray-300">
            Make informed decisions with comprehensive data analysis,
            exportable reports, and interactive visualizations.
          </p>
        </div>
      </section>
    </div>
  )
}