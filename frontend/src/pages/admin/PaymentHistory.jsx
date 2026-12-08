import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { downloadAdminReceipt, getAllPayments } from '../../api/erpApi';
import ErrorMessage from '../../components/ErrorMessage';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import { downloadPdf } from '../../utils/download';
import { getErrorInfo } from '../../utils/errors';
import { formatCurrency, formatDate } from '../../utils/format';

/** Admin: every payment recorded in the system, newest first, with a quick filter. */
function PaymentHistory() {
  const [payments, setPayments] = useState([]);
  const [filterText, setFilterText] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [downloadingId, setDownloadingId] = useState(null);

  useEffect(() => {
    async function loadPayments() {
      try {
        const response = await getAllPayments();
        setPayments(response.data);
      } catch (err) {
        setError(getErrorInfo(err));
      } finally {
        setLoading(false);
      }
    }
    loadPayments();
  }, []);

  async function handleDownload(paymentId) {
    setError(null);
    setDownloadingId(paymentId);
    try {
      await downloadPdf(() => downloadAdminReceipt(paymentId), `Fee_Receipt_${paymentId}.pdf`);
    } catch (err) {
      setError(getErrorInfo(err));
    } finally {
      setDownloadingId(null);
    }
  }

  if (loading) return <Loading text="Loading payments..." />;

  // Keep rows whose student name, roll number or bill id contains the filter text
  const text = filterText.trim().toLowerCase();
  const visiblePayments = [];
  let visibleTotal = 0;
  for (const payment of payments) {
    const searchable = `${payment.studentName} ${payment.rollNumber} ${payment.billId}`.toLowerCase();
    if (text === '' || searchable.includes(text)) {
      visiblePayments.push(payment);
      visibleTotal += Number(payment.amount);
    }
  }

  return (
    <div>
      <PageHeader title="Payment History" subtitle="Every instalment recorded in the system, newest first." />

      <div className="search-bar">
        <input className="input" placeholder="Filter by student name, roll number or bill ID"
          value={filterText} onChange={(e) => setFilterText(e.target.value)} />
      </div>

      <ErrorMessage error={error} />

      <div className="card table-wrapper">
        <table className="data-table">
          <thead>
            <tr>
              <th>Payment ID</th>
              <th>Date</th>
              <th>Student</th>
              <th>Bill</th>
              <th>Instalment</th>
              <th>Mode</th>
              <th>Transaction Ref.</th>
              <th className="num">Amount</th>
              <th>Receipt</th>
            </tr>
          </thead>
          <tbody>
            {visiblePayments.map((payment) => (
              <tr key={payment.paymentId}>
                <td>{payment.paymentId}</td>
                <td>{formatDate(payment.paymentDate)}</td>
                <td>
                  <Link to={`/admin/students/${payment.studentId}`}>{payment.studentName}</Link>
                  <div className="muted small">{payment.rollNumber}</div>
                </td>
                <td>
                  #{payment.billId}
                  <div className="muted small">{payment.billDescription}</div>
                </td>
                <td>#{payment.instalmentNo}</td>
                <td>{payment.paymentMode.replace('_', ' ')}</td>
                <td className="mono">{payment.transactionReference}</td>
                <td className="num">{formatCurrency(payment.amount)}</td>
                <td>
                  <button className="btn btn-small btn-outline" onClick={() => handleDownload(payment.paymentId)}
                    disabled={downloadingId === payment.paymentId}>
                    {downloadingId === payment.paymentId ? '...' : '⬇ PDF'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
          <tfoot>
            <tr>
              <td colSpan="7">Total of {visiblePayments.length} payment(s) shown</td>
              <td className="num">{formatCurrency(visibleTotal)}</td>
              <td></td>
            </tr>
          </tfoot>
        </table>
      </div>
    </div>
  );
}

export default PaymentHistory;
