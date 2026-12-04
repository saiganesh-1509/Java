import { useState } from "react";
import { clearAuth, getSavedAuth } from "./api/medslotApi";
import AuthView from "./components/AuthView";
import PatientDashboard from "./components/PatientDashboard";
import DoctorDashboard from "./components/DoctorDashboard";
import AdminDashboard from "./components/AdminDashboard";
import "./App.css";

export default function App() {
  const [auth, setAuth] = useState(() => getSavedAuth());

  const handleLogout = () => {
    clearAuth();
    setAuth(null);
  };

  return (
    <div className="app-shell">
      <div className="utility-bar">
        <span>24/7 Clinical Appointment Desk • Instant OPD &amp; Specialist Booking</span>
        <span>
          Emergency Helpline: <strong>1800-102-MEDS</strong> • OPD Hours: Mon–Sat, 08:00 AM – 08:00 PM
        </span>
      </div>

      <header className="topbar">
        <div className="brand-group">
          <div className="brand-logo">+</div>
          <div>
            <h1>MedSlot Multi-Specialty Hospital</h1>
            <span className="subtitle">Outpatient Department &amp; Consultant Scheduling Portal</span>
          </div>
        </div>

        {auth && (
          <div className="inline-bar">
            <span className="user-pill">
              {auth.fullName}
              <span className="role-tag">{auth.role}</span>
            </span>
            <button className="btn secondary" onClick={handleLogout}>
              Sign Out
            </button>
          </div>
        )}
      </header>

      <main className="main-container">
        {!auth && <AuthView onAuthSuccess={setAuth} />}
        {auth?.role === "PATIENT" && <PatientDashboard />}
        {auth?.role === "DOCTOR" && <DoctorDashboard />}
        {auth?.role === "ADMIN" && <AdminDashboard />}
      </main>

      <footer className="hospital-footer">
        <span>© 2026 MedSlot Multi-Specialty Hospital Portal</span>
        <span>HIPAA-Aligned Access Control • Real-Time Concurrency Protected</span>
      </footer>
    </div>
  );
}