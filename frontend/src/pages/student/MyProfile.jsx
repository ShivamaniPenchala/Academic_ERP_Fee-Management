import { useEffect, useState } from 'react';
import { getStudentProfile } from '../../api/erpApi';
import ErrorMessage from '../../components/ErrorMessage';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import { getErrorInfo } from '../../utils/errors';

function MyProfile() {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function loadProfile() {
      try {
        const response = await getStudentProfile();
        setProfile(response.data);
      } catch (err) {
        setError(getErrorInfo(err));
      } finally {
        setLoading(false);
      }
    }
    loadProfile();
  }, []);

  if (loading) return <Loading text="Loading profile..." />;
  if (error) return <ErrorMessage error={error} />;

  return (
    <div>
      <PageHeader title="My Profile" subtitle="Your details as registered with the institute." />
      <div className="card">
        <div className="profile-header">
          <div className="avatar">{profile.fullName.charAt(0)}</div>
          <div>
            <h2>{profile.fullName}</h2>
            <div className="muted">{profile.rollNumber}</div>
          </div>
        </div>
        <dl className="details-grid">
          <dt>Roll Number</dt>
          <dd>{profile.rollNumber}</dd>
          <dt>Email</dt>
          <dd>{profile.email}</dd>
          <dt>Course / Domain</dt>
          <dd>
            {profile.domainName} ({profile.domainCode})
          </dd>
          <dt>Admission Year</dt>
          <dd>{profile.admissionYear}</dd>
        </dl>
      </div>
    </div>
  );
}

export default MyProfile;
