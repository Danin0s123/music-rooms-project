export function ErrorMessage({ text }) {
  if (!text) return null
  return <div className="alert alert-error" role="alert">{text}</div>
}

export function SuccessMessage({ text }) {
  if (!text) return null
  return <div className="alert alert-success" role="status">{text}</div>
}

export function Loading({ text = 'טוען...' }) {
  return <div className="loading">{text}</div>
}
