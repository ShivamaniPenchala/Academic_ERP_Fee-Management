import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { createBill, searchStudents } from '../../api/erpApi';
import ErrorMessage from '../../components/ErrorMessage';
import PageHeader from '../../components/PageHeader';
import { getErrorInfo } from '../../utils/errors';
import { formatDate, todayIso } from '../../utils/format';

/**
 * Form to create a bill for a student.
 * Only "required field" checks are done here; amount and date rules are checked by
 * the backend (so the backend validation can be demonstrated in the viva).
 */
function CreateBill() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const [students, setStudents] = useState([]);
  const [form, setForm] = useState({
    studentId: searchParams.get('studentId') || '',
    description: '',
    amount: '',
    billDate: todayIso(),
    dueDate: '',
  });
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  // Load students for the drop-down
  useEffect(() => {
    async function loadStudents() {
      try {
        const response = await searchStudents('');
        setStudents(response.data);
      } catch (err) {
        setError(getErrorInfo(err));
      }
    }
    loadStudents();
  }, []);

  function handleChange(event) {
    setForm({ ...form, [event.target.name]: event.target.value });
  }

  // Simple checks before sending
  function validate() {
    const errors = {};
    if (!form.studentId) errors.studentId = 'Please select a student';
    if (!form.description.trim()) errors.description = 'Description is required';
    if (form.amount === '') errors.amount = 'Amount is required';
    if (!form.billDate) errors.billDate = 'Bill date is required';
    if (!form.dueDate) errors.dueDate = 'Due date is required';
    return errors;
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError(null);
    const errors = validate();
    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) {
      return;
    }

    setSaving(true);
    try {
      const response = await createBill({
        studentId: Number(form.studentId),
        description: form.description,
        amount: Number(form.amount),
        billDate: form.billDate,
        dueDate: form.dueDate,
      });
      const bill = response.data;
      navigate(`/admin/students/${bill.studentId}`, {
        state: { message: `Bill #${bill.billId} created successfully.` },
      });
    } catch (err) {
      const info = getErrorInfo(err);
      setError(info);
      setFieldErrors(info.fieldErrors);
    } finally {
      setSaving(false);
    }
  }

  return (
    <div>
      <Link className="back-link" to="/admin/students">← Back to students</Link>
      <PageHeader title="Create Bill" subtitle="Raise a new fee bill for a student." />

      <ErrorMessage error={error} />

      <form className="card form" onSubmit={handleSubmit} noValidate>
        <label className="form-field">
          <span>Student *</span>
          <select className="input" name="studentId" value={form.studentId} onChange={handleChange}>
            <option value="">-- Select student --</option>
            {students.map((student) => (
              <option key={student.studentId} value={student.studentId}>
                {student.rollNumber} - {student.fullName}
              </option>
            ))}
          </select>
          {fieldErrors.studentId && <small className="field-error">{fieldErrors.studentId}</small>}
        </label>

        <label className="form-field">
          <span>Description *</span>
          <input className="input" name="description" value={form.description} onChange={handleChange}
            placeholder="e.g. Semester 4 Tuition Fee (Jan-May 2027)" maxLength={250} />
          {fieldErrors.description && <small className="field-error">{fieldErrors.description}</small>}
        </label>

        <label className="form-field">
          <span>Bill Amount (₹) *</span>
          <input className="input" name="amount" type="number" step="0.01" value={form.amount} onChange={handleChange}
            placeholder="50000" />
          {fieldErrors.amount && <small className="field-error">{fieldErrors.amount}</small>}
        </label>

        <div className="form-row">
          <label className="form-field">
            <span>Bill Date *</span>
            <input className="input" name="billDate" type="date" value={form.billDate} onChange={handleChange} />
            {form.billDate && <small className="muted">Selected: {formatDate(form.billDate)}</small>}
            {fieldErrors.billDate && <small className="field-error">{fieldErrors.billDate}</small>}
          </label>
          <label className="form-field">
            <span>Due Date *</span>
            <input className="input" name="dueDate" type="date" value={form.dueDate} onChange={handleChange} />
            {form.dueDate && <small className="muted">Selected: {formatDate(form.dueDate)}</small>}
            {fieldErrors.dueDate && <small className="field-error">{fieldErrors.dueDate}</small>}
          </label>
        </div>

        <div className="form-actions">
          <button className="btn btn-primary" type="submit" disabled={saving}>
            {saving ? 'Saving...' : 'Create Bill'}
          </button>
          <button className="btn btn-light" type="button" onClick={() => navigate(-1)}>Cancel</button>
        </div>
      </form>
    </div>
  );
}

export default CreateBill;
