import { AlertCircle, X } from 'lucide-react'

interface ErrorAlertProps {
  message: string
  onClose: () => void
}

export function ErrorAlert({ message, onClose }: ErrorAlertProps) {
  return (
    <div className="error-alert" role="alert">
      <AlertCircle size={19} aria-hidden="true" />
      <div>
        <strong>Не вдалося виконати дію</strong>
        <p>{message}</p>
      </div>
      <button type="button" aria-label="Закрити повідомлення" onClick={onClose}>
        <X size={18} aria-hidden="true" />
      </button>
    </div>
  )
}
