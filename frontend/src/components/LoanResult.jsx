import { applicationId, dti, money } from '../services/format.js';
import StatusBadge from './StatusBadge.jsx';

export default function LoanResult({ loan, isDetail = false }) {
  const metrics = [
    ['Monthly EMI', money(loan.monthlyEmi)],
    ['DTI percentage', dti(loan.dtiPercentage)],
    ['Total payable', money(loan.totalPayable)],
    ['Total interest', money(loan.totalInterest)],
  ];

  return (
    <section className={isDetail ? 'result result-inline' : 'panel result'} aria-label="Eligibility result" aria-live={isDetail ? undefined : 'polite'}>
      <div className="result-heading">
        <div>
          <p className="eyebrow">Eligibility result</p>
          <h2>{isDetail ? 'Repayment and decision' : 'Application ' + applicationId(loan.id)}</h2>
        </div>
        <StatusBadge status={loan.status} />
      </div>
      <dl className="metrics">
        {metrics.map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}
      </dl>
      <p className="decision"><strong>Decision reason</strong>{loan.reason}</p>
      {!isDetail && <a className="button secondary" href="#dashboard">Open dashboard</a>}
    </section>
  );
}
