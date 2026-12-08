import { Navigate, Route, Routes } from 'react-router-dom';
import Layout from './components/Layout';
import ProtectedRoute from './components/ProtectedRoute';
import Loading from './components/Loading';
import { dashboardPathFor, useAuth } from './context/AuthContext';

import LoginPage from './pages/LoginPage';
import NotFoundPage from './pages/NotFoundPage';

import StudentDashboard from './pages/student/StudentDashboard';
import MyProfile from './pages/student/MyProfile';
import DueBills from './pages/student/DueBills';
import PaidBills from './pages/student/PaidBills';
import BillDetails from './pages/student/BillDetails';
import PayBill from './pages/student/PayBill';

import AdminDashboard from './pages/admin/AdminDashboard';
import StudentList from './pages/admin/StudentList';
import StudentBills from './pages/admin/StudentBills';
import CreateBill from './pages/admin/CreateBill';
import PaymentHistory from './pages/admin/PaymentHistory';

// "/" sends the user to their own dashboard (or to the login page)
function HomeRedirect() {
  const { user, loading } = useAuth();
  if (loading) {
    return <Loading text="Loading..." />;
  }
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  return <Navigate to={dashboardPathFor(user)} replace />;
}

/**
 * All the pages (routes) of the application.
 * /student/... pages need role STUDENT, /admin/... pages need role ADMIN.
 */
function App() {
  return (
    <Routes>
      <Route path="/" element={<HomeRedirect />} />
      <Route path="/login" element={<LoginPage />} />

      <Route
        path="/student"
        element={
          <ProtectedRoute role="STUDENT">
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route path="dashboard" element={<StudentDashboard />} />
        <Route path="profile" element={<MyProfile />} />
        <Route path="bills/due" element={<DueBills />} />
        <Route path="bills/paid" element={<PaidBills />} />
        <Route path="bills/:billId" element={<BillDetails />} />
        <Route path="bills/:billId/pay" element={<PayBill />} />
      </Route>

      <Route
        path="/admin"
        element={
          <ProtectedRoute role="ADMIN">
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route path="dashboard" element={<AdminDashboard />} />
        <Route path="students" element={<StudentList />} />
        <Route path="students/:studentId" element={<StudentBills />} />
        <Route path="bills/new" element={<CreateBill />} />
        <Route path="payments" element={<PaymentHistory />} />
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}

export default App;
