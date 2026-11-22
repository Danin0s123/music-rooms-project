// תרגום ערכים קבועים מהשרת לתצוגה בעברית
export const ROLE_LABELS = { STUDENT: 'סטודנט', TEACHER: 'מורה', ADMIN: 'מנהל מערכת' }
export const CONDITION_LABELS = { WORKING: 'תקין', MISSING: 'חסר', IN_REPAIR: 'בתיקון' }
export const STATUS_LABELS = { ACTIVE: 'פעילה', CANCELLED: 'בוטלה' }

export const MAX_HOURS = 3

export function formatDateTime(value) {
  if (!value) return ''
  const d = new Date(value)
  return d.toLocaleString('he-IL', { dateStyle: 'short', timeStyle: 'short' })
}

// "2026-11-22" + "14:00" -> "2026-11-22T14:00:00"
export function toIso(date, time) {
  return `${date}T${time}:00`
}
