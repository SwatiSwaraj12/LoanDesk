import StatusBadge from '../components/StatusBadge.jsx';

export default function Home() {
  return (
    <>
      <section className="hero" aria-labelledby="page-title">
        <div className="hero-copy">
          <p className="eyebrow">Loan origination workspace</p>
          <h1 id="page-title">Instant loan<br className="desktop-break" /> eligibility</h1>
          <p>Estimate monthly repayments, check affordability, and manage every application in one place.</p>
          <div className="hero-actions">
            <a className="button primary" href="#apply">Apply for loan</a>
            <a className="button inverse" href="#dashboard">View applications</a>
          </div>
        </div>
        <div className="hero-rules">
          <h2>Decision thresholds</h2>
          <p>Monthly EMI as a share of monthly income.</p>
          <div><span>Up to 40%</span><StatusBadge status="AUTO_APPROVED" /></div>
          <div><span>Over 40% to 50%</span><StatusBadge status="MANUAL_REVIEW" /></div>
          <div><span>Over 50%</span><StatusBadge status="AUTO_REJECTED" /></div>
        </div>
      </section>

      <section className="home-workspace" aria-labelledby="workspace-heading">
        <h2 id="workspace-heading">Your workspace</h2>
        <div className="workspace-grid">
          <a className="panel workspace-card" href="#apply">
            <span className="workspace-icon" aria-hidden="true">₹</span>
            <h3>New application</h3>
            <p>Enter the applicant and loan details to get an EMI, DTI, and eligibility decision.</p>
            <span className="action-text">Start application</span>
          </a>
          <a className="panel workspace-card" href="#dashboard">
            <span className="workspace-icon grid-icon" aria-hidden="true"><i /><i /><i /><i /></span>
            <h3>Applications dashboard</h3>
            <p>Review saved applications, track their status, and open individual decisions.</p>
            <span className="action-text">Browse applications</span>
          </a>
        </div>
      </section>
    </>
  );
}
