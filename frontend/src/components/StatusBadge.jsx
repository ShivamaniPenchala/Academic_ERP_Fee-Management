import { formatStatus } from '../utils/format';

// Coloured badge for PENDING / PARTIALLY_PAID / PAID / OVERDUE
function StatusBadge({ status }) {
  const cssClass = 'badge badge-' + (status || 'unknown').toLowerCase();
  return <span className={cssClass}>{formatStatus(status)}</span>;
}

export default StatusBadge;
