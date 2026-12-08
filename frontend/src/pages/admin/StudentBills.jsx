import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { downloadAdminReceipt, getAdminStudent, getAdminStudentBills } from '../../api/erpApi';
import ErrorMessage from '../../components/ErrorMessage';
import InstalmentTable from '../../components/InstalmentTable';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import StatusBadge from '../../components/StatusBadge';
import SuccessMessage from '../../components/SuccessMessage';
import { downloadPdf } from '../../utils/download';
import { getErrorInfo } from '../../utils/errors';
import { formatCurrency, formatDate } from '../../utils/format';

/**
 * Admin view of one student: every bill, expandable to show its instalments and receipts.
 * Read-only for payments: only the student can pay (Admin cannot add payments).
 */
function StudentBills() {
  const { studentId } = useParams();
  const location = useLocation();
  const successMessage = location.state ? location.state.message : null;

  const [student, setStudent] = useState(null);
  const [bills, setBills] = useState([]);
  const [openBillId, setOpenBillId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [downloadError, setDownloadError] = useState(null);
  const [downloadingId, setDownloadingId] = useState(null);

  useEffect(() => {
    async function loadData() {
      try {
        const studentResponse = await getAdminStudent(studentId);
        const billsResponse = await getAdminStudentBills(studentId);
        setStudent(studentResponse.data);
        setBills(billsResponse.data);
      } catch (err) {
        setError(getErrorInfo(err));
      } finally {
        setLoading(false);
      }
    }
    loadData();
  }, [studentId, location.state]);

  function toggleBill(billId) {
    if (openBillId === billId) {
      setOpenBillId(null);
    } else {
      setOpenBillId(billId);
    }
  }

  async function handleDownload(paymentId) {
    setDownloadError(null);
    setDownloadingId(paymentId);
    try {
      await downloadPdf(() => downloadAdminReceipt(paymentId), `Fee_Receipt_${paymentId}.pdf`);
    } catch (err) {
      setDownloadError(getErrorInfo(err));
    } finally {
      setDownloadingId(null);
    }
  }

  if (loading) return <Loading text="Loading student bills..." />;
  if (error) {
    return (
      <div>
        <ErrorMessage error={error} />
        <Link className="btn btn-outline" to="/admin/students">← Back to students</Link>
      </div>
    );
  }

  return (
    <div>
      <Link className="back-link" to="/admin/students">← Back to students</Link>
      <PageHeader title={student.fullName} subtitle={`${student.rollNumber} · ${student.domainName} · ${student.email}`}>
        <Link className="btn btn-primary" to={`/admin/bills/new?studentId=${student.studentId}`}>+ Create Bill</Link>
      </PageHeader>

      <SuccessMessage message={successMessage} />
      <ErrorMessage error={downloadError} />

      {bills.length === 0 ? (
        <div className="card empty-state">This student has no bills yet.</div>
      ) : (
        bills.map((bill) => (
          <div className="card bill-card" key={bill.billId}>
            <div className="bill-card-header">
              <div>
                <div className="bill-title">
                  #{bill.billId} &middot; {bill.description}
                </div>
                <div className="muted small">
                  Billed {formatDate(bill.billDate)} &middot; Due {formatDate(bill.dueDate)} &middot; {bill.instalmentCount} instalment(s)
                </div>
              </div>
              <StatusBadge status={bill.status} />
            </div>

            <div className="bill-amounts">
              <div><span className="muted">Amount</span><strong>{formatCurrency(bill.amount)}</strong></div>
              <div><span className="muted">Paid</span><strong>{formatCurrency(bill.totalPaid)}</strong></div>
              <div><span className="muted">Balance</span><strong>{formatCurrency(bill.balance)}</strong></div>
              <div className="bill-buttons">
                <button className="btn btn-small btn-outline" onClick={() => toggleBill(bill.billId)}>
                  {openBillId === bill.billId ? 'Hide instalments' : 'Show instalments'}
                </button>
              </div>
            </div>

            {openBillId === bill.billId && (
              <InstalmentTable bill={bill} onDownload={handleDownload} downloadingId={downloadingId} />
            )}
          </div>
        ))
      )}
    </div>
  );
}

export default StudentBills;
