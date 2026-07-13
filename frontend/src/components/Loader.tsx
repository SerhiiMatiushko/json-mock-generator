export function Loader({ label }: { label: string }) {
  return (
    <span className="loader-label" role="status">
      <span className="spinner" aria-hidden="true" />
      {label}
    </span>
  )
}
