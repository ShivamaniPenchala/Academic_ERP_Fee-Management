import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getPaidBills } from '../../api/erpApi';
import ErrorMessage from '../../components/ErrorMessage';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import StatusBadge from '../../components/StatusBadge';
import { getErrorInfo } from '../../utils/errors';
import { formatCurrency, formatDate } from '../../utils/format';

function PaidBills() {
  const [bills, setBills] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function loadBills() {
      try {
        const response = await getPaidBills();
        setBills(response.data);
      } catch (err) {
        setError(getErrorInfo(err));
      } finally {
        setLoading(false);
      }
    }
    loadBills();
  }, []);

  if (loading) return <Loading text="Loading paid bills..." />;
  if (error) return <ErrorMessage error={error} />;

  return (
    <div>
      <PageHeader title="Paid Bills" subtitle="Bills you have paid in full. Open a bill to see every instalment and download receipts." />

      {bills.length === 0 ? (
        <div className="card empty-state">You have no fully paid bills yet.</div>
      ) : (
        <div className="card table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Bill ID</th>
                <th>Description</th>
                <th className="num">Bill Amount</th>
                <th className="num">Total Paid</th>
                <th>Payment Date</th>
                <th>Instalments</th>
                <th>Status</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {bills.map((bill) => (
                <tr key={bill.billId}>
                  <td>{bill.billId}</td>
                  <td>{bill.description}</td>
                  <td className="num">{formatCurrency(bill.amount)}</td>
                  <td className="num">{formatCurrency(bill.totalPaid)}</td>
                  <td>{formatDate(bill.lastPaymentDate)}</td>
                  <td>{bill.instalmentCount}</td>
                  <td>
                    <StatusBadge status={bill.status} />
                  </td>
                  <td>
                    <Link className="btn btn-small btn-primary" to={`/student/bills/${bill.billId}`}>
                      Details &amp; Receipts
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

export default PaidBills;
