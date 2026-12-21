import { useId, useState } from 'react';

/** Label, input (or textarea / select) and its error message. */
export default function Field({ label, error, as: Control = 'input', type = 'text', onChange, children, ...props }) {
  const id = useId();
  const [visible, setVisible] = useState(false);
  const isPassword = type === 'password';

  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <div className="field__control">
        <Control
          id={id}
          type={Control === 'input' ? (isPassword && visible ? 'text' : type) : undefined}
          aria-invalid={Boolean(error)}
          aria-describedby={error ? `${id}-error` : undefined}
          onChange={(event) => onChange(event.target.value)}
          {...props}
        >
          {children}
        </Control>
        {isPassword && (
          <button
            type="button"
            className="field__toggle"
            aria-label={visible ? 'Hide password' : 'Show password'}
            onClick={() => setVisible(!visible)}
          >
            {visible ? 'Hide' : 'Show'}
          </button>
        )}
      </div>
      {error && <p className="field__error" id={`${id}-error`}>{error}</p>}
    </div>
  );
}
