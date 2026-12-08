import axiosClient from './axiosClient';

// ------------------------------------------------------------
// Every backend call used by the React app, in one place.
// To add a new API call: add a function here, then use it in a page.
// ------------------------------------------------------------

// ---------- Auth ----------
export const getCurrentUser = () => axiosClient.get('/auth/me');
export const logoutRequest = () => axiosClient.post('/auth/logout');

// ---------- Student ----------
export const getStudentProfile = () => axiosClient.get('/students/profile');
export const getStudentDashboard = () => axiosClient.get('/students/dashboard');
export const getDueBills = () => axiosClient.get('/bills/due');
export const getPaidBills = () => axiosClient.get('/bills/paid');
export const getBillDetails = (billId) => axiosClient.get(`/bills/${billId}`);
export const payBill = (billId, payment) => axiosClient.post(`/bills/${billId}/payments`, payment);
export const downloadStudentReceipt = (paymentId) =>
  axiosClient.get(`/receipts/${paymentId}/download`, { responseType: 'blob' });

// ---------- Admin ----------
export const getAdminDashboard = () => axiosClient.get('/admin/dashboard');
export const searchStudents = (search) =>
  axiosClient.get('/admin/students', { params: { search: search || undefined } });
export const getAdminStudent = (studentId) => axiosClient.get(`/admin/students/${studentId}`);
export const getAdminStudentBills = (studentId) => axiosClient.get(`/admin/students/${studentId}/bills`);
export const createBill = (bill) => axiosClient.post('/admin/bills', bill);
export const getAllPayments = () => axiosClient.get('/admin/payments');
export const downloadAdminReceipt = (paymentId) =>
  axiosClient.get(`/admin/payments/${paymentId}/receipt`, { responseType: 'blob' });
