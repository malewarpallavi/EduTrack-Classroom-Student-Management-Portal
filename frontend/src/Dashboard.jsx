import { useEffect, useState } from "react";
import { api } from "./api";

const today = () => new Date().toLocaleDateString("en-CA"); // YYYY-MM-DD in local time
const STATUSES = ["PRESENT", "LATE", "ABSENT"];

export default function Dashboard({ user, onLogout }) {
  const isAdmin = user.role === "ADMIN";
  const [batches, setBatches] = useState([]);
  const [batchId, setBatchId] = useState("");
  const [students, setStudents] = useState([]);
  const [summary, setSummary] = useState([]);
  const [date, setDate] = useState(today());
  const [marks, setMarks] = useState({});
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [newBatch, setNewBatch] = useState({ name: "", trainer: "", schedule: "", durationWeeks: 12 });
  const [newStudent, setNewStudent] = useState({ name: "", contact: "" });

  async function run(fn) {
    setError("");
    setBusy(true);
    try {
      await fn();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  async function loadBatches(selectId) {
    const list = await api("/api/batches");
    setBatches(list);
    setBatchId(selectId ?? (list.some((b) => b.id === batchId) ? batchId : list[0]?.id ?? ""));
  }

  async function loadBatchData() {
    const [s, sum] = await Promise.all([
      api(`/api/students?batchId=${batchId}`),
      api(`/api/analytics/batches/${batchId}/attendance`),
    ]);
    setStudents(s);
    setSummary(sum);
  }

  async function loadMarks() {
    const records = await api(`/api/attendance?batchId=${batchId}&date=${date}`);
    const map = {};
    records.forEach((r) => { map[r.studentId] = r.status; });
    setMarks(map);
  }

  useEffect(() => { run(loadBatches); }, []);
  useEffect(() => {
    if (batchId) run(loadBatchData);
    else { setStudents([]); setSummary([]); }
  }, [batchId]);
  useEffect(() => { if (batchId) run(loadMarks); }, [batchId, date]);

  function mark(studentId, status) {
    run(async () => {
      await api("/api/attendance", {
        method: "POST",
        body: JSON.stringify({ batchId, studentId, date, status }),
      });
      setMarks((m) => ({ ...m, [studentId]: status }));
      setSummary(await api(`/api/analytics/batches/${batchId}/attendance`));
    });
  }

  function addBatch() {
    run(async () => {
      const created = await api("/api/batches", {
        method: "POST",
        body: JSON.stringify({ ...newBatch, durationWeeks: Number(newBatch.durationWeeks) }),
      });
      setNewBatch({ name: "", trainer: "", schedule: "", durationWeeks: 12 });
      await loadBatches(created.id);
    });
  }

  function removeBatch() {
    if (!window.confirm("Delete this batch?")) return;
    run(async () => {
      await api(`/api/batches/${batchId}`, { method: "DELETE" });
      setBatchId("");
      await loadBatches();
    });
  }

  function addStudent() {
    run(async () => {
      await api("/api/students", {
        method: "POST",
        body: JSON.stringify({ ...newStudent, batchId }),
      });
      setNewStudent({ name: "", contact: "" });
      await loadBatchData();
    });
  }

  const atRisk = summary.filter((s) => s.atRisk);

  return (
    <div className="app">
      <header>
        <h1>EduTrack</h1>
        <div>
          <span className="muted">{user.email} · {user.role}</span>
          <button className="ghost" onClick={onLogout}>Log out</button>
        </div>
      </header>

      {busy && (
        <p className="muted">Working… the free server can take up to a minute to wake up.</p>
      )}
      {error && <p className="error">{error}</p>}

      <section className="card">
        <h2>Batch</h2>
        <div className="row">
          <select value={batchId} onChange={(e) => setBatchId(e.target.value)}>
            {batches.length === 0 && <option value="">No batches yet</option>}
            {batches.map((b) => (
              <option key={b.id} value={b.id}>{b.name} — {b.trainer}</option>
            ))}
          </select>
          {isAdmin && batchId && (
            <button className="danger" onClick={removeBatch} disabled={busy}>Delete batch</button>
          )}
        </div>
        {isAdmin && (
          <div className="row">
            <input placeholder="Batch name" value={newBatch.name} onChange={(e) => setNewBatch({ ...newBatch, name: e.target.value })} />
            <input placeholder="Trainer" value={newBatch.trainer} onChange={(e) => setNewBatch({ ...newBatch, trainer: e.target.value })} />
            <input placeholder="Schedule" value={newBatch.schedule} onChange={(e) => setNewBatch({ ...newBatch, schedule: e.target.value })} />
            <input type="number" min="1" style={{ width: 90 }} value={newBatch.durationWeeks} onChange={(e) => setNewBatch({ ...newBatch, durationWeeks: e.target.value })} />
            <button onClick={addBatch} disabled={busy}>Add batch</button>
          </div>
        )}
      </section>

      {batchId && (
        <>
          <section className="card">
            <h2>Mark attendance</h2>
            <div className="row">
              <label>Date <input type="date" value={date} onChange={(e) => setDate(e.target.value)} /></label>
            </div>
            <table>
              <thead><tr><th>Student</th><th>Status</th></tr></thead>
              <tbody>
                {students.map((s) => (
                  <tr key={s.id}>
                    <td>{s.name}</td>
                    <td>
                      {STATUSES.map((st) => (
                        <button
                          key={st}
                          className={marks[s.id] === st ? `chip active ${st}` : "chip"}
                          onClick={() => mark(s.id, st)}
                        >
                          {st}
                        </button>
                      ))}
                    </td>
                  </tr>
                ))}
                {students.length === 0 && (
                  <tr><td colSpan="2" className="muted">No students in this batch</td></tr>
                )}
              </tbody>
            </table>
            {isAdmin && (
              <div className="row">
                <input placeholder="Student name" value={newStudent.name} onChange={(e) => setNewStudent({ ...newStudent, name: e.target.value })} />
                <input placeholder="Contact" value={newStudent.contact} onChange={(e) => setNewStudent({ ...newStudent, contact: e.target.value })} />
                <button onClick={addStudent} disabled={busy}>Add student</button>
              </div>
            )}
          </section>

          <section className="card">
            <h2>Attendance overview {atRisk.length > 0 && <span className="badge">{atRisk.length} at risk</span>}</h2>
            <table>
              <thead><tr><th>Student</th><th>Attended</th><th>Percentage</th><th></th></tr></thead>
              <tbody>
                {summary.map((s) => (
                  <tr key={s.studentId}>
                    <td>{s.studentName}</td>
                    <td>{s.attendedDays} / {s.totalDays}</td>
                    <td>{s.percentage}%</td>
                    <td>{s.atRisk && <span className="badge">At risk</span>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            <p className="muted">At risk means below 75% attendance.</p>
          </section>
        </>
      )}
    </div>
  );
}