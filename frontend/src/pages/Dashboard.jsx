import { useEffect, useState } from 'react';
import LoanDetails from '../components/LoanDetails.jsx';
import StatusBadge from '../components/StatusBadge.jsx';
import { applicationId, dateTime, dti, money, statuses } from '../services/format.js';
import { loans } from '../services/loans.js';

const summaryCards = [
  ['total', 'Total applications', ''],
  ['approved', 'Approved', 'approved'],
  ['manualReview', 'Manual review', 'review'],
  ['rejected', 'Rejected', 'rejected'],
];

export default function Dashboard({ submissionVersion }) {
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [selected, setSelected] = useState(null);
  const [retry, setRetry] = useState(0);
  const [data, setData] = useState(null);
  const [failure, setFailure] = useState(null);

  useEffect(() => {
    const controller = new AbortController();
    Promise.all([loans.list(status, controller.signal), loans.stats(controller.signal)])
      .then(([rows, stats]) => setData({ rows, stats, status, retry, submissionVersion }))
      .catch((error) => {
        if (!controller.signal.aborted) setFailure({ message: error.message, status, retry, submissionVersion });
      });
    return () => controller.abort();
  }, [status, retry, submissionVersion]);

  const activeData = data?.status === status && data.retry === retry && data.submissionVersion === submissionVersion ? data : null;
  const error = failure?.status === status && failure.retry === retry && failure.submissionVersion === submissionVersion ? failure.message : '';
  const loading = !activeData && !error;
  const query = search.trim().toLowerCase();
  const filtered = activeData?.rows.filter((loan) =>
    loan.applicantName.toLowerCase().includes(query) || applicationId(loan.id).includes(query)
  ) || [];

  return (
    <>
      <header className="page-heading dashboard-heading">
        <div>
          <p className="eyebrow">Loan portfolio</p>
          <h1>Applications dashboard</h1>
          <p>Review submitted applications and their eligibility decisions.</p>
        </div>
        <a className="button primary" href="#apply">New application</a>
      </header>
      <section className="stats-grid" aria-label="Application statistics">
        {summaryCards.map(([key, label, tone]) => (
          <div className={'panel stat-card ' + tone} key={key}>
            <h2>{label}</h2>
            <p>{data?.stats[key]?.toLocaleString('en-IN') ?? '—'}</p>
          </div>
        ))}
      </section>
      <section className="panel portfolio" aria-labelledby="application-list-heading">
        <div className="portfolio-heading">
          <h2 id="application-list-heading">Applications</h2>
          <div className="filters">
            <div className="field">
              <label htmlFor="search">Search applications</label>
              <input id="search" type="search" placeholder="Applicant name or ID" value={search} onChange={(event) => setSearch(event.target.value)} />
            </div>
            <div className="field">
              <label htmlFor="status">Filter by status</label>
              <select id="status" value={status} onChange={(event) => { setStatus(event.target.value); setRetry((value) => value + 1); }}>
                <option value="">All statuses</option>
                {Object.entries(statuses).map(([value, { label }]) => <option key={value} value={value}>{label}</option>)}
              </select>
            </div>
          </div>
        </div>
        {loading && <p className="empty" role="status">Loading applications…</p>}
        {error && <div className="empty"><p className="error-banner" role="alert">{error}</p>
          <button className="button secondary" onClick={() => setRetry((value) => value + 1)}>Try again</button></div>}
        {activeData && !filtered.length && <div className="empty" role="status">
          <p>{query || status ? 'No applications match your search or filter.' : 'No applications have been submitted yet.'}</p>
          {!query && !status && <a className="button secondary" href="#apply">Start an application</a>}
        </div>}
        {activeData && filtered.length > 0 && (
          <div className="table-scroll" tabIndex={0} role="region" aria-label="Scrollable applications table">
            <table>
              <thead><tr>
                {['Applicant', 'Loan amount', 'Monthly EMI', 'DTI', 'Status', 'Submitted', 'Details'].map(
                  (heading) => <th key={heading} scope="col">{heading}</th>)}
              </tr></thead>
              <tbody>{filtered.map((loan) => (
                <tr key={loan.id}>
                  <th scope="row"><strong>{loan.applicantName}</strong><span>{applicationId(loan.id)} · {loan.email}</span></th>
                  <td>{money(loan.loanAmount)}</td>
                  <td>{money(loan.monthlyEmi)}</td>
                  <td>{dti(loan.dtiPercentage)}</td>
                  <td><StatusBadge status={loan.status} /></td>
                  <td>{dateTime(loan.submittedAt)}</td>
                  <td><button className="button secondary compact" onClick={() => setSelected(loan.id)}
                    aria-label={'View application ' + applicationId(loan.id)}>View</button></td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        )}
      </section>
      {selected !== null && <LoanDetails key={selected} id={selected} onClose={() => setSelected(null)} />}
    </>
  );
}
