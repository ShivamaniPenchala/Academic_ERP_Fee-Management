import { formatCurrency, formatDate } from '../utils/format';

/**
 * Table of all instalments of one bill, with a total row and the remaining balance.
 * Used by the student Bill Details page and the admin Student Bills page.
 * onDownload(paymentId) is called when "Download Receipt" is clicked.
 */
function InstalmentTable({ bill, onDownload, downloadingId }) {
  if (!bill.payments || bill.payments.length === 0) {
    return <div className="empty-state">No payments have been recorded for this bill yet.</div>;
  }

  return (
    <div className="table-wrapper">
      <table className="data-table">
        <thead>
          <tr>
            <th>Instalment</th>
            <th>Payment ID</th>
            <th>Date</th>
            <th>Mode</th>
            <th>Transaction Ref.</th>
            <th className="num">Amount</th>
            <th className="num">Paid So Far</th>
            <th className="num">Balance After</th>
            <th>Receipt</th>
          </tr>
        </thead>
        <tbody>
          {bill.payments.map((payment) => (
            <tr key={payment.paymentId}>
              <td>#{payment.instalmentNo}</td>
              <td>{payment.paymentId}</td>
              <td>{formatDate(payment.paymentDate)}</td>
              <td>{payment.paymentMode.replace('_', ' ')}</td>
              <td className="mono">{payment.transactionReference}</td>
              <td className="num">{formatCurrency(payment.amount)}</td>
              <td className="num">{formatCurrency(payment.totalPaidAfter)}</td>
              <td className="num">{formatCurrency(payment.balanceAfter)}</td>
              <td>
                <button
                  className="btn btn-small btn-outline"
                  onClick={() => onDownload(payment.paymentId)}
                  disabled={downloadingId === payment.paymentId}
                >
                  {downloadingId === payment.paymentId ? 'Preparing...' : '⬇ Receipt'}
                </button>
              </td>
            </tr>
          ))}
        </tbody>
        <tfoot>
          <tr>
            <td colSpan="5">Total Amount Paid</td>
            <td className="num">{formatCurrency(bill.totalPaid)}</td>
            <td colSpan="3"></td>
          </tr>
          <tr>
            <td colSpan="5">Remaining Balance</td>
            <td className="num">{formatCurrency(bill.balance)}</td>
            <td colSpan="3"></td>
          </tr>
        </tfoot>
      </table>
    </div>
  );
}

export default InstalmentTable;
