import { CheckCircle2 } from 'lucide-react'
import { CopyButton } from './CopyButton'

export function MockJsonResult({ mockJson }: { mockJson: string }) {
  return (
    <section className="panel mock-panel" aria-labelledby="mock-heading">
      <div className="panel-heading">
        <div>
          <span className="eyebrow success-eyebrow"><CheckCircle2 size={14} /> Структуру перевірено</span>
          <h2 id="mock-heading">Згенерований mock JSON</h2>
        </div>
        <CopyButton value={mockJson} label="Скопіювати mock JSON" />
      </div>
      <pre className="mock-code">{mockJson}</pre>
    </section>
  )
}
