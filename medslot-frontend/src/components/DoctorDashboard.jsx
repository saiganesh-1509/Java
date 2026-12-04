import { useEffect, useState } from "react";
import { apiRequest, getSavedAuth } from "../api/medslotApi";

export default function DoctorDashboard() {
  const auth = getSavedAuth();
  const [doctorId, setDoctorId] = useState(null);
  const [profile, setProfile] = useState(null);
  const [slotForm, setSlotForm] = useState({
    date: new Date().toISOString().split("T")[0],
    startTime: "09:00",
    endTime: "13:00",
    durationMinutes: 30,
  });
  const [slots, setSlots] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const resolveDoctorId = async () => {
    const allDoctors = await apiRequest("/doctors");
    const match = allDoctors.find(
      (d) =>
        (auth?.email && d.email?.toLowerCase() === auth.email.toLowerCase()) ||
        (auth?.fullName && d.fullName?.toLowerCase() === auth.fullName.toLowerCase())
    );
    if (match) {
      setDoctorId(match.id);
      setProfile(match);
      return match.id;
    }
    return null;
  };

  const loadDoctorData = async (dateToLoad = slotForm.date) => {
    try {
      const [apptList, resolvedId] = await Promise.all([
        apiRequest("/appointments/doctor"),
        doctorId ? Promise.resolve(doctorId) : resolveDoctorId(),
      ]);
      setAppointments(apptList);

      if (resolvedId) {
        const slotList = await apiRequest(`/doctors/${resolvedId}/slots?date=${dateToLoad}`);
        setSlots(slotList);
      }
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    loadDoctorData();
  }, []);

  const handleSlotFormChange = (e) => {
    const { name, value } = e.target;
    const updated = {
      ...slotForm,
      [name]: name === "durationMinutes" ? Number(value) : value,
    };
    setSlotForm(updated);

    if (name === "date" && doctorId) {
      apiRequest(`/doctors/${doctorId}/slots?date=${value}`)
        .then(setSlots)
        .catch((err) => setError(err.message));
    }
  };

  const handleGenerateSlots = async (e) => {
    e.preventDefault();
    setError("");
    setMessage("");
    try {
      const created = await apiRequest("/slots", {
        method: "POST",
        body: {
          slotDate: slotForm.date,
          startTime: slotForm.startTime,
          endTime: slotForm.endTime,
          durationMinutes: slotForm.durationMinutes,
        },
      });
      if (Array.isArray(created)) {
        setSlots(created);
        setMessage(`Generated ${created.length} OPD consultation slots for ${slotForm.date}.`);
      } else {
        setMessage(`OPD slots generated for ${slotForm.date}.`);
      }
      await loadDoctorData(slotForm.date);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleComplete = async (appointmentId) => {
    setError("");
    setMessage("");
    try {
      await apiRequest(`/appointments/${appointmentId}/complete`, { method: "PATCH" });
      setMessage("Consultation marked as COMPLETED.");
      loadDoctorData(slotForm.date);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDoctorCancel = async (appointmentId) => {
    setError("");
    setMessage("");
    try {
      await apiRequest(`/appointments/${appointmentId}/cancel`, { method: "PATCH" });
      setMessage("Appointment cancelled and slot reopened.");
      loadDoctorData(slotForm.date);
    } catch (err) {
      setError(err.message);
    }
  };

  const confirmedVisits = appointments.filter((a) => a.status === "CONFIRMED").length;
  const completedVisits = appointments.filter((a) => a.status === "COMPLETED").length;

  return (
    <div>
      <section className="hospital-hero">
        <div>
          <h2>
            {profile?.fullName || auth?.fullName || "Consultant Portal"}
            {profile?.verified && <span className="verified-chip">✓ Verified Specialist</span>}
          </h2>
          <p>
            {profile
              ? `${profile.specialization} • Consultation Fee: ₹${profile.consultationFee} — Manage OPD slot windows and patient visits.`
              : "Generate daily OPD slots and manage confirmed patient consultations."}
          </p>
        </div>
        <div className="hero-stats">
          <div className="stat-box">
            <span className="stat-num">{slots.length}</span>
            <span className="stat-label">Open Slots ({slotForm.date})</span>
          </div>
          <div className="stat-box">
            <span className="stat-num">{confirmedVisits}</span>
            <span className="stat-label">Confirmed Queue</span>
          </div>
          <div className="stat-box">
            <span className="stat-num">{completedVisits}</span>
            <span className="stat-label">Completed</span>
          </div>
        </div>
      </section>

      <div className="dashboard-grid">
        {message && <div className="alert success">{message}</div>}
        {error && <div className="alert error">{error}</div>}

        <section className="card col-5">
          <div className="card-header">
            <h3>Generate OPD Time Slots</h3>
          </div>

          <form onSubmit={handleGenerateSlots} className="form-grid">
            <label>
              OPD Date
              <input
                type="date"
                name="date"
                value={slotForm.date}
                onChange={handleSlotFormChange}
                required
              />
            </label>

            <div className="inline-bar">
              <label style={{ flex: 1 }}>
                Shift Start
                <input
                  type="time"
                  name="startTime"
                  value={slotForm.startTime}
                  onChange={handleSlotFormChange}
                  required
                />
              </label>

              <label style={{ flex: 1 }}>
                Shift End
                <input
                  type="time"
                  name="endTime"
                  value={slotForm.endTime}
                  onChange={handleSlotFormChange}
                  required
                />
              </label>
            </div>

            <label>
              Slot Duration (Minutes)
              <select
                name="durationMinutes"
                value={slotForm.durationMinutes}
                onChange={handleSlotFormChange}
              >
                <option value={15}>15 minutes</option>
                <option value={20}>20 minutes</option>
                <option value={30}>30 minutes</option>
                <option value={45}>45 minutes</option>
                <option value={60}>60 minutes</option>
              </select>
            </label>

            <button type="submit" className="btn primary">
              Generate Slots
            </button>
          </form>
        </section>

        <section className="card col-7">
          <div className="card-header">
            <h3>Available Slots on {slotForm.date}</h3>
            <span className="muted">{slots.length} open</span>
          </div>

          {slots.length === 0 ? (
            <p className="muted">
              No open slots shown for {slotForm.date}. Generate slots on the left or verify your
              profile with Admin if newly registered.
            </p>
          ) : (
            <div className="slot-grid">
              {slots.map((slot) => (
                <div key={slot.id} className="slot-chip" style={{ cursor: "default" }}>
                  {slot.startTime.slice(0, 5)} – {slot.endTime.slice(0, 5)}
                </div>
              ))}
            </div>
          )}
        </section>

        <section className="card full-span">
          <div className="card-header">
            <h3>Patient Consultation Queue</h3>
            <span className="muted">{appointments.length} appointments</span>
          </div>

          {appointments.length === 0 ? (
            <p className="muted">No patient appointments scheduled yet.</p>
          ) : (
            <div className="table-wrap">
              <table className="clinical-table">
                <thead>
                  <tr>
                    <th>Patient Name</th>
                    <th>OPD Date</th>
                    <th>Time Window</th>
                    <th>Symptoms / Notes</th>
                    <th>Status</th>
                    <th>Clinical Action</th>
                  </tr>
                </thead>
                <tbody>
                  {appointments.map((appt) => (
                    <tr key={appt.id}>
                      <td>
                        <strong>{appt.patientName || "Patient"}</strong>
                      </td>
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
                          <div className="inline-bar">
                            <button
                              className="btn primary"
                              onClick={() => handleComplete(appt.id)}
                            >
                              Mark Completed
                            </button>
                            <button
                              className="btn danger"
                              onClick={() => handleDoctorCancel(appt.id)}
                            >
                              Cancel
                            </button>
                          </div>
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