import { useRef, useState } from 'react';
import LoanResult from '../components/LoanResult.jsx';
import { loans } from '../services/loans.js';

const fields = [
  { name: 'applicantName', label: 'Applicant name', type: 'text', autoComplete: 'name', maxLength: 120 },
  { name: 'email', label: 'Email address', type: 'email', autoComplete: 'email', maxLength: 254 },
  { name: 'loanAmount', label: 'Loan amount (₹)', type: 'number', min: '0.01', max: '999999999999.99', step: '0.01', inputMode: 'decimal' },
  { name: 'monthlyIncome', label: 'Monthly income (₹)', type: 'number', min: '0.01', max: '999999999999.99', step: '0.01', inputMode: 'decimal' },
  { name: 'tenureMonths', label: 'Tenure (months)', type: 'number', min: '1', max: '600', step: '1', inputMode: 'numeric' },
  { name: 'annualInterestRate', label: 'Annual interest rate (%)', type: 'number', min: '0', max: '9999.9999', step: '0.0001', inputMode: 'decimal' },
];

function validate(application, emailInput) {
  const errors = {};
  if (!application.applicantName) errors.applicantName = 'Enter the applicant’s name.';
  if (!application.email || emailInput.validity.typeMismatch) errors.email = 'Enter a valid email address.';
  for (const key of ['loanAmount', 'monthlyIncome']) {
    if (!/^\d{1,12}(?:\.\d{1,2})?$/.test(application[key]) || Number(application[key]) <= 0) {
      errors[key] = 'Enter a positive amount with up to 12 digits and 2 decimal places.';
    }
  }
  if (!/^\d+$/.test(application.tenureMonths) || Number(application.tenureMonths) < 1 || Number(application.tenureMonths) > 600) {
    errors.tenureMonths = 'Enter a whole number from 1 to 600.';
  }
  if (!/^\d{1,4}(?:\.\d{1,4})?$/.test(application.annualInterestRate)) {
    errors.annualInterestRate = 'Enter a non-negative rate with up to 4 decimal places.';
  }
  return errors;
}

export default function Apply({ onSubmitted }) {
  const form = useRef(null);
  const resultNotice = useRef(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState('');
  const [result, setResult] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  async function submit(event) {
    event.preventDefault();
    if (submitting) return;
    const values = Object.fromEntries(new FormData(form.current));
    const application = Object.fromEntries(Object.entries(values).map(([key, value]) => [key, value.trim()]));
    const errors = validate(application, form.current.elements.email);
    setFieldErrors(errors);
    setError('');
    setResult(null);
    if (Object.keys(errors).length) {
      form.current.elements.namedItem(Object.keys(errors)[0]).focus();
      return;
    }

    for (const { name, type } of fields) {
      if (type === 'number') application[name] = Number(application[name]);
    }

    setSubmitting(true);
    try {
      setResult(await loans.submit(application));
      onSubmitted();
      requestAnimationFrame(() => resultNotice.current?.focus());
    } catch (failure) {
      setFieldErrors(failure.fieldErrors || {});
      setError(failure.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <>
      <header className="page-heading">
        <p className="eyebrow">New application</p>
        <h1>Apply for a loan</h1>
        <p>Enter the details below to calculate repayments and get an instant eligibility decision.</p>
      </header>
      <div className="apply-layout">
        <form ref={form} className="panel form-panel" onSubmit={submit} noValidate>
          <h2>Applicant and loan details</h2>
          {error && <p className="error-banner" role="alert">{error}</p>}
          <fieldset disabled={submitting}>
            <div className="form-grid">
              {fields.map(({ name, label, ...input }) => (
                <div className="field" key={name}>
                  <label htmlFor={name}>{label}</label>
                  <input {...input} name={name} id={name} required
                    aria-invalid={fieldErrors[name] ? 'true' : undefined}
                    aria-describedby={fieldErrors[name] ? name + '-error' : undefined} />
                  {fieldErrors[name] && <span id={name + '-error'} className="field-error">{fieldErrors[name]}</span>}
                </div>
              ))}
            </div>
            <button className="button primary" type="submit">
              {submitting && <span className="spinner" aria-hidden="true" />}
              {submitting ? 'Evaluating application…' : 'Submit application'}
            </button>
          </fieldset>
        </form>
        <aside className="panel model-note">
          <h2>How eligibility works</h2>
          <p>We compare the estimated monthly installment with monthly income.</p>
          <p>The model assumes the applicant has no other monthly debt obligations.</p>
        </aside>
        {result && <div className="application-result">
          <p className="success-banner" role="status" tabIndex={-1} ref={resultNotice}>Application submitted successfully.</p>
          <LoanResult loan={result} />
        </div>}
      </div>
    </>
  );
}
