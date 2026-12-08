import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { downloadStudentReceipt, getBillDetails } from '../../api/erpApi';
import ErrorMessage from '../../components/ErrorMessage';
import InstalmentTable from '../../components/InstalmentTable';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import StatCard from '../../components/StatCard';
import StatusBadge from '../../components/StatusBadge';
import { downloadPdf } from '../../utils/download';
import { getErrorInfo } from '../../utils/errors';
import { formatCurrency, formatDate } from '../../utils/format';

/**
 * One bill with all its instalments.
 * The bill id comes from the URL (/student/bills/1001). If it belongs to another
 * student, the backend answers 404 and we show the error message.
 */
function BillDetails() {
  const { billId } = useParams();
  const navigate = useNavigate();
  const [bill, setBill] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [downloadError, setDownloadError] = useState(null);
  const [downloadingId, setDownloadingId] = useState(null);

  useEffect(() => {
    async function loadBill() {
      setLoading(true);
      setError(null);
      try {
        const response = await getBillDetails(billId);
        setBill(response.data);
      } catch (err) {
        setError(getErrorInfo(err));
      } finally {
        setLoading(false);
      }
    }
    loadBill();
  }, [billId]);

  async function handleDownload(paymentId) {
    setDownloadError(null);
    setDownloadingId(paymentId);
    try {
      await downloadPdf(() => downloadStudentReceipt(paymentId), `Fee_Receipt_${paymentId}.pdf`);
    } catch (err) {
      setDownloadError(getErrorInfo(err));
    } finally {
      setDownloadingId(null);
    }
  }

  if (loading) return <Loading text="Loading bill..." />;
  if (error) {
    return (
      <div>
        <ErrorMessage error={error} />
        <button className="btn btn-outline" onClick={() => navigate(-1)}>
          ← Go back
        </button>
      </div>
    );
  }

  return (
    <div>
      <Link className="back-link" to={bill.status === 'PAID' ? '/student/bills/paid' : '/student/bills/due'}>
        ← Back to {bill.status === 'PAID' ? 'Paid' : 'Due'} Bills
      </Link>

      <PageHeader title={`Bill #${bill.billId}`} subtitle={bill.description}>
        <StatusBadge status={bill.status} />
        {bill.status !== 'PAID' && (
          <Link className="btn btn-primary" to={`/student/bills/${bill.billId}/pay`}>
            Pay Now
          </Link>
        )}
      </PageHeader>

      <div className="card-grid">
        <StatCard title="Bill Amount" value={formatCurrency(bill.amount)} color="blue" />
        <StatCard title="Total Amount Paid" value={formatCurrency(bill.totalPaid)} color="green" />
        <StatCard title="Remaining Balance" value={formatCurrency(bill.balance)} color={bill.balance > 0 ? 'orange' : 'green'} />
        <StatCard title="Instalments" value={bill.instalmentCount} />
      </div>

      <div className="card">
        <dl className="details-grid">
          <dt>Bill Date</dt>
          <dd>{formatDate(bill.billDate)}</dd>
          <dt>Due Date</dt>
          <dd>{formatDate(bill.dueDate)}</dd>
          <dt>Student</dt>
          <dd>
            {bill.studentName} ({bill.rollNumber})
          </dd>
        </dl>
      </div>

      <h3 className="section-title">Payment History (Instalments)</h3>
      <ErrorMessage error={downloadError} />
      <div className="card">
        <InstalmentTable bill={bill} onDownload={handleDownload} downloadingId={downloadingId} />
      </div>
    </div>
  );
}

export default BillDetails;
