import type { FieldDescription } from '../types/api'

function renderExample(value: unknown) {
  if (value === null) return 'null'
  if (typeof value === 'string') return value
  return JSON.stringify(value)
}

export function FieldDescriptionTable({ fields }: { fields: FieldDescription[] }) {
  return (
    <div className="table-shell">
      <table>
        <thead>
          <tr>
            <th>Path</th>
            <th>Type</th>
            <th>Example</th>
            <th>Description</th>
            <th>Mock rule</th>
          </tr>
        </thead>
        <tbody>
          {fields.map((field) => (
            <tr key={field.path}>
              <td data-label="Path"><code className="path-code">{field.path}</code></td>
              <td data-label="Type">
                <span className={`type-badge type-${field.type}`}>{field.type}</span>
                {field.format && field.format !== field.type && <small>{field.format}</small>}
              </td>
              <td data-label="Example"><code className="example-code">{renderExample(field.exampleValue)}</code></td>
              <td data-label="Description">{field.description}</td>
              <td data-label="Mock rule">{field.mockGenerationRule}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
