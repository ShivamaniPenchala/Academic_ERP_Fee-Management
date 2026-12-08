import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { searchStudents } from '../../api/erpApi';
import ErrorMessage from '../../components/ErrorMessage';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import { getErrorInfo } from '../../utils/errors';
import { formatCurrency } from '../../utils/format';

function StudentList() {
  const [students, setStudents] = useState([]);
  const [searchText, setSearchText] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  async function loadStudents(text) {
    setLoading(true);
    setError(null);
    try {
      const response = await searchStudents(text);
      setStudents(response.data);
    } catch (err) {
      setError(getErrorInfo(err));
    } finally {
      setLoading(false);
    }
  }

  // Load all students when the page opens
  useEffect(() => {
    loadStudents('');
  }, []);

  function handleSearch(event) {
    event.preventDefault();
    loadStudents(searchText);
  }

  function handleClear() {
    setSearchText('');
    loadStudents('');
  }

  return (
    <div>
      <PageHeader title="Students" subtitle="Search by roll number or name, then open a student to manage bills." />

      <form className="search-bar" onSubmit={handleSearch}>
        <input
          className="input"
          type="text"
          placeholder="Roll number or name, e.g. MT2025 or Priya"
          value={searchText}
          onChange={(e) => setSearchText(e.target.value)}
        />
        <button className="btn btn-primary" type="submit">Search</button>
        <button className="btn btn-light" type="button" onClick={handleClear}>Clear</button>
      </form>

      <ErrorMessage error={error} />

      {loading ? (
        <Loading text="Loading students..." />
      ) : students.length === 0 ? (
        <div className="card empty-state">No students match "{searchText}".</div>
      ) : (
        <div className="card table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Roll Number</th>
                <th>Name</th>
                <th>Email</th>
                <th>Domain</th>
                <th>Bills</th>
                <th className="num">Total Fees</th>
                <th className="num">Paid</th>
                <th className="num">Outstanding</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {students.map((student) => (
                <tr key={student.studentId}>
                  <td className="strong">{student.rollNumber}</td>
                  <td>{student.fullName}</td>
                  <td className="muted">{student.email}</td>
                  <td>{student.domainName}</td>
                  <td>{student.billCount}</td>
                  <td className="num">{formatCurrency(student.totalFees)}</td>
                  <td className="num">{formatCurrency(student.totalPaid)}</td>
                  <td className="num strong">{formatCurrency(student.outstandingAmount)}</td>
                  <td className="actions">
                    <Link className="btn btn-small btn-primary" to={`/admin/students/${student.studentId}`}>
                      View Bills
                    </Link>
                    <Link className="btn btn-small btn-outline" to={`/admin/bills/new?studentId=${student.studentId}`}>
                      + Bill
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

export default StudentList;
