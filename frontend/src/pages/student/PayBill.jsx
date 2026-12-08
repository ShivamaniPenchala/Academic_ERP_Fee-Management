import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { downloadStudentReceipt, getBillDetails, payBill } from '../../api/erpApi';
import ErrorMessage from '../../components/ErrorMessage';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import StatCard from '../../components/StatCard';
import StatusBadge from '../../components/StatusBadge';
import { downloadPdf } from '../../utils/download';
import { getErrorInfo } from '../../utils/errors';
import { formatCurrency, formatDate } from '../../utils/format';

const ONLINE_MODES = [
  { value: 'UPI', label: 'UPI' },
  { value: 'CARD', label: 'Debit / Credit Card' },
  { value: 'NET_BANKING', label: 'Net Banking' },
];

/**
 * Student pays all or part of their OWN bill online (simulated: no real payment gateway).
 * Steps: enter amount + choose mode -> confirm -> success screen with receipt download.
 * The backend checks every rule again (bill belongs to the student, amount <= balance, ...).
 */
function PayBill() {
  const { billId } = useParams();

  const [bill, setBill] = useState(null);
  const [amount, setAmount] = useState('');
  const [paymentMode, setPaymentMode] = useState('UPI');
  const [confirming, setConfirming] = useState(false);
  const [paying, setPaying] = useState(false);
  const [newPayment, setNewPayment] = useState(null);   // set after a successful payment
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(null);
  const [error, setError] = useState(null);
  const [fieldError, setFieldError] = useState(null);
  const [downloading, setDownloading] = useState(false);

  useEffect(() => {
    async function loadBill() {
      try {
        const response = await getBillDetails(billId);
        setBill(response.data);
      } catch (err) {
        setLoadError(getErrorInfo(err));
      } finally {
        setLoading(false);
      }
    }
    loadBill();
  }, [billId]);

  // Step 1: check the amount was entered, then ask for confirmation
  function handleContinue(event) {
    event.preventDefault();
    setError(null);
    setFieldError(null);
    if (amount === '') {
      setFieldError('Please enter the amount to pay');
      return;
    }
    setConfirming(true);
  }

  // Step 2: send the payment to the backend
  async function handlePay() {
    setPaying(true);
    setError(null);
    try {
      const response = await payBill(billId, { amount: Number(amount), paymentMode: paymentMode });
      const updatedBill = response.data;
      // The new payment is the last instalment in the updated bill
      const payments = updatedBill.payments;
      setNewPayment(payments[payments.length - 1]);
      setBill(updatedBill);
    } catch (err) {
      const info = getErrorInfo(err);
      setError(info);
      if (info.fieldErrors && info.fieldErrors.amount) {
        setFieldError(info.fieldErrors.amount);
      }
      setConfirming(false);
    } finally {
      setPaying(false);
    }
  }

  async function handleDownloadReceipt() {
    setDownloading(true);
    try {
      await downloadPdf(() => downloadStudentReceipt(newPayment.paymentId), `Fee_Receipt_${newPayment.paymentId}.pdf`);
    } catch (err) {
      setError(getErrorInfo(err));
    } finally {
      setDownloading(false);
    }
  }

  if (loading) return <Loading text="Loading bill..." />;
  if (loadError) {
    return (
      <div>
        <ErrorMessage error={loadError} />
        <Link className="btn btn-outline" to="/student/bills/due">← Back to due bills</Link>
      </div>
    );
  }

  // ---------- Success screen ----------
  if (newPayment) {
    return (
      <div className="center-page">
        <div className="card narrow-card pay-success">
          <div className="success-icon">✓</div>
          <h2>Payment Successful</h2>
          <p>
            {formatCurrency(newPayment.amount)} paid towards Bill #{bill.billId}
            <br />
            <span className="muted">{bill.description}</span>
          </p>
          <dl className="details-grid receipt-summary">
            <dt>Payment ID</dt>
            <dd>{newPayment.paymentId}</dd>
            <dt>Transaction Ref.</dt>
            <dd className="mono">{newPayment.transactionReference}</dd>
            <dt>Date</dt>
            <dd>{formatDate(newPayment.paymentDate)}</dd>
            <dt>Mode</dt>
            <dd>{newPayment.paymentMode.replace('_', ' ')}</dd>
            <dt>Instalment</dt>
            <dd>#{newPayment.instalmentNo}</dd>
            <dt>Remaining Balance</dt>
            <dd className="strong">{formatCurrency(bill.balance)}</dd>
          </dl>
          <ErrorMessage error={error} />
          <div className="quick-links center">
            <button className="btn btn-primary" onClick={handleDownloadReceipt} disabled={downloading}>
              {downloading ? 'Preparing...' : '⬇ Download Receipt'}
            </button>
            <Link className="btn btn-outline" to={`/student/bills/${bill.billId}`}>View Bill</Link>
          </div>
        </div>
      </div>
    );
  }

  // ---------- Bill already paid ----------
  if (bill.status === 'PAID') {
    return (
      <div>
        <div className="alert alert-success">Bill #{bill.billId} is already fully paid. Nothing is due.</div>
        <Link className="btn btn-outline" to={`/student/bills/${bill.billId}`}>View bill and receipts</Link>
      </div>
    );
  }

  // ---------- Payment form ----------
  return (
    <div>
      <Link className="back-link" to={`/student/bills/${bill.billId}`}>← Back to bill</Link>
      <PageHeader title={`Pay Bill #${bill.billId}`} subtitle={bill.description}>
        <StatusBadge status={bill.status} />
      </PageHeader>

      <div className="card-grid">
        <StatCard title="Bill Amount" value={formatCurrency(bill.amount)} color="blue" />
        <StatCard title="Already Paid" value={formatCurrency(bill.totalPaid)} note={`${bill.instalmentCount} instalment(s)`} color="green" />
        <StatCard title="Amount Due" value={formatCurrency(bill.balance)} note={`Due ${formatDate(bill.dueDate)}`} color={bill.status === 'OVERDUE' ? 'red' : 'orange'} />
      </div>

      <ErrorMessage error={error} />

      <form className="card form" onSubmit={handleContinue} noValidate>
        <label className="form-field">
          <span>Amount to Pay (₹) *</span>
          <div className="input-with-button">
            <input className="input" type="number" step="0.01" value={amount} disabled={confirming}
              onChange={(e) => setAmount(e.target.value)} placeholder={`Up to ${bill.balance}`} />
            <button className="btn btn-light" type="button" disabled={confirming}
              onClick={() => setAmount(String(bill.balance))}>
              Pay full amount
            </button>
          </div>
          <small className="muted">You can pay in instalments. Each payment gets its own receipt.</small>
          {fieldError && <small className="field-error">{fieldError}</small>}
        </label>

        <fieldset className="form-field mode-options" disabled={confirming}>
          <span>Payment Method *</span>
          {ONLINE_MODES.map((mode) => (
            <label key={mode.value} className="radio-row">
              <input type="radio" name="paymentMode" value={mode.value}
                checked={paymentMode === mode.value} onChange={(e) => setPaymentMode(e.target.value)} />
              {mode.label}
            </label>
          ))}
        </fieldset>

        {!confirming ? (
          <div className="form-actions">
            <button className="btn btn-primary" type="submit">Continue</button>
            <Link className="btn btn-light" to={`/student/bills/${bill.billId}`}>Cancel</Link>
          </div>
        ) : (
          <div className="confirm-box">
            <p>
              Pay <strong>{formatCurrency(amount)}</strong> by <strong>{paymentMode.replace('_', ' ')}</strong> towards
              Bill #{bill.billId}?
            </p>
            <div className="form-actions">
              <button className="btn btn-primary" type="button" onClick={handlePay} disabled={paying}>
                {paying ? 'Processing...' : 'Confirm & Pay'}
              </button>
              <button className="btn btn-light" type="button" onClick={() => setConfirming(false)} disabled={paying}>
                Change
              </button>
            </div>
          </div>
        )}
        <small className="muted">Demo payment: no real money is charged and no payment gateway is used.</small>
      </form>
    </div>
  );
}

export default PayBill;
