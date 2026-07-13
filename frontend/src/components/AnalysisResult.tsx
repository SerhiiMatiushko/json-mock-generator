import { FileText, Sparkles } from 'lucide-react'
import type { AnalyzeJsonResponse } from '../types/api'
import { CopyButton } from './CopyButton'
import { FieldDescriptionTable } from './FieldDescriptionTable'
import { Loader } from './Loader'

interface AnalysisResultProps {
  analysis: AnalyzeJsonResponse
  onGenerate: () => void
  isGenerating: boolean
}

export function AnalysisResult({ analysis, onGenerate, isGenerating }: AnalysisResultProps) {
  const copyValue = `${analysis.description}\n\n${analysis.generationPrompt}`

  return (
    <section className="results-stack" aria-live="polite">
      <div className="panel summary-panel">
        <div className="panel-heading result-heading">
          <div>
            <span className="eyebrow"><FileText size={14} /> Результат аналізу</span>
            <h2>Структура розібрана</h2>
          </div>
          <span className="field-count">{analysis.fields.length} полів</span>
        </div>
        <p className="summary-copy">{analysis.description}</p>
        <CopyButton value={copyValue} label="Скопіювати опис" />
      </div>

      <div className="panel fields-panel">
        <div className="panel-heading">
          <div>
            <span className="eyebrow">Контракт даних</span>
            <h2>Опис полів</h2>
          </div>
        </div>
        <FieldDescriptionTable fields={analysis.fields} />
      </div>

      <div className="panel prompt-panel">
        <div className="panel-heading">
          <div>
            <span className="eyebrow"><Sparkles size={14} /> Готова інструкція</span>
            <h2>Generation prompt</h2>
          </div>
          <CopyButton value={analysis.generationPrompt} label="Скопіювати prompt" />
        </div>
        <pre>{analysis.generationPrompt}</pre>
        <button className="button button-primary generate-button" type="button" onClick={onGenerate} disabled={isGenerating}>
          {isGenerating ? <Loader label="Генеруємо mock JSON…" /> : <><Sparkles size={18} /> Згенерувати mock JSON</>}
        </button>
      </div>
    </section>
  )
}
