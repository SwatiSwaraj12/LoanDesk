import { useEffect, useRef, useState } from 'react';
import { applicationId, dateTime, interestRate, money } from '../services/format.js';
import { loans } from '../services/loans.js';
import LoanResult from './LoanResult.jsx';

export default function LoanDetails({ id, onClose }) {
  const dialog = useRef(null);
  const [loan, setLoan] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    const element = dialog.current;
    element.showModal();
    return () => element.close();
  }, []);

  useEffect(() => {
    const controller = new AbortController();
    loans.get(id, controller.signal).then(setLoan).catch((failure) => {
      if (!controller.signal.aborted) setError(failure.message);
    });
    return () => controller.abort();
  }, [id]);

  return (
    <dialog ref={dialog} aria-labelledby="detail-heading" onCancel={onClose}>
      <div className="dialog-content">
        <div className="result-heading">
          <h2 id="detail-heading">Application {applicationId(id)}</h2>
          <button className="button secondary compact" onClick={onClose} autoFocus>Close</button>
        </div>
        {error && <p className="error-banner" role="alert">{error}</p>}
        {!error && !loan && <p role="status">Loading application…</p>}
        {loan && <>
          <dl className="detail-grid">
            <div><dt>Applicant</dt><dd>{loan.applicantName}</dd></div>
            <div><dt>Email</dt><dd>{loan.email}</dd></div>
            <div><dt>Loan amount</dt><dd>{money(loan.loanAmount)}</dd></div>
            <div><dt>Monthly income</dt><dd>{money(loan.monthlyIncome)}</dd></div>
            <div><dt>Tenure</dt><dd>{loan.tenureMonths} months</dd></div>
            <div><dt>Annual interest</dt><dd>{interestRate(loan.annualInterestRate)}</dd></div>
            <div><dt>Submitted</dt><dd>{dateTime(loan.submittedAt)}</dd></div>
          </dl>
          <LoanResult loan={loan} isDetail />
        </>}
      </div>
    </dialog>
  );
}
