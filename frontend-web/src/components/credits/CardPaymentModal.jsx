// Bright Ideas — Composant React (CardPaymentModal) du domaine credits.
import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { formatDinars } from '../../config/gifts';
import { cardBrand, digitsOnly, formatCardNumber, formatExpiry, validateCard } from '../../utils/card';
import { formatNumber } from '../../utils/format';
import Field from '../common/Field';
import Modal from '../common/Modal';

/** A pretend payment form. The card is only checked on this page: nothing is sent or stored. */
export default function CardPaymentModal({ pack, isPaying, onPay, onClose }) {
  const { t } = useTranslation();
  const [number, setNumber] = useState('');
  const [expiry, setExpiry] = useState('');
  const [cvv, setCvv] = useState('');
  const [name, setName] = useState('');
  const [errors, setErrors] = useState({});
  const brand = cardBrand(number);

  // Gestionnaire submit.
  const submit = (event) => {
    event.preventDefault();
    const found = validateCard({ number, expiry, cvv, name });
    setErrors(found);
    if (Object.keys(found).length === 0) onPay();
  };

  return (
    <Modal title="Pay by card" onClose={onClose}>
      <form className="form" onSubmit={submit} noValidate>
        <p className="form__note">{formatNumber(pack.sparks)} Sparks · {formatDinars(pack.priceMillimes)}</p>
        <Field label="Card number" value={number} onChange={(value) => setNumber(formatCardNumber(value))} error={errors.number}
          inputMode="numeric" autoComplete="off" placeholder="1234 5678 9012 3456" data-autofocus />
        {brand && <p className="form__note">{brand}</p>}
        <div className="form__row">
          <Field label="Expiry (MM/YY)" value={expiry} onChange={(value) => setExpiry(formatExpiry(value))} error={errors.expiry}
            inputMode="numeric" autoComplete="off" placeholder="MM/YY" />
          <Field label="Security code" value={cvv} onChange={(value) => setCvv(digitsOnly(value).slice(0, 4))} error={errors.cvv}
            inputMode="numeric" autoComplete="off" placeholder="123" />
        </div>
        <Field label="Name on the card" value={name} onChange={setName} error={errors.name} autoComplete="off" />
        <p className="form__note">{t('The card is only checked here. Nothing is sent or stored.')}</p>
        <button type="submit" className="button button--primary" disabled={isPaying}>
          {isPaying ? t('Adding…') : t('Pay')}
        </button>
      </form>
    </Modal>
  );
}
