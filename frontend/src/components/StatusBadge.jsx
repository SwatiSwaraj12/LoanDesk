import { statuses } from '../services/format.js';

export default function StatusBadge({ status }) {
  const { label, tone } = statuses[status];
  return <span className={'badge ' + tone}>{label}</span>;
}
