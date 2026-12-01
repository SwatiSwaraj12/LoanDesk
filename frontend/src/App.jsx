import { useEffect, useState } from 'react';
import Apply from './pages/Apply.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Home from './pages/Home.jsx';

const pages = {
  home: { label: 'Home', Component: Home },
  apply: { label: 'Apply for Loan', Component: Apply },
  dashboard: { label: 'Applications Dashboard', Component: Dashboard },
};

function currentPage() {
  const page = window.location.hash.slice(1);
  return Object.hasOwn(pages, page) ? page : 'home';
}

export default function App() {
  const [page, setPage] = useState(currentPage);
  const [submissionVersion, setSubmissionVersion] = useState(0);

  useEffect(() => {
    const navigate = () => {
      setPage(currentPage());
      window.scrollTo(0, 0);
    };
    window.addEventListener('hashchange', navigate);
    return () => window.removeEventListener('hashchange', navigate);
  }, []);

  useEffect(() => {
    document.title = 'LoanDesk | ' + pages[page].label;
  }, [page]);

  const { Component } = pages[page];
  return (
    <>
      <header className="site-header">
        <div className="header-inner">
          <a className="brand" href="#home" aria-label="LoanDesk home">
            <span className="brand-mark" aria-hidden="true">₹</span><span>LoanDesk</span>
          </a>
          <nav aria-label="Main navigation">
            {Object.entries(pages).map(([key, { label }]) => (
              <a href={'#' + key} aria-current={page === key ? 'page' : undefined} key={key}>{label}</a>
            ))}
          </nav>
        </div>
      </header>
      <main className="main-content">
        <Component submissionVersion={submissionVersion} onSubmitted={() => setSubmissionVersion((version) => version + 1)} />
      </main>
      <footer className="site-footer"><div><strong>LoanDesk</strong><span>Educational loan affordability prototype</span></div></footer>
    </>
  );
}
