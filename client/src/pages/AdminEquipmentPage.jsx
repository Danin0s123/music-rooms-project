import { useEffect, useState } from 'react'
import * as api from '../api/api.js'
import { ErrorMessage, Loading, SuccessMessage } from '../components/Message.jsx'

export default function AdminEquipmentPage() {
  const [items, setItems] = useState(null)
  const [form, setForm] = useState({ equipmentName: '', quantity: '' })
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  async function load() {
    try {
      setItems(await api.getEquipment())
    } catch (err) {
      setError(api.errorMessage(err))
    }
  }

  useEffect(() => { load() }, [])

  function validate(name, quantity) {
    if (!name.trim()) return 'יש למלא שם ציוד'
    const q = Number(quantity)
    if (!Number.isInteger(q) || q < 0) return 'כמות חייבת להיות מספר שלם, 0 או יותר'
    return ''
  }

  async function run(action, message) {
    setError('')
    setSuccess('')
    try {
      await action()
      setSuccess(message)
      load()
    } catch (err) {
      setError(api.errorMessage(err))
    }
  }

  function create(e) {
    e.preventDefault()
    const problem = validate(form.equipmentName, form.quantity)
    if (problem) return setError(problem)
    run(async () => {
      await api.createEquipment({ equipmentName: form.equipmentName.trim(), quantity: Number(form.quantity) })
      setForm({ equipmentName: '', quantity: '' })
    }, 'הציוד נוסף')
  }

  function changeQuantity(item) {
    const value = window.prompt(`כמות חדשה עבור ${item.equipmentName}`, item.quantity)
    if (value === null) return
    const problem = validate(item.equipmentName, value)
    if (problem) return setError(problem)
    run(() => api.updateEquipment(item.id, { equipmentName: item.equipmentName, quantity: Number(value) }),
      'הכמות עודכנה')
  }

  function remove(item) {
    if (!window.confirm(`למחוק את ${item.equipmentName}?`)) return
    run(() => api.deleteEquipment(item.id), 'הציוד נמחק')
  }

  return (
    <div>
      <h1>ניהול ציוד</h1>
      <form className="form inline-form" onSubmit={create} noValidate>
        <label>שם הציוד<input value={form.equipmentName}
                              onChange={(e) => setForm({ ...form, equipmentName: e.target.value })} /></label>
        <label>כמות במלאי<input type="number" min="0" value={form.quantity}
                                onChange={(e) => setForm({ ...form, quantity: e.target.value })} /></label>
        <button type="submit">הוספה</button>
      </form>
      <ErrorMessage text={error} />
      <SuccessMessage text={success} />
      {items === null && !error && <Loading />}
      {items && (
        <table>
          <thead><tr><th>ציוד</th><th>כמות במלאי</th><th></th></tr></thead>
          <tbody>
            {items.map((item) => (
              <tr key={item.id}>
                <td>{item.equipmentName}</td>
                <td>{item.quantity}</td>
                <td className="actions">
                  <button onClick={() => changeQuantity(item)}>עדכון כמות</button>
                  <button className="danger" onClick={() => remove(item)}>מחיקה</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}
