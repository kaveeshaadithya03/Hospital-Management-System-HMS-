import React, { useEffect, useState, useContext } from 'react';
import { Link } from 'react-router-dom';
import API from '../services/api';
import { AuthContext } from '../context/AuthContext';

export default function DashboardPage() {
  const { user } = useContext(AuthContext);
  const role = user?.role?.toUpperCase() || 'ADMIN';

  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchDashboardData();
  }, [role, user]);

  const fetchDashboardData = async () => {
    setLoading(true);
    setError('');
    try {
      if (role === 'ADMIN') {
        const res = await API.get('/dashboard/admin');
        setData(res.data);
      } else if (role === 'DOCTOR') {
        const identifier = user?.email || user?.username || '';
        const res = await API.get(`/dashboard/doctor?identifier=${encodeURIComponent(identifier)}`);
        setData(res.data);
      } else if (role === 'RECEPTIONIST') {
        const res = await API.get('/dashboard/receptionist');
        setData(res.data);
      } else {
        const res = await API.get('/dashboard/stats');
        setData(res.data);
      }
    } catch (err) {
      setError('Failed to load dashboard metrics.');
    } finally {
      setLoading(false);
    }
  };

  const handleApproveDoctor = async (id) => {
    try {
      await API.patch(`/doctors/${id}/approve`);
      fetchDashboardData();
    } catch (e) {
      alert('Failed to approve doctor.');
    }
  };

  const handleRejectDoctor = async (id) => {
    if (!window.confirm('Are you sure you want to reject this doctor request?')) return;
    try {
      await API.patch(`/doctors/${id}/reject`);
      fetchDashboardData();
    } catch (e) {
      alert('Failed to reject doctor.');
    }
  };

  if (loading) return <div className="page-container">Loading hospital overview dashboard...</div>;
  if (error) return <div className="page-container alert-error">{error}</div>;

  // ----------------------------------------------------
  // 1. ADMIN DASHBOARD VIEW
  // ----------------------------------------------------
  if (role === 'ADMIN') {
    return (
      <div className="page-container">
        <div className="page-header">
          <div>
            <h1 className="page-title">Admin Hospital Overview</h1>
            <p style={{ color: '#64748b', fontSize: '0.9rem', marginTop: '4px' }}>Welcome back, {user?.fullName || 'Administrator'}</p>
          </div>
          <div style={{ display: 'flex', gap: '8px' }}>
            <Link to="/doctors" className="btn btn-secondary btn-sm">Manage Doctors</Link>
            <Link to="/patients" className="btn btn-secondary btn-sm">Manage Patients</Link>
            <Link to="/departments" className="btn btn-secondary btn-sm">Departments</Link>
          </div>
        </div>

        {/* Section A: Hospital Statistics */}
        <div className="stats-grid">
          <div className="stat-card">
            <div className="stat-card-title">TOTAL REGISTERED PATIENTS</div>
            <div className="stat-card-value">{data?.totalRegisteredPatients || 0}</div>
          </div>
          <div className="stat-card">
            <div className="stat-card-title">APPROVED DOCTORS</div>
            <div className="stat-card-value">{data?.totalApprovedDoctors || 0}</div>
          </div>
          <div className="stat-card">
            <div className="stat-card-title">TOTAL STAFF</div>
            <div className="stat-card-value">{data?.totalRegisteredStaff || 0}</div>
          </div>
          <div className="stat-card">
            <div className="stat-card-title">TOTAL REVENUE</div>
            <div className="stat-card-value" style={{ color: '#16a34a' }}>
              LKR {data?.totalRevenue ? data.totalRevenue.toLocaleString() : '0.00'}
            </div>
          </div>
        </div>

        <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))' }}>
          <div className="stat-card" style={{ borderLeft: '4px solid #2563eb' }}>
            <div className="stat-card-title">TODAY'S APPOINTMENTS</div>
            <div className="stat-card-value">{data?.todayAppointments || 0}</div>
          </div>
          <div className="stat-card" style={{ borderLeft: '4px solid #d97706' }}>
            <div className="stat-card-title">PENDING DOCTOR APPROVALS</div>
            <div className="stat-card-value" style={{ color: '#d97706' }}>{data?.pendingDoctorApprovals || 0}</div>
          </div>
          <div className="stat-card" style={{ borderLeft: '4px solid #dc2626' }}>
            <div className="stat-card-title">LOW STOCK ALERTS</div>
            <div className="stat-card-value" style={{ color: '#dc2626' }}>{data?.lowStockAlerts || 0}</div>
          </div>
          <div className="stat-card" style={{ borderLeft: '4px solid #16a34a' }}>
            <div className="stat-card-title">PENDING PAYMENTS</div>
            <div className="stat-card-value">LKR {data?.pendingPayments ? data.pendingPayments.toLocaleString() : '0.00'}</div>
          </div>
        </div>

        {/* Section D: Pending Doctor Registration Approvals */}
        {data?.pendingDoctorApprovalsList && data.pendingDoctorApprovalsList.length > 0 && (
          <div className="card" style={{ marginBottom: '24px', borderLeft: '4px solid #d97706' }}>
            <div style={{ padding: '16px 20px', borderBottom: '1px solid #e2e8f0', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h2 style={{ fontSize: '1.05rem', fontWeight: 700, color: '#92400e' }}>
                ⚠️ Pending Doctor Registration Requests ({data.pendingDoctorApprovalsList.length})
              </h2>
              <Link to="/doctors" style={{ fontSize: '0.85rem', color: '#2563eb', textDecoration: 'none', fontWeight: 600 }}>
                View All in Doctor Management →
              </Link>
            </div>
            <div className="table-container">
              <table className="table">
                <thead>
                  <tr>
                    <th>Doctor Name</th>
                    <th>Email</th>
                    <th>Specialization</th>
                    <th>Department</th>
                    <th>Registration Date</th>
                    <th style={{ textAlign: 'right' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {data.pendingDoctorApprovalsList.map((doc) => (
                    <tr key={doc.id}>
                      <td style={{ fontWeight: 600 }}>{doc.fullName}</td>
                      <td>{doc.email}</td>
                      <td>{doc.specialization}</td>
                      <td><span className="user-badge">{doc.departmentName || 'General'}</span></td>
                      <td>{doc.registrationDate || 'Today'}</td>
                      <td style={{ textAlign: 'right' }}>
                        <button
                          className="btn btn-secondary btn-sm"
                          onClick={() => handleApproveDoctor(doc.id)}
                          style={{ marginRight: '6px', backgroundColor: '#dcfce7', color: '#166534' }}
                        >
                          Approve ✓
                        </button>
                        <button
                          className="btn btn-danger btn-sm"
                          onClick={() => handleRejectDoctor(doc.id)}
                        >
                          Reject ✕
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* Section B & E: Recent Hospital Appointments */}
        <div className="card">
          <div style={{ padding: '20px 24px', borderBottom: '1px solid #e2e8f0' }}>
            <h2 style={{ fontSize: '1.1rem', fontWeight: 700 }}>Recent Hospital Appointments</h2>
          </div>
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Patient</th>
                  <th>Doctor</th>
                  <th>Date</th>
                  <th>Time</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {data?.recentAppointments && data.recentAppointments.length > 0 ? (
                  data.recentAppointments.map((app) => (
                    <tr key={app.id}>
                      <td>#{app.id}</td>
                      <td>{app.patientName}</td>
                      <td>{app.doctorName}</td>
                      <td>{app.appointmentDate}</td>
                      <td>{app.appointmentTime}</td>
                      <td>
                        <span className={`badge badge-${app.status?.toLowerCase()}`}>
                          {app.status}
                        </span>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="6" style={{ textAlign: 'center', color: '#64748b' }}>
                      No recent appointments recorded.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    );
  }

  // ----------------------------------------------------
  // 2. DOCTOR DASHBOARD VIEW
  // ----------------------------------------------------
  if (role === 'DOCTOR') {
    return (
      <div className="page-container">
        <div className="page-header">
          <div>
            <h1 className="page-title">Doctor Portal Dashboard</h1>
            <p style={{ color: '#64748b', fontSize: '0.9rem', marginTop: '4px' }}>Welcome, Dr. {user?.fullName || user?.username}</p>
          </div>
          <div style={{ display: 'flex', gap: '8px' }}>
            <Link to="/appointments" className="btn btn-primary btn-sm">My Appointments</Link>
            <Link to="/medical-records" className="btn btn-secondary btn-sm">Medical Records</Link>
            <Link to="/laboratory" className="btn btn-secondary btn-sm">Lab Results</Link>
          </div>
        </div>

        <div className="stats-grid">
          <div className="stat-card" style={{ borderLeft: '4px solid #2563eb' }}>
            <div className="stat-card-title">TODAY'S APPOINTMENTS</div>
            <div className="stat-card-value">{data?.todayAppointments || 0}</div>
          </div>
          <div className="stat-card" style={{ borderLeft: '4px solid #d97706' }}>
            <div className="stat-card-title">UPCOMING APPOINTMENTS</div>
            <div className="stat-card-value">{data?.upcomingAppointments || 0}</div>
          </div>
          <div className="stat-card" style={{ borderLeft: '4px solid #16a34a' }}>
            <div className="stat-card-title">COMPLETED CONSULTATIONS</div>
            <div className="stat-card-value">{data?.completedAppointments || 0}</div>
          </div>
          <div className="stat-card" style={{ borderLeft: '4px solid #8b5cf6' }}>
            <div className="stat-card-title">MY PATIENTS</div>
            <div className="stat-card-value">{data?.totalAssignedPatients || 0}</div>
          </div>
        </div>

        {/* Section A: Today's Appointments */}
        <div className="card" style={{ marginBottom: '24px' }}>
          <div style={{ padding: '18px 24px', borderBottom: '1px solid #e2e8f0', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <h2 style={{ fontSize: '1.05rem', fontWeight: 700 }}>Today's Scheduled Consultations</h2>
            <Link to="/appointments" style={{ fontSize: '0.85rem', color: '#2563eb', textDecoration: 'none' }}>View All →</Link>
          </div>
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Patient</th>
                  <th>Time</th>
                  <th>Reason / Visit Type</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {data?.todayAppointmentsList && data.todayAppointmentsList.length > 0 ? (
                  data.todayAppointmentsList.map((app) => (
                    <tr key={app.id}>
                      <td style={{ fontWeight: 600 }}>{app.patientName}</td>
                      <td>{app.appointmentTime}</td>
                      <td>{app.reason || 'General Consultation'}</td>
                      <td>
                        <span className={`badge badge-${app.status?.toLowerCase()}`}>
                          {app.status}
                        </span>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="4" style={{ textAlign: 'center', color: '#64748b' }}>
                      No appointments scheduled for today.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Section C: My Patients */}
        <div className="card">
          <div style={{ padding: '18px 24px', borderBottom: '1px solid #e2e8f0' }}>
            <h2 style={{ fontSize: '1.05rem', fontWeight: 700 }}>My Patients</h2>
          </div>
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Patient ID</th>
                  <th>Full Name</th>
                  <th>NIC</th>
                  <th>Phone</th>
                  <th>Blood Group</th>
                </tr>
              </thead>
              <tbody>
                {data?.myPatientsList && data.myPatientsList.length > 0 ? (
                  data.myPatientsList.map((p) => (
                    <tr key={p.id}>
                      <td>#{p.id}</td>
                      <td style={{ fontWeight: 600 }}>{p.fullName}</td>
                      <td>{p.nic}</td>
                      <td>{p.phone}</td>
                      <td><span className="user-badge" style={{ backgroundColor: '#fee2e2', color: '#991b1b' }}>{p.bloodGroup || 'N/A'}</span></td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="5" style={{ textAlign: 'center', color: '#64748b' }}>
                      No patients assigned yet.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    );
  }

  // ----------------------------------------------------
  // 3. RECEPTIONIST DASHBOARD VIEW
  // ----------------------------------------------------
  return (
    <div className="page-container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Receptionist Front-Desk Portal</h1>
          <p style={{ color: '#64748b', fontSize: '0.9rem', marginTop: '4px' }}>Welcome, {user?.fullName || 'Front Desk Receptionist'}</p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <Link to="/patients" className="btn btn-primary btn-sm">+ Register Patient</Link>
          <Link to="/appointments" className="btn btn-secondary btn-sm">Book Appointment</Link>
        </div>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-card-title">TOTAL PATIENTS</div>
          <div className="stat-card-value">{data?.totalRegisteredPatients || 0}</div>
        </div>
        <div className="stat-card" style={{ borderLeft: '4px solid #2563eb' }}>
          <div className="stat-card-title">TODAY'S APPOINTMENTS</div>
          <div className="stat-card-value">{data?.todayAppointments || 0}</div>
        </div>
        <div className="stat-card" style={{ borderLeft: '4px solid #d97706' }}>
          <div className="stat-card-title">WAITING PATIENTS</div>
          <div className="stat-card-value" style={{ color: '#d97706' }}>{data?.waitingPatients || 0}</div>
        </div>
        <div className="stat-card" style={{ borderLeft: '4px solid #16a34a' }}>
          <div className="stat-card-title">UPCOMING APPOINTMENTS</div>
          <div className="stat-card-value">{data?.upcomingAppointments || 0}</div>
        </div>
      </div>

      {/* Section A: Today's Appointment Schedule */}
      <div className="card" style={{ marginBottom: '24px' }}>
        <div style={{ padding: '18px 24px', borderBottom: '1px solid #e2e8f0', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h2 style={{ fontSize: '1.05rem', fontWeight: 700 }}>Today's Front-Desk Appointment Schedule</h2>
          <Link to="/appointments" style={{ fontSize: '0.85rem', color: '#2563eb', textDecoration: 'none' }}>Manage Schedule →</Link>
        </div>
        <div className="table-container">
          <table className="table">
            <thead>
              <tr>
                <th>Appt ID</th>
                <th>Patient Name</th>
                <th>Assigned Doctor</th>
                <th>Time</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {data?.todayScheduleList && data.todayScheduleList.length > 0 ? (
                data.todayScheduleList.map((app) => (
                  <tr key={app.id}>
                    <td>#{app.id}</td>
                    <td style={{ fontWeight: 600 }}>{app.patientName}</td>
                    <td>{app.doctorName}</td>
                    <td>{app.appointmentTime}</td>
                    <td>
                      <span className={`badge badge-${app.status?.toLowerCase()}`}>
                        {app.status}
                      </span>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="5" style={{ textAlign: 'center', color: '#64748b' }}>
                    No appointments scheduled for today.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Section B: Recent Patient Registrations */}
      <div className="card">
        <div style={{ padding: '18px 24px', borderBottom: '1px solid #e2e8f0' }}>
          <h2 style={{ fontSize: '1.05rem', fontWeight: 700 }}>Recent Patient Registrations</h2>
        </div>
        <div className="table-container">
          <table className="table">
            <thead>
              <tr>
                <th>Patient ID</th>
                <th>Full Name</th>
                <th>NIC</th>
                <th>Phone</th>
                <th>Gender</th>
              </tr>
            </thead>
            <tbody>
              {data?.recentRegistrationsList && data.recentRegistrationsList.length > 0 ? (
                data.recentRegistrationsList.map((p) => (
                  <tr key={p.id}>
                    <td>#{p.id}</td>
                    <td style={{ fontWeight: 600 }}>{p.fullName}</td>
                    <td>{p.nic}</td>
                    <td>{p.phone}</td>
                    <td>{p.gender}</td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="5" style={{ textAlign: 'center', color: '#64748b' }}>
                    No recent patient registrations.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
