import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getAdminDashboard } from '../../api/erpApi';
import ErrorMessage from '../../components/ErrorMessage';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import StatCard from '../../components/StatCard';
import { getErrorInfo } from '../../utils/errors';
import { formatCurrency } from '../../utils/format';

function AdminDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function loadDashboard() {
      try {
        const response = await getAdminDashboard();
        setData(response.data);
      } catch (err) {
        setError(getErrorInfo(err));
      } finally {
        setLoading(false);
      }
    }
    loadDashboard();
  }, []);

  if (loading) return <Loading text="Loading dashboard..." />;
  if (error) return <ErrorMessage error={error} />;

  return (
    <div>
      <PageHeader title="Admin Dashboard" subtitle="Overview of all student bills and collections.">
        <Link className="btn btn-primary" to="/admin/bills/new">+ Create Bill</Link>
      </PageHeader>

      <h3 className="section-title">Collections</h3>
      <div className="card-grid">
        <StatCard title="Registered Students" value={data.totalStudents} color="blue" />
        <StatCard title="Total Billed" value={formatCurrency(data.totalBilled)} note={`${data.totalBills} bills`} color="blue" />
        <StatCard title="Total Collected" value={formatCurrency(data.totalCollected)} color="green" />
        <StatCard title="Total Outstanding" value={formatCurrency(data.totalOutstanding)} color="orange" />
      </div>

      <h3 className="section-title">Bills by Status</h3>
      <div className="card-grid">
        <StatCard title="Paid" value={data.paidBills} color="green" />
        <StatCard title="Partially Paid" value={data.partiallyPaidBills} color="blue" />
        <StatCard title="Pending" value={data.pendingBills} color="orange" />
        <StatCard title="Overdue" value={data.overdueBills} color="red" />
      </div>

      <div className="quick-links">
        <Link className="btn btn-outline" to="/admin/students">Manage Students</Link>
        <Link className="btn btn-outline" to="/admin/payments">Complete Payment History</Link>
      </div>
    </div>
  );
}

export default AdminDashboard;
