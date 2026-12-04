import { useEffect, useState } from "react";
import { apiRequest } from "../api/medslotApi";

const DEPARTMENTS = [
  "All",
  "Cardiology",
  "Dermatology",
  "Neurology",
  "Orthopedics",
  "Pediatrics",
  "General",
];

function getInitials(name = "") {
  return name
    .replace(/^Dr\.?\s*/i, "")
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((n) => n[0].toUpperCase())
    .join("");
}

export default function PatientDashboard() {
  const todayStr = new Date().toISOString().split("T")[0];
  const [doctors, setDoctors] = useState([]);
  const [specialization, setSpecialization] = useState("");
  const [activeDept, setActiveDept] = useState("All");
  const [selectedDoctor, setSelectedDoctor] = useState(null);
  const [slotDate, setSlotDate] = useState(todayStr);
  const [slots, setSlots] = useState([]);
  const [selectedSlot, setSelectedSlot] = useState(null);
  const [notes, setNotes] = useState("");
  const [appointments, setAppointments] = useState([]);
  const [bookingLoading, setBookingLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const loadDoctors = async (spec = "") => {
    try {
      const query = spec.trim()
        ? `?specialization=${encodeURIComponent(spec.trim())}`
        : "";
      const data = await apiRequest(`/doctors${query}`);
      setDoctors(data);
    } catch (err) {
      setError(err.message);
    }
  };

  const loadMyAppointments = async () => {
    try {
      const data = await apiRequest("/appointments/my");
      setAppointments(data);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    loadDoctors();
    loadMyAppointments();
  }, []);

  const handleDeptClick = (dept) => {
    setActiveDept(dept);
    const query = dept === "All" ? "" : dept;
    setSpecialization(query);
    loadDoctors(query);
  };

  const loadSlots = async (doctorId, date) => {
    setError("");
    setSelectedSlot(null);
    try {
      const data = await apiRequest(`/doctors/${doctorId}/slots?date=${date}`);
      setSlots(data);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleSelectDoctor = (doctor) => {
    setSelectedDoctor(doctor);
    setMessage("");
    loadSlots(doctor.id, slotDate);
  };

  const handleDateChange = (newDate) => {
    setSlotDate(newDate);
    if (selectedDoctor) {
      loadSlots(selectedDoctor.id, newDate);
    }
  };

  const handleConfirmBook = async () => {
    if (!selectedSlot) return;
    setError("");
    setMessage("");
    setBookingLoading(true);
    try {
      await apiRequest("/appointments", {
        method: "POST",
        body: { slotId: selectedSlot.id, notes },
      });
      setMessage(
        `OPD Appointment confirmed with ${selectedDoctor.fullName} on ${slotDate} (${selectedSlot.startTime.slice(0, 5)} – ${selectedSlot.endTime.slice(0, 5)}).`
      );
      setNotes("");
      setSelectedSlot(null);
      loadSlots(selectedDoctor.id, slotDate);
      loadMyAppointments();
    } catch (err) {
      setError(err.message);
    } finally {
      setBookingLoading(false);
    }
  };

  const handleCancel = async (appointmentId) => {
    setError("");
    setMessage("");
    try {
      await apiRequest(`/appointments/${appointmentId}/cancel`, { method: "PATCH" });
      setMessage("Appointment cancelled and OPD slot released.");
      loadMyAppointments();
      if (selectedDoctor) {
        loadSlots(selectedDoctor.id, slotDate);
      }
    } catch (err) {
      setError(err.message);
    }
  };

  const confirmedCount = appointments.filter((a) => a.status === "CONFIRMED").length;

  return (
    <div>
      <section className="hospital-hero">
        <div>
          <h2>Book an Outpatient Consultation</h2>
          <p>
            Select from board-verified specialists across departments and reserve a confirmed
            consultation window in real time.
          </p>
        </div>
        <div className="hero-stats">
          <div className="stat-box">
            <span className="stat-num">{doctors.length}</span>
            <span className="stat-label">Verified Specialists</span>
          </div>
          <div className="stat-box">
            <span className="stat-num">{confirmedCount}</span>
            <span className="stat-label">Upcoming Visits</span>
          </div>
          <div className="stat-box">
            <span className="stat-num">{appointments.length}</span>
            <span className="stat-label">Total Bookings</span>
          </div>
        </div>
      </section>

      <div className="dashboard-grid">
        {message && <div className="alert success">{message}</div>}
        {error && <div className="alert error">{error}</div>}

        <section className="card col-7">
          <div className="card-header">
            <h3>Find a Specialist</h3>
            <span className="muted">{doctors.length} available</span>
          </div>

          <div className="inline-bar">
            <input
              placeholder="Search department or specialty..."
              value={specialization}
              onChange={(e) => {
                setSpecialization(e.target.value);
                setActiveDept("");
              }}
            />
            <button className="btn primary" onClick={() => loadDoctors(specialization)}>
              Search
            </button>
            {(specialization || activeDept !== "All") && (
              <button className="btn secondary" onClick={() => handleDeptClick("All")}>
                Reset
              </button>
            )}
          </div>

          <div className="dept-pills">
            {DEPARTMENTS.map((dept) => (
              <button
                key={dept}
                type="button"
                className={`dept-pill ${activeDept === dept ? "active" : ""}`}
                onClick={() => handleDeptClick(dept)}
              >
                {dept}
              </button>
            ))}
          </div>

          <div className="list-stack">
            {doctors.length === 0 && (
              <p className="muted">
                No verified specialists found for this filter. Try resetting the department filter.
              </p>
            )}
            {doctors.map((doc) => (
              <div
                key={doc.id}
                className={`list-item ${selectedDoctor?.id === doc.id ? "active-item" : ""}`}
              >
                <div className="doctor-meta">
                  <div className="doc-avatar">{getInitials(doc.fullName)}</div>
                  <div>
                    <div>
                      <strong>{doc.fullName}</strong>
                      <span className="verified-chip">✓ Board Verified</span>
                    </div>
                    <div className="muted">
                      {doc.specialization} • Consultation Fee:{" "}
                      <strong>₹{doc.consultationFee}</strong>
                    </div>
                    {doc.bio && <p className="small-text">{doc.bio}</p>}
                  </div>
                </div>
                <button className="btn primary" onClick={() => handleSelectDoctor(doc)}>
                  {selectedDoctor?.id === doc.id ? "Selected" : "Check Slots"}
                </button>
              </div>
            ))}
          </div>
        </section>

        <section className="card col-5">
          <div className="card-header">
            <h3>
              {selectedDoctor
                ? `OPD Schedule: ${selectedDoctor.fullName}`
                : "Select a Doctor"}
            </h3>
            {selectedDoctor && slotDate !== todayStr && (
              <button
                type="button"
                className="btn secondary"
                onClick={() => handleDateChange(todayStr)}
              >
                Today
              </button>
            )}
          </div>

          {!selectedDoctor ? (
            <p className="muted">
              Choose a specialist on the left to inspect open OPD consultation windows for your
              preferred date.
            </p>
          ) : (
            <>
              <div className="form-grid">
                <label>
                  Preferred Visit Date
                  <input
                    type="date"
                    value={slotDate}
                    onChange={(e) => handleDateChange(e.target.value)}
                  />
                </label>
                <label>
                  Symptoms / Reason for Visit (Optional)
                  <input
                    placeholder="e.g. Routine checkup, follow-up..."
                    value={notes}
                    onChange={(e) => setNotes(e.target.value)}
                  />
                </label>
              </div>

              <div className="slot-grid">
                {slots.length === 0 && (
                  <p className="muted" style={{ gridColumn: "1 / -1" }}>
                    No open slots on {slotDate}. Try another date.
                  </p>
                )}
                {slots.map((slot) => (
                  <button
                    key={slot.id}
                    type="button"
                    className={`slot-chip ${selectedSlot?.id === slot.id ? "selected" : ""}`}
                    onClick={() => setSelectedSlot(slot)}
                  >
                    {slot.startTime.slice(0, 5)} – {slot.endTime.slice(0, 5)}
                  </button>
                ))}
              </div>

              {selectedSlot && (
                <div className="booking-confirm-bar">
                  <div>
                    <div className="confirm-title">Ready to Confirm OPD Visit</div>
                    <div className="confirm-meta">
                      <strong>{selectedDoctor.fullName}</strong> ({selectedDoctor.specialization}) •{" "}
                      {slotDate} at{" "}
                      <strong>
                        {selectedSlot.startTime.slice(0, 5)} – {selectedSlot.endTime.slice(0, 5)}
                      </strong>{" "}
                      • Fee: <strong>₹{selectedDoctor.consultationFee}</strong>
                    </div>
                  </div>
                  <div className="inline-bar">
                    <button
                      type="button"
                      className="btn primary"
                      disabled={bookingLoading}
                      onClick={handleConfirmBook}
                    >
                      {bookingLoading ? "Confirming..." : "Confirm Appointment"}
                    </button>
                    <button
                      type="button"
                      className="btn secondary"
                      onClick={() => setSelectedSlot(null)}
                    >
                      Clear
                    </button>
                  </div>
                </div>
              )}
            </>
          )}
        </section>

        <section className="card full-span">
          <div className="card-header">
            <h3>My Outpatient Appointments</h3>
            <span className="muted">{appointments.length} records</span>
          </div>

          {appointments.length === 0 ? (
            <p className="muted">You have no scheduled appointments yet.</p>
          ) : (
            <div className="table-wrap">
              <table className="clinical-table">
                <thead>
                  <tr>
                    <th>Consultant</th>
                    <th>Department</th>
                    <th>Visit Date</th>
                    <th>Time Window</th>
                    <th>Clinical Notes</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {appointments.map((appt) => (
                    <tr key={appt.id}>
                      <td>
                        <strong>{appt.doctorName}</strong>
                      </td>
                      <td>{appt.specialization}</td>
                      <td>{appt.slotDate}</td>
                      <td>
                        <strong>
                          {appt.startTime.slice(0, 5)} – {appt.endTime.slice(0, 5)}
                        </strong>
                      </td>
                      <td className="muted">{appt.notes || "—"}</td>
                      <td>
                        <span className={`badge ${appt.status.toLowerCase()}`}>
                          {appt.status}
                        </span>
                      </td>
                      <td>
                        {appt.status === "CONFIRMED" ? (
                          <button
                            className="btn danger"
                            onClick={() => handleCancel(appt.id)}
                          >
                            Cancel Visit
                          </button>
                        ) : (
                          <span className="muted">—</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}