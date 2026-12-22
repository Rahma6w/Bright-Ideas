import { useState } from 'react'
import form from '../Form.module.css'
import styles from './PasswordInput.module.css'

function PasswordInput({ id, label, value, onChange, error, placeholder, autoComplete }) {
  const [visible, setVisible] = useState(false)

  return (
    <div className={form.field}>
      <label htmlFor={id}>{label}</label>
      <div className={styles.wrapper}>
        <input
          id={id}
          type={visible ? 'text' : 'password'}
          value={value}
          placeholder={placeholder}
          autoComplete={autoComplete}
          onChange={(e) => onChange(e.target.value)}
        />
        <button
          type="button"
          aria-label={visible ? 'Hide password' : 'Show password'}
          onClick={() => setVisible(!visible)}
        >
          {visible ? 'Hide' : 'Show'}
        </button>
      </div>
      {error && <p className={form.fieldError}>{error}</p>}
    </div>
  )
}

export default PasswordInput
