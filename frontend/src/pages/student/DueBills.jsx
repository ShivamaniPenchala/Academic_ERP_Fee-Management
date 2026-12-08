import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getDueBills } from '../../api/erpApi';
import ErrorMessage from '../../components/ErrorMessage';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import StatusBadge from '../../components/StatusBadge';
import { getErrorInfo } from '../../utils/errors';
import { formatCurrency, formatDate } from '../../utils/format';

function DueBills() {
  const [bills, setBills] = useState([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function loadBills() {
      try {
        const response = await getDueBills();
        setBills(response.data);
      } catch (err) {
        setError(getErrorInfo(err));
      } finally {
        setLoading(false);
      }
    }
    loadBills();
  }, []);

  if (loading) return <Loading text="Loading due bills..." />;
  if (error) return <ErrorMessage error={error} />;

  // Apply the status filter chosen in the drop-down
  const visibleBills = [];
  for (const bill of bills) {
    if (statusFilter === 'ALL' || bill.status === statusFilter) {
      visibleBills.push(bill);
    }
  }

  return (
    <div>
      <PageHeader title="Due Bills" subtitle="Bills that still have an outstanding balance.">
        <select className="input" value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
          <option value="ALL">All statuses</option>
          <option value="PENDING">Pending</option>
          <option value="PARTIALLY_PAID">Partially paid</option>
          <option value="OVERDUE">Overdue</option>
        </select>
      </PageHeader>

      {visibleBills.length === 0 ? (
        <div className="card empty-state">🎉 No due bills to show. You are all caught up!</div>
      ) : (
        <div className="card table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Bill ID</th>
                <th>Description</th>
                <th>Bill Date</th>
                <th>Due Date</th>
                <th className="num">Total Amount</th>
                <th className="num">Amount Paid</th>
                <th className="num">Remaining</th>
                <th>Status</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {visibleBills.map((bill) => (
                <tr key={bill.billId}>
                  <td>{bill.billId}</td>
                  <td>{bill.description}</td>
                  <td>{formatDate(bill.billDate)}</td>
                  <td>{formatDate(bill.dueDate)}</td>
                  <td className="num">{formatCurrency(bill.amount)}</td>
                  <td className="num">{formatCurrency(bill.totalPaid)}</td>
                  <td className="num strong">{formatCurrency(bill.balance)}</td>
                  <td>
                    <StatusBadge status={bill.status} />
                  </td>
                  <td className="actions">
                    <Link className="btn btn-small btn-outline" to={`/student/bills/${bill.billId}`}>
                      View
                    </Link>
                    <Link className="btn btn-small btn-primary" to={`/student/bills/${bill.billId}/pay`}>
                      Pay
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default DueBills;
