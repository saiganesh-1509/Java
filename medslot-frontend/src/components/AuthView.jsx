import { useState } from "react";
import { apiRequest, saveAuth } from "../api/medslotApi";

export default function AuthView({ onAuthSuccess }) {
  const [isRegister, setIsRegister] = useState(false);
  const [role, setRole] = useState("PATIENT");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [form, setForm] = useState({
    fullName: "",
    email: "",
    password: "",
    specialization: "",
    consultationFee: 500,
    bio: "",
  });

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: name === "consultationFee" ? Number(value) : value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const endpoint = isRegister ? "/auth/register" : "/auth/login";
      const payload = isRegister
        ? {
            fullName: form.fullName,
            email: form.email,
            password: form.password,
            role,
            ...(role === "DOCTOR" && {
              specialization: form.specialization,
              consultationFee: form.consultationFee,
              bio: form.bio,
            }),
          }
        : {
            email: form.email,
            password: form.password,
          };

      const authData = await apiRequest(endpoint, {
        method: "POST",
        body: payload,
      });

      saveAuth(authData);
      onAuthSuccess(authData);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-wrapper">
      <div className="auth-banner">
        <div>
          <h2>Unified Hospital OPD &amp; Consultant Portal</h2>
          <p>
            Access outpatient appointment scheduling, verified specialist directories, and
            real-time consultation queues from one secure clinical workspace.
          </p>
          <ul className="feature-list">
            <li>Optimistic-locked slot reservation prevents double bookings</li>
            <li>Board-verified multi-specialty doctor onboarding</li>
            <li>Dedicated portals for Patients, Consultants &amp; Hospital Admins</li>
          </ul>
        </div>

        <div className="demo-box">
          <div>
            <strong>Admin Demo Access:</strong> admin@medslot.local / Admin@12345
          </div>
          <div style={{ marginTop: "0.25rem", opacity: 0.9 }}>
            Register new Patient or Doctor accounts anytime using the form on the right.
          </div>
        </div>
      </div>

      <div className="card auth-card">
        <h2 style={{ margin: "0 0 0.3rem", color: "#0b2545" }}>
          {isRegister ? "Hospital Portal Registration" : "Clinical Portal Sign In"}
        </h2>
        <p className="muted" style={{ marginBottom: "1.25rem" }}>
          {isRegister
            ? "Create a Patient or Consultant profile to access MedSlot."
            : "Sign in with your registered hospital credentials."}
        </p>

        {error && (
          <div className="alert error" style={{ marginBottom: "1rem" }}>
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="form-grid">
          {isRegister && (
            <>
              <label>
                Portal Role
                <select value={role} onChange={(e) => setRole(e.target.value)}>
                  <option value="PATIENT">Patient (OPD Booking)</option>
                  <option value="DOCTOR">Consultant / Specialist Doctor</option>
                </select>
              </label>

              <label>
                Full Name
                <input
                  name="fullName"
                  value={form.fullName}
                  onChange={handleChange}
                  placeholder="Dr. Meera Nair / Aarav Sharma"
                  required
                />
              </label>
            </>
          )}

          <label>
            Email Address
            <input
              type="email"
              name="email"
              value={form.email}
              onChange={handleChange}
              placeholder="name@hospital.org"
              required
            />
          </label>

          <label>
            Password
            <input
              type="password"
              name="password"
              value={form.password}
              onChange={handleChange}
              placeholder="Minimum 8 characters"
              required
            />
          </label>

          {isRegister && role === "DOCTOR" && (
            <>
              <label>
                Department / Specialization
                <input
                  name="specialization"
                  value={form.specialization}
                  onChange={handleChange}
                  placeholder="Cardiology, Dermatology, Neurology..."
                  required
                />
              </label>

              <label>
                OPD Consultation Fee (₹)
                <input
                  type="number"
                  name="consultationFee"
                  value={form.consultationFee}
                  onChange={handleChange}
                  min="1"
                  required
                />
              </label>

              <label>
                Clinical Qualifications &amp; Bio
                <textarea
                  name="bio"
                  value={form.bio}
                  onChange={handleChange}
                  placeholder="MD, 10+ years clinical experience..."
                  rows={2}
                />
              </label>
            </>
          )}

          <button type="submit" className="btn primary" disabled={loading}>
            {loading
              ? "Authenticating..."
              : isRegister
              ? "Complete Registration"
              : "Sign In to Portal"}
          </button>
        </form>

        <p className="switch-text">
          {isRegister ? "Already registered?" : "New to MedSlot Hospital?"}{" "}
          <button
            type="button"
            className="link-btn"
            onClick={() => {
              setIsRegister(!isRegister);
              setError("");
            }}
          >
            {isRegister ? "Sign In" : "Register Account"}
          </button>
        </p>
      </div>
    </div>
  );
}