import { useEffect, useState } from "react";
import { apiRequest } from "../api/medslotApi";

function getInitials(name = "") {
  return name
    .replace(/^Dr\.?\s*/i, "")
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((n) => n[0].toUpperCase())
    .join("");
}

export default function AdminDashboard() {
  const [doctors, setDoctors] = useState([]);
  const [manualDoctorId, setManualDoctorId] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const loadDoctors = async () => {
    try {
      const data = await apiRequest("/doctors");
      setDoctors(data);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    loadDoctors();
  }, []);

  const handleVerify = async (doctorId, label = "") => {
    setError("");
    setMessage("");
    if (!doctorId) {
      setError("Please provide a valid Doctor ID.");
      return;
    }
    try {
      await apiRequest(`/admin/doctors/${doctorId}/verify`, { method: "PATCH" });
      setMessage(`Doctor #${doctorId}${label ? ` (${label})` : ""} verified successfully.`);
      setManualDoctorId("");
      loadDoctors();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div>
      <section className="hospital-hero">
        <div>
          <h2>Hospital Credential &amp; Directory Administration</h2>
          <p>
            Verify specialist credentials and publish approved consultants to the patient booking
            portal.
          </p>
        </div>
        <div className="hero-stats">
          <div className="stat-box">
            <span className="stat-num">{doctors.length}</span>
            <span className="stat-label">Listed Doctors</span>
          </div>
          <div className="stat-box">
            <span className="stat-num">RBAC</span>
            <span className="stat-label">Admin Guard Active</span>
          </div>
        </div>
      </section>

      <div className="dashboard-grid">
        {message && <div className="alert success">{message}</div>}
        {error && <div className="alert error">{error}</div>}

        <section className="card full-span">
          <div className="card-header">
            <h3>Doctor Verification Control</h3>
            <button className="btn secondary" onClick={loadDoctors}>
              Refresh List
            </button>
          </div>

          <div className="inline-bar" style={{ marginBottom: "1rem" }}>
            <input
              type="number"
              placeholder="Enter Doctor ID to verify (e.g. 1, 2)..."
              value={manualDoctorId}
              onChange={(e) => setManualDoctorId(e.target.value)}
            />
            <button
              type="button"
              className="btn primary"
              onClick={() => handleVerify(manualDoctorId)}
            >
              Verify by ID
            </button>
          </div>

          {doctors.length === 0 ? (
            <p className="muted">
              No doctors returned by /doctors yet. You can still verify a doctor above by entering
              their Doctor ID.
            </p>
          ) : (
            <div className="list-stack">
              {doctors.map((doc) => (
                <div key={doc.id} className="list-item">
                  <div className="doctor-meta">
                    <div className="doc-avatar">{getInitials(doc.fullName)}</div>
                    <div>
                      <div>
                        <strong>{doc.fullName}</strong>{" "}
                        <span className="muted">(ID: #{doc.id})</span>
                        {doc.verified ? (
                          <span className="verified-chip">✓ Verified</span>
                        ) : (
                          <span className="badge pending" style={{ marginLeft: "0.4rem" }}>
                            UNVERIFIED
                          </span>
                        )}
                      </div>
                      <div className="muted">
                        {doc.specialization} • Fee: <strong>₹{doc.consultationFee}</strong>
                      </div>
                      {doc.bio && <p className="small-text">{doc.bio}</p>}
                    </div>
                  </div>

                  {!doc.verified && (
                    <button
                      className="btn primary"
                      onClick={() => handleVerify(doc.id, doc.fullName)}
                    >
                      Approve &amp; Verify
                    </button>
                  )}
                </div>
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}