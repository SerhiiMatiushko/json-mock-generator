import { Braces, Eraser, FlaskConical, ScanSearch } from 'lucide-react'
import { Loader } from './Loader'

interface JsonInputPanelProps {
  value: string
  onChange: (value: string) => void
  onAnalyze: () => void
  onClear: () => void
  onUseExample: () => void
  isLoading: boolean
}

export function JsonInputPanel({
  value,
  onChange,
  onAnalyze,
  onClear,
  onUseExample,
  isLoading,
}: JsonInputPanelProps) {
  const size = new Blob([value]).size

  return (
    <section className="panel input-panel" aria-labelledby="input-heading">
      <div className="panel-heading">
        <div>
          <span className="eyebrow"><Braces size={14} /> Вхідні дані</span>
          <h2 id="input-heading">Клієнтський JSON</h2>
        </div>
        <button className="text-button" type="button" onClick={onUseExample} disabled={isLoading}>
          <FlaskConical size={15} /> Вставити приклад
        </button>
      </div>

      <div className="editor-shell">
        <div className="editor-bar" aria-hidden="true">
          <span /><span /><span />
          <code>payload.json</code>
        </div>
        <textarea
          value={value}
          onChange={(event) => onChange(event.target.value)}
          placeholder={'{\n  "customer": {\n    "id": "..."\n  }\n}'}
          aria-label="JSON для аналізу"
          spellCheck={false}
          disabled={isLoading}
        />
        <div className="editor-footer">
          <span>{value ? `${value.split('\n').length} рядків` : 'Очікує на JSON'}</span>
          <span className={size > 1_048_576 ? 'size-danger' : ''}>{(size / 1024).toFixed(1)} KB / 1024 KB</span>
        </div>
      </div>

      <div className="panel-actions">
        <button className="button button-primary" type="button" onClick={onAnalyze} disabled={!value.trim() || isLoading || size > 1_048_576}>
          {isLoading ? <Loader label="Аналізуємо…" /> : <><ScanSearch size={18} /> Аналіз</>}
        </button>
        <button className="button button-quiet" type="button" onClick={onClear} disabled={!value && !isLoading}>
          <Eraser size={17} /> Очистити
        </button>
      </div>
    </section>
  )
}
