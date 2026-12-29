// Bright Ideas — Composant React (Field) du domaine common.
import { useId, useState } from 'react';
import { useTranslation } from 'react-i18next';

/** Label, input (or textarea / select) and its error message. */
export default function Field({ label, error, as: Control = 'input', type = 'text', onChange, children, ...props }) {
  const { t } = useTranslation();
  const id = useId();
  const [visible, setVisible] = useState(false);
  const isPassword = type === 'password';

  return (
    <div className="field">
      <label htmlFor={id}>{t(label)}</label>
      <div className="field__control">
        <Control
          id={id}
          type={Control === 'input' ? (isPassword && visible ? 'text' : type) : undefined}
          aria-invalid={Boolean(error)}
          aria-describedby={error ? `${id}-error` : undefined}
          onChange={(event) => onChange(event.target.value)}
          {...props}
          {...(props.placeholder && { placeholder: t(props.placeholder) })}
        >
          {children}
        </Control>
        {isPassword && (
          <button
            type="button"
            className="field__toggle"
            aria-label={visible ? t('Hide password') : t('Show password')}
            onClick={() => setVisible(!visible)}
          >
            {visible ? t('Hide') : t('Show')}
          </button>
        )}
      </div>
      {error && <p className="field__error" id={`${id}-error`}>{t(error)}</p>}
    </div>
  );
}
