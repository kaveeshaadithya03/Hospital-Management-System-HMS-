import React, { useState, useEffect } from 'react';
import API from '../services/api';

export default function LaboratoryPage() {
  const [activeTab, setActiveTab] = useState('dashboard');

  const [dashboardStats, setDashboardStats] = useState(null);
  const [requests, setRequests] = useState([]);
  const [samples, setSamples] = useState([]);
  const [results, setResults] = useState([]);
  const [reports, setReports] = useState([]);

  const [patients, setPatients] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [catalogs, setCatalogs] = useState([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Modals state
  const [showRequestModal, setShowRequestModal] = useState(false);
  const [showSampleModal, setShowSampleModal] = useState(false);
  const [showResultModal, setShowResultModal] = useState(false);

  // Form states
  const [requestForm, setRequestForm] = useState({
    patientId: '',
    doctorId: '',
    catalogTestId: '',
    priority: 'NORMAL',
    clinicalNotes: ''
  });

  const [selectedRequest, setSelectedRequest] = useState(null);
  const [sampleForm, setSampleForm] = useState({
    testRequestId: '',
    sampleType: 'Blood',
    collectedBy: '',
    notes: ''
  });

  const [resultForm, setResultForm] = useState({
    testRequestId: '',
    sampleId: '',
    technicianName: '',
    notes: '',
    parameters: [
      { parameterName: 'Hemoglobin', resultValue: '14.2', unit: 'g/dL', referenceRange: '13.5 - 17.5', interpretation: 'Normal', abnormalStatus: 'NORMAL' },
      { parameterName: 'WBC Count', resultValue: '6.5', unit: 'x10^3/uL', referenceRange: '4.5 - 11.0', interpretation: 'Normal', abnormalStatus: 'NORMAL' }
    ]
  });

  // Search & Filter
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');

  useEffect(() => {
    fetchAllData();
  }, []);

  const fetchAllData = async () => {
    setLoading(true);
    try {
      const [dashRes, reqRes, sampRes, resRes, repRes, patRes, docRes, catRes] = await Promise.all([
        API.get('/laboratory/dashboard/overview'),
        API.get('/laboratory/requests'),
        API.get('/laboratory/samples'),
        API.get('/laboratory/results'),
        API.get('/laboratory/reports'),
        API.get('/patients'),
        API.get('/doctors'),
        API.get('/laboratory/catalog')
      ]);

      setDashboardStats(dashRes.data);
      setRequests(reqRes.data);
      setSamples(sampRes.data);
      setResults(resRes.data);
      setReports(repRes.data);
      setPatients(patRes.data);
      setDoctors(docRes.data);
      setCatalogs(catRes.data);
    } catch (err) {
      setError('Failed to load laboratory module data.');
    } finally {
      setLoading(false);
    }
  };

  // --- ACTIONS: REQUESTS ---
  const handleOpenRequestModal = () => {
    setError('');
    setSuccess('');
    setRequestForm({
      patientId: patients.length > 0 ? patients[0].id : '',
      doctorId: doctors.length > 0 ? doctors[0].id : '',
      catalogTestId: catalogs.length > 0 ? catalogs[0].id : '',
      priority: 'NORMAL',
      clinicalNotes: ''
    });
    setShowRequestModal(true);
  };

  const handleCreateRequest = async (e) => {
    e.preventDefault();
    try {
      await API.post('/laboratory/requests', requestForm);
      setSuccess('Laboratory test request created successfully!');
      setShowRequestModal(false);
      fetchAllData();
    } catch (err) {
      setError(err.response?.data?.message || 'Error creating test request.');
    }
  };

  const handleAcceptRequest = async (id) => {
    try {
      await API.put(`/laboratory/requests/${id}/accept`);
      setSuccess(`Request #${id} accepted for sample collection.`);
      fetchAllData();
    } catch (err) {
      setError('Failed to accept test request.');
    }
  };

  const handleRejectRequest = async (id) => {
    const reason = prompt('Enter rejection reason:');
    if (reason === null) return;
    try {
      await API.put(`/laboratory/requests/${id}/reject?reason=${encodeURIComponent(reason)}`);
      setSuccess(`Request #${id} rejected.`);
      fetchAllData();
    } catch (err) {
      setError('Failed to reject request.');
    }
  };

  // --- ACTIONS: SAMPLES ---
  const handleOpenSampleModal = (req) => {
    setSelectedRequest(req);
    setSampleForm({
      testRequestId: req.id,
      sampleType: 'Blood',
      collectedBy: 'Lab Tech',
      notes: ''
    });
    setShowSampleModal(true);
  };

  const handleRecordSample = async (e) => {
    e.preventDefault();
    try {
      await API.post('/laboratory/samples', sampleForm);
      setSuccess('Sample collection recorded successfully!');
      setShowSampleModal(false);
      fetchAllData();
    } catch (err) {
      setError(err.response?.data?.message || 'Error recording sample.');
    }
  };

  // --- ACTIONS: RESULTS ---
  const handleOpenResultModal = (req) => {
    setSelectedRequest(req);
    const relatedSample = samples.find(s => s.testRequestId === req.id);

    let defaultParams = [
      { parameterName: 'Parameter 1', resultValue: '', unit: '', referenceRange: '', interpretation: '', abnormalStatus: 'NORMAL' }
    ];

    if (req.testName?.includes('CBC') || req.testCategory === 'Hematology') {
      defaultParams = [
        { parameterName: 'Hemoglobin', resultValue: '14.5', unit: 'g/dL', referenceRange: '13.5 - 17.5', interpretation: 'Normal', abnormalStatus: 'NORMAL' },
        { parameterName: 'WBC Count', resultValue: '7.2', unit: 'x10^3/uL', referenceRange: '4.5 - 11.0', interpretation: 'Normal', abnormalStatus: 'NORMAL' },
        { parameterName: 'RBC Count', resultValue: '4.8', unit: 'x10^6/uL', referenceRange: '4.3 - 5.9', interpretation: 'Normal', abnormalStatus: 'NORMAL' },
        { parameterName: 'Platelets', resultValue: '250', unit: 'x10^3/uL', referenceRange: '150 - 450', interpretation: 'Normal', abnormalStatus: 'NORMAL' }
      ];
    } else if (req.testName?.includes('Glucose') || req.testCategory === 'Biochemistry') {
      defaultParams = [
        { parameterName: 'Fasting Blood Sugar', resultValue: '95', unit: 'mg/dL', referenceRange: '70 - 99', interpretation: 'Normal', abnormalStatus: 'NORMAL' }
      ];
    }

    setResultForm({
      testRequestId: req.id,
      sampleId: relatedSample ? relatedSample.id : null,
      technicianName: 'Senior Lab Tech',
      notes: 'Test completed using standard automated analyzer.',
      parameters: defaultParams
    });
    setShowResultModal(true);
  };

  const handleAddParamRow = () => {
    setResultForm({
      ...resultForm,
      parameters: [
        ...resultForm.parameters,
        { parameterName: '', resultValue: '', unit: '', referenceRange: '', interpretation: '', abnormalStatus: 'NORMAL' }
      ]
    });
  };

  const handleRemoveParamRow = (index) => {
    const updated = [...resultForm.parameters];
    updated.splice(index, 1);
    setResultForm({ ...resultForm, parameters: updated });
  };

  const handleParamChange = (index, field, value) => {
    const updated = [...resultForm.parameters];
    updated[index][field] = value;
    setResultForm({ ...resultForm, parameters: updated });
  };

  const handleSaveResultDraft = async (e) => {
    e.preventDefault();
    try {
      await API.post('/laboratory/results', resultForm);
      setSuccess('Test result saved as DRAFT.');
      setShowResultModal(false);
      fetchAllData();
    } catch (err) {
      setError(err.response?.data?.message || 'Error saving result.');
    }
  };

  const handleFinalizeResult = async (resultId) => {
    const reviewer = prompt('Enter Authorized Reviewer Name:');
    if (!reviewer) return;
    try {
      await API.put(`/laboratory/results/${resultId}/finalize?reviewerName=${encodeURIComponent(reviewer)}`);
      setSuccess(`Result #${resultId} finalized and official report generated!`);
      fetchAllData();
    } catch (err) {
      setError('Failed to finalize result.');
    }
  };

  // --- ACTIONS: REPORTS ---
  const handleDownloadPdf = (reportId) => {
    window.open(`http://localhost:8080/api/laboratory/reports/${reportId}/download`, '_blank');
  };

  // Filtered requests
  const filteredRequests = requests.filter(r => {
    const matchesSearch = r.patientName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
                          r.testName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
                          r.id.toString().includes(searchTerm);
    const matchesStatus = statusFilter === 'ALL' || r.status === statusFilter;
    return matchesSearch && matchesStatus;
  });

  return (
    <div className="page-container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Laboratory Management Module</h1>
          <p style={{ color: '#64748b', fontSize: '0.9rem', marginTop: '4px' }}>
            Complete Workflow: Request ➔ Sample Collection ➔ Result Entry ➔ Report Generation
          </p>
        </div>
        <button className="btn btn-primary" onClick={handleOpenRequestModal}>
          + New Test Request
        </button>
      </div>

      {error && <div className="alert-error">{error}</div>}
      {success && <div style={{ background: '#dcfce7', color: '#166534', padding: '12px', borderRadius: '8px', marginBottom: '16px' }}>{success}</div>}

      {/* Navigation Tabs */}
      <div style={{ display: 'flex', gap: '8px', marginBottom: '24px', borderBottom: '1px solid #e2e8f0', paddingBottom: '12px' }}>
        {[
          { id: 'dashboard', label: '📊 Lab Dashboard' },
          { id: 'requests', label: '📋 Test Requests' },
          { id: 'samples', label: '🩸 Sample Collection' },
          { id: 'results', label: '🧪 Result Entry' },
          { id: 'reports', label: '📄 Laboratory Reports' }
        ].map(tab => (
          <button
            key={tab.id}
            className={`btn ${activeTab === tab.id ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setActiveTab(tab.id)}
            style={{ borderRadius: '20px' }}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {/* --- TAB 1: DASHBOARD --- */}
      {activeTab === 'dashboard' && (
        <div>
          <div className="stats-grid">
            <div className="stat-card" style={{ borderLeft: '4px solid #2563eb' }}>
              <div className="stat-card-title">TOTAL TEST REQUESTS</div>
              <div className="stat-card-value">{dashboardStats?.totalRequests || 0}</div>
            </div>
            <div className="stat-card" style={{ borderLeft: '4px solid #d97706' }}>
              <div className="stat-card-title">PENDING REQUESTS</div>
              <div className="stat-card-value">{dashboardStats?.pendingRequests || 0}</div>
            </div>
            <div className="stat-card" style={{ borderLeft: '4px solid #8b5cf6' }}>
              <div className="stat-card-title">SAMPLES AWAITING</div>
              <div className="stat-card-value">{dashboardStats?.samplesAwaitingCollection || 0}</div>
            </div>
            <div className="stat-card" style={{ borderLeft: '4px solid #06b6d4' }}>
              <div className="stat-card-title">SAMPLES COLLECTED</div>
              <div className="stat-card-value">{dashboardStats?.samplesCollected || 0}</div>
            </div>
          </div>

          <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))' }}>
            <div className="stat-card" style={{ borderLeft: '4px solid #3b82f6' }}>
              <div className="stat-card-title">TESTS IN PROCESSING</div>
              <div className="stat-card-value">{dashboardStats?.testsProcessing || 0}</div>
            </div>
            <div className="stat-card" style={{ borderLeft: '4px solid #16a34a' }}>
              <div className="stat-card-title">COMPLETED TESTS</div>
              <div className="stat-card-value">{dashboardStats?.completedTests || 0}</div>
            </div>
            <div className="stat-card" style={{ borderLeft: '4px solid #f59e0b' }}>
              <div className="stat-card-title">DRAFT RESULTS</div>
              <div className="stat-card-value">{dashboardStats?.pendingResultVerification || 0}</div>
            </div>
            <div className="stat-card" style={{ borderLeft: '4px solid #dc2626' }}>
              <div className="stat-card-title">REJECTED SAMPLES</div>
              <div className="stat-card-value">{dashboardStats?.rejectedSamples || 0}</div>
            </div>
          </div>

          <div className="card" style={{ marginTop: '24px' }}>
            <div style={{ padding: '16px 20px', borderBottom: '1px solid #e2e8f0' }}>
              <h3 style={{ fontSize: '1.1rem', fontWeight: 700 }}>Recent Laboratory Activity</h3>
            </div>
            <div className="table-container">
              <table className="table">
                <thead>
                  <tr>
                    <th>Req ID</th>
                    <th>Patient</th>
                    <th>Ordering Doctor</th>
                    <th>Test Name</th>
                    <th>Priority</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {dashboardStats?.recentRequests?.length > 0 ? (
                    dashboardStats.recentRequests.map(r => (
                      <tr key={r.id}>
                        <td>#{r.id}</td>
                        <td style={{ fontWeight: 600 }}>{r.patientName}</td>
                        <td>{r.doctorName}</td>
                        <td>{r.testName}</td>
                        <td>
                          <span className="badge" style={{ backgroundColor: r.priority === 'URGENT' ? '#fee2e2' : '#f1f5f9', color: r.priority === 'URGENT' ? '#991b1b' : '#334155' }}>
                            {r.priority}
                          </span>
                        </td>
                        <td>
                          <span className="badge badge-scheduled">{r.status}</span>
                        </td>
                      </tr>
                    ))
                  ) : (
                    <tr><td colSpan="6" style={{ textAlign: 'center' }}>No recent lab activity.</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* --- TAB 2: TEST REQUESTS --- */}
      {activeTab === 'requests' && (
        <div className="card">
          <div style={{ padding: '16px 20px', borderBottom: '1px solid #e2e8f0', display: 'flex', gap: '16px', alignItems: 'center' }}>
            <input
              type="text"
              className="input"
              placeholder="Search by Patient name, Test or Request ID..."
              value={searchTerm}
              onChange={e => setSearchTerm(e.target.value)}
              style={{ maxWidth: '360px' }}
            />
            <select
              className="select"
              value={statusFilter}
              onChange={e => setStatusFilter(e.target.value)}
              style={{ maxWidth: '200px' }}
            >
              <option value="ALL">All Statuses</option>
              <option value="PENDING">PENDING</option>
              <option value="ACCEPTED">ACCEPTED</option>
              <option value="REJECTED">REJECTED</option>
              <option value="SAMPLE_COLLECTED">SAMPLE_COLLECTED</option>
              <option value="PROCESSING">PROCESSING</option>
              <option value="COMPLETED">COMPLETED</option>
            </select>
          </div>

          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Req ID</th>
                  <th>Patient</th>
                  <th>Ordering Doctor</th>
                  <th>Test Name</th>
                  <th>Category</th>
                  <th>Priority</th>
                  <th>Date</th>
                  <th>Status</th>
                  <th style={{ textAlign: 'right' }}>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredRequests.length > 0 ? (
                  filteredRequests.map(r => (
                    <tr key={r.id}>
                      <td>#{r.id}</td>
                      <td style={{ fontWeight: 600 }}>{r.patientName}</td>
                      <td>{r.doctorName}</td>
                      <td style={{ fontWeight: 500 }}>{r.testName}</td>
                      <td><span className="user-badge">{r.testCategory}</span></td>
                      <td>
                        <span className="badge" style={{ backgroundColor: r.priority === 'URGENT' ? '#fee2e2' : '#e2e8f0', color: r.priority === 'URGENT' ? '#dc2626' : '#475569' }}>
                          {r.priority}
                        </span>
                      </td>
                      <td>{r.requestDate}</td>
                      <td>
                        <span className={`badge ${r.status === 'COMPLETED' ? 'badge-completed' : r.status === 'REJECTED' ? 'badge-cancelled' : 'badge-scheduled'}`}>
                          {r.status}
                        </span>
                      </td>
                      <td style={{ textAlign: 'right' }}>
                        {r.status === 'PENDING' && (
                          <>
                            <button className="btn btn-primary btn-sm" onClick={() => handleAcceptRequest(r.id)} style={{ marginRight: '6px' }}>
                              Accept ✓
                            </button>
                            <button className="btn btn-danger btn-sm" onClick={() => handleRejectRequest(r.id)}>
                              Reject ✕
                            </button>
                          </>
                        )}
                        {r.status === 'ACCEPTED' && (
                          <button className="btn btn-secondary btn-sm" onClick={() => handleOpenSampleModal(r)}>
                            Collect Sample 🩸
                          </button>
                        )}
                        {(r.status === 'SAMPLE_COLLECTED' || r.status === 'PROCESSING') && (
                          <button className="btn btn-secondary btn-sm" onClick={() => handleOpenResultModal(r)}>
                            Enter Result 🧪
                          </button>
                        )}
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr><td colSpan="9" style={{ textAlign: 'center' }}>No matching test requests found.</td></tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* --- TAB 3: SAMPLE COLLECTION --- */}
      {activeTab === 'samples' && (
        <div className="card">
          <div style={{ padding: '16px 20px', borderBottom: '1px solid #e2e8f0' }}>
            <h3 style={{ fontSize: '1.1rem', fontWeight: 700 }}>Collected Samples Registry</h3>
          </div>
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Sample ID</th>
                  <th>Req ID</th>
                  <th>Patient</th>
                  <th>Test Name</th>
                  <th>Sample Type</th>
                  <th>Collection Time</th>
                  <th>Collected By</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {samples.length > 0 ? (
                  samples.map(s => (
                    <tr key={s.id}>
                      <td>#SMP-{s.id}</td>
                      <td>#{s.testRequestId}</td>
                      <td style={{ fontWeight: 600 }}>{s.patientName}</td>
                      <td>{s.testName}</td>
                      <td><span className="user-badge">{s.sampleType}</span></td>
                      <td>{s.collectionDate} {s.collectionTime}</td>
                      <td>{s.collectedBy}</td>
                      <td>
                        <span className={`badge ${s.status === 'COLLECTED' ? 'badge-completed' : 'badge-scheduled'}`}>
                          {s.status}
                        </span>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr><td colSpan="8" style={{ textAlign: 'center' }}>No sample records found.</td></tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* --- TAB 4: RESULT ENTRY --- */}
      {activeTab === 'results' && (
        <div className="card">
          <div style={{ padding: '16px 20px', borderBottom: '1px solid #e2e8f0' }}>
            <h3 style={{ fontSize: '1.1rem', fontWeight: 700 }}>Laboratory Results Entry & Verification</h3>
          </div>
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Result ID</th>
                  <th>Req ID</th>
                  <th>Patient</th>
                  <th>Test Name</th>
                  <th>Technician</th>
                  <th>Result Date</th>
                  <th>Status</th>
                  <th style={{ textAlign: 'right' }}>Actions</th>
                </tr>
              </thead>
              <tbody>
                {results.length > 0 ? (
                  results.map(res => (
                    <tr key={res.id}>
                      <td>#RES-{res.id}</td>
                      <td>#{res.testRequestId}</td>
                      <td style={{ fontWeight: 600 }}>{res.patientName}</td>
                      <td>{res.testName}</td>
                      <td>{res.technicianName}</td>
                      <td>{res.resultDate}</td>
                      <td>
                        <span className={`badge ${res.status === 'FINALIZED' ? 'badge-completed' : 'badge-scheduled'}`}>
                          {res.status}
                        </span>
                      </td>
                      <td style={{ textAlign: 'right' }}>
                        {res.status === 'DRAFT' && (
                          <button className="btn btn-primary btn-sm" onClick={() => handleFinalizeResult(res.id)}>
                            Finalize Result 🔒
                          </button>
                        )}
                        {res.status === 'FINALIZED' && (
                          <span style={{ fontSize: '0.85rem', color: '#16a34a', fontWeight: 600 }}>Verified ✓</span>
                        )}
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr><td colSpan="8" style={{ textAlign: 'center' }}>No lab results entered yet.</td></tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* --- TAB 5: LABORATORY REPORTS --- */}
      {activeTab === 'reports' && (
        <div className="card">
          <div style={{ padding: '16px 20px', borderBottom: '1px solid #e2e8f0' }}>
            <h3 style={{ fontSize: '1.1rem', fontWeight: 700 }}>Finalized Laboratory Reports</h3>
          </div>
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Report No</th>
                  <th>Patient</th>
                  <th>Test Name</th>
                  <th>Generated Date</th>
                  <th>Generated By</th>
                  <th style={{ textAlign: 'right' }}>PDF Action</th>
                </tr>
              </thead>
              <tbody>
                {reports.length > 0 ? (
                  reports.map(rep => (
                    <tr key={rep.id}>
                      <td style={{ fontWeight: 700 }}>{rep.reportNumber}</td>
                      <td style={{ fontWeight: 600 }}>{rep.labResult?.patientName}</td>
                      <td>{rep.labResult?.testName}</td>
                      <td>{new Date(rep.generatedAt).toLocaleString()}</td>
                      <td>{rep.generatedBy}</td>
                      <td style={{ textAlign: 'right' }}>
                        <button className="btn btn-secondary btn-sm" onClick={() => handleDownloadPdf(rep.id)}>
                          Download PDF 📄
                        </button>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr><td colSpan="6" style={{ textAlign: 'center' }}>No finalized lab reports available.</td></tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* --- MODAL 1: CREATE REQUEST --- */}
      {showRequestModal && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h3>Create Laboratory Test Request</h3>
              <button onClick={() => setShowRequestModal(false)} style={{ background: 'none', border: 'none', fontSize: '1.2rem', cursor: 'pointer' }}>✕</button>
            </div>
            <form onSubmit={handleCreateRequest}>
              <div className="form-group">
                <label className="form-label">Patient *</label>
                <select
                  className="select"
                  value={requestForm.patientId}
                  onChange={e => setRequestForm({ ...requestForm, patientId: e.target.value })}
                  required
                >
                  <option value="">-- Select Patient --</option>
                  {patients.map(p => <option key={p.id} value={p.id}>{p.fullName} (NIC: {p.nic})</option>)}
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Ordering Doctor *</label>
                <select
                  className="select"
                  value={requestForm.doctorId}
                  onChange={e => setRequestForm({ ...requestForm, doctorId: e.target.value })}
                  required
                >
                  <option value="">-- Select Doctor --</option>
                  {doctors.map(d => <option key={d.id} value={d.id}>{d.fullName} ({d.specialization})</option>)}
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Test Item from Catalog *</label>
                <select
                  className="select"
                  value={requestForm.catalogTestId}
                  onChange={e => setRequestForm({ ...requestForm, catalogTestId: e.target.value })}
                  required
                >
                  <option value="">-- Select Lab Test --</option>
                  {catalogs.map(c => <option key={c.id} value={c.id}>{c.testName} [{c.category}] - LKR {c.cost}</option>)}
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Priority</label>
                <select
                  className="select"
                  value={requestForm.priority}
                  onChange={e => setRequestForm({ ...requestForm, priority: e.target.value })}
                >
                  <option value="NORMAL">NORMAL</option>
                  <option value="URGENT">URGENT</option>
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Clinical Notes</label>
                <textarea
                  className="textarea"
                  rows="3"
                  value={requestForm.clinicalNotes}
                  onChange={e => setRequestForm({ ...requestForm, clinicalNotes: e.target.value })}
                  placeholder="E.g., Patient reports severe fatigue, check for anemia."
                />
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '20px' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowRequestModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">Submit Request</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* --- MODAL 2: RECORD SAMPLE --- */}
      {showSampleModal && selectedRequest && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h3>Record Sample Collection (Req #{selectedRequest.id})</h3>
              <button onClick={() => setShowSampleModal(false)} style={{ background: 'none', border: 'none', fontSize: '1.2rem', cursor: 'pointer' }}>✕</button>
            </div>
            <form onSubmit={handleRecordSample}>
              <div className="form-group">
                <label className="form-label">Patient</label>
                <input type="text" className="input" value={selectedRequest.patientName} disabled />
              </div>
              <div className="form-group">
                <label className="form-label">Test Name</label>
                <input type="text" className="input" value={selectedRequest.testName} disabled />
              </div>
              <div className="form-group">
                <label className="form-label">Sample Type *</label>
                <select
                  className="select"
                  value={sampleForm.sampleType}
                  onChange={e => setSampleForm({ ...sampleForm, sampleType: e.target.value })}
                  required
                >
                  <option value="Blood">Blood</option>
                  <option value="Urine">Urine</option>
                  <option value="Stool">Stool</option>
                  <option value="Swab">Swab</option>
                  <option value="Other">Other</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Collected By (Staff Name) *</label>
                <input
                  type="text"
                  className="input"
                  value={sampleForm.collectedBy}
                  onChange={e => setSampleForm({ ...sampleForm, collectedBy: e.target.value })}
                  required
                />
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '20px' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowSampleModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">Save Sample Record</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* --- MODAL 3: ENTER RESULT --- */}
      {showResultModal && selectedRequest && (
        <div className="modal-overlay">
          <div className="modal-content" style={{ maxWidth: '780px' }}>
            <div className="modal-header">
              <h3>Enter Test Results (Req #{selectedRequest.id} - {selectedRequest.testName})</h3>
              <button onClick={() => setShowResultModal(false)} style={{ background: 'none', border: 'none', fontSize: '1.2rem', cursor: 'pointer' }}>✕</button>
            </div>
            <form onSubmit={handleSaveResultDraft}>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                <div className="form-group">
                  <label className="form-label">Technician Name *</label>
                  <input
                    type="text"
                    className="input"
                    value={resultForm.technicianName}
                    onChange={e => setResultForm({ ...resultForm, technicianName: e.target.value })}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Notes</label>
                  <input
                    type="text"
                    className="input"
                    value={resultForm.notes}
                    onChange={e => setResultForm({ ...resultForm, notes: e.target.value })}
                  />
                </div>
              </div>

              <h4 style={{ marginTop: '16px', marginBottom: '8px', color: '#1e293b' }}>Result Parameters</h4>

              {resultForm.parameters.map((p, idx) => (
                <div key={idx} style={{ background: '#f8fafc', padding: '12px', borderRadius: '8px', marginBottom: '10px', border: '1px solid #e2e8f0' }}>
                  <div style={{ display: 'grid', gridTemplateColumns: '2fr 1.5fr 1fr 1.5fr 1fr auto', gap: '8px', alignItems: 'center' }}>
                    <input
                      type="text"
                      className="input"
                      placeholder="Parameter (e.g. Hemoglobin)"
                      value={p.parameterName}
                      onChange={e => handleParamChange(idx, 'parameterName', e.target.value)}
                      required
                    />
                    <input
                      type="text"
                      className="input"
                      placeholder="Value (e.g. 14.5)"
                      value={p.resultValue}
                      onChange={e => handleParamChange(idx, 'resultValue', e.target.value)}
                      required
                    />
                    <input
                      type="text"
                      className="input"
                      placeholder="Unit (g/dL)"
                      value={p.unit}
                      onChange={e => handleParamChange(idx, 'unit', e.target.value)}
                    />
                    <input
                      type="text"
                      className="input"
                      placeholder="Ref Range (13.5-17.5)"
                      value={p.referenceRange}
                      onChange={e => handleParamChange(idx, 'referenceRange', e.target.value)}
                    />
                    <select
                      className="select"
                      value={p.abnormalStatus}
                      onChange={e => handleParamChange(idx, 'abnormalStatus', e.target.value)}
                    >
                      <option value="NORMAL">NORMAL</option>
                      <option value="HIGH">HIGH</option>
                      <option value="LOW">LOW</option>
                    </select>
                    <button type="button" onClick={() => handleRemoveParamRow(idx)} style={{ color: '#dc2626', background: 'none', border: 'none', cursor: 'pointer', fontWeight: 700 }}>✕</button>
                  </div>
                </div>
              ))}

              <button type="button" className="btn btn-secondary btn-sm" onClick={handleAddParamRow} style={{ marginTop: '4px' }}>
                + Add Parameter
              </button>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '20px' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowResultModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">Save Result Draft</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
