import { ArrowDown, ShieldAlert } from 'lucide-react'
import { useState } from 'react'
import { analyzeJson, generateMockJson } from './api/jsonMockApi'
import { AnalysisResult } from './components/AnalysisResult'
import { ErrorAlert } from './components/ErrorAlert'
import { JsonInputPanel } from './components/JsonInputPanel'
import { MockJsonResult } from './components/MockJsonResult'
import type { AnalyzeJsonResponse } from './types/api'

const EXAMPLE_JSON = `{
  "customer": {
    "id": "c4c7ce98-7348-4b35-a85c-cbe7b3f60629",
    "firstName": "Olena",
    "lastName": "Koval",
    "email": "olena.koval@example.com",
    "phone": "+380 67 123 45 67",
    "registeredAt": "2025-11-18T09:24:00Z",
    "active": true
  },
  "order": {
    "number": "ORD-10482",
    "status": "processing",
    "currency": "EUR",
    "totalAmount": 149.90,
    "items": [
      {
        "sku": "SKU-8841",
        "name": "Wireless keyboard",
        "quantity": 1,
        "unitPrice": 149.90
      }
    ]
  }
}`

function getErrorMessage(error: unknown) {
  return error instanceof Error ? error.message : 'Сталася неочікувана помилка.'
}

export default function App() {
  const [jsonInput, setJsonInput] = useState('')
  const [analysis, setAnalysis] = useState<AnalyzeJsonResponse | null>(null)
  const [mockJson, setMockJson] = useState('')
  const [error, setError] = useState('')
  const [isAnalyzing, setIsAnalyzing] = useState(false)
  const [isGenerating, setIsGenerating] = useState(false)

  const handleInputChange = (value: string) => {
    setJsonInput(value)
    setAnalysis(null)
    setMockJson('')
    setError('')
  }

  const handleAnalyze = async () => {
    setIsAnalyzing(true)
    setError('')
    setMockJson('')
    try {
      const result = await analyzeJson(jsonInput)
      setAnalysis(result)
      window.setTimeout(() => document.getElementById('results')?.scrollIntoView({ behavior: 'smooth' }), 50)
    } catch (requestError) {
      setAnalysis(null)
      setError(getErrorMessage(requestError))
    } finally {
      setIsAnalyzing(false)
    }
  }

  const handleGenerate = async () => {
    if (!analysis) return
    setIsGenerating(true)
    setError('')
    try {
      const result = await generateMockJson(jsonInput, analysis.generationPrompt)
      setMockJson(result.mockJson)
      window.setTimeout(() => document.getElementById('mock-result')?.scrollIntoView({ behavior: 'smooth' }), 50)
    } catch (requestError) {
      setError(getErrorMessage(requestError))
    } finally {
      setIsGenerating(false)
    }
  }

  const clear = () => {
    setJsonInput('')
    setAnalysis(null)
    setMockJson('')
    setError('')
  }

  return (
    <div className="app-shell">
      <header className="site-header">
        <a href="#top" className="brand" aria-label="JSON Mock Data Generator — на початок">
          <span className="brand-mark">{'{ }'}</span>
          <span>JSON Mock</span>
        </a>
        <span className="local-badge"><i /> Privacy-first workflow</span>
      </header>

      <main id="top">
        <section className="hero">
          <div className="hero-kicker"><span>01</span> Analyze <ArrowDown size={14} /> <span>02</span> Generate</div>
          <h1>JSON Mock Data<br /><em>Generator</em></h1>
          <p>Перетворіть клієнтський JSON на зрозумілий контракт даних і створіть новий набір mock-значень — зі збереженням кожного поля, типу та вкладеності.</p>
        </section>

        <div className="privacy-note">
          <ShieldAlert size={20} aria-hidden="true" />
          <p><strong>Подбайте про приватність.</strong> Не вставляйте реальні персональні або конфіденційні дані, якщо не впевнені, куди вони передаються.</p>
        </div>

        {error && <ErrorAlert message={error} onClose={() => setError('')} />}

        <JsonInputPanel
          value={jsonInput}
          onChange={handleInputChange}
          onAnalyze={handleAnalyze}
          onClear={clear}
          onUseExample={() => handleInputChange(EXAMPLE_JSON)}
          isLoading={isAnalyzing}
        />

        {analysis && (
          <div id="results">
            <AnalysisResult analysis={analysis} onGenerate={handleGenerate} isGenerating={isGenerating} />
          </div>
        )}

        {mockJson && <div id="mock-result"><MockJsonResult mockJson={mockJson} /></div>}
      </main>

      <footer>
        <span>JSON Mock Data Generator</span>
        <span>Дані не зберігаються в базі</span>
      </footer>
    </div>
  )
}
