let students = [];

function enc(k) {
  return encodeURIComponent(k);
}

async function api(url, opt) {
  const r = await fetch(url, opt);
  const t = await r.text();
  let d;
  try { d = JSON.parse(t); } catch { d = t; }
  if (!r.ok) throw new Error(typeof d === "string" ? d : (d.error || r.status));
  return d;
}

async function reload() {
  await api("/api/reload", { method: "POST" });
  students = await api("/api/students");
  const sel = document.getElementById("studentSelect");
  sel.innerHTML = '<option value="">---</option>';
  students.forEach((s) => {
    const o = document.createElement("option");
    o.value = s.key;
    o.textContent = s.fullName + " / " + s.group;
    sel.appendChild(o);
  });
  document.getElementById("info").innerHTML = "загружено: " + students.length;
  await refreshPdfs();
  await refreshLog();
}

async function show() {
  const key = document.getElementById("studentSelect").value;
  if (!key) { alert("выбери студента"); return; }
  const d = await api("/api/students/" + enc(key));
  document.getElementById("info").innerHTML =
    "ФИО: " + d.fullName + "<br>" +
    "группа: " + d.group + "<br>" +
    "заказчик: " + (d.parentName || "-") + "<br>" +
    "почта: " + (d.parentEmail || "-");

  const tb = document.querySelector("#tbl tbody");
  tb.innerHTML = "";
  (d.rows || []).forEach((r) => {
    const tr = document.createElement("tr");
    tr.innerHTML =
      "<td>" + r.name + "</td>" +
      "<td>" + r.started + "</td>" +
      "<td>" + r.passed + "</td>" +
      "<td>" + r.waiting + "</td>" +
      "<td>" + r.debt + "</td>" +
      "<td>" + r.available + "</td>" +
      "<td>" + r.earned + "</td>";
    tb.appendChild(tr);
  });
}

async function pdfOne() {
  const key = document.getElementById("studentSelect").value;
  if (!key) { alert("выбери студента"); return; }
  const r = await api("/api/generate/" + enc(key), { method: "POST" });
  await refreshPdfs();
  alert("ok: " + r.file);
}

async function sendOne() {
  const key = document.getElementById("studentSelect").value;
  if (!key) { alert("выбери студента"); return; }
  const r = await api("/api/send/" + enc(key), { method: "POST" });
  await refreshLog();
  alert(r.message);
}

async function allPdf() {
  if (!students.length) await reload();
  const r = await api("/api/generate", { method: "POST" });
  await refreshPdfs();
  alert("pdf: " + r.count);
}

async function refreshPdfs() {
  const files = await api("/api/pdfs");
  document.getElementById("pdfs").innerHTML = files.length
    ? files.map((f) => '<div><a href="/files/' + encodeURIComponent(f) + '" target="_blank">' + f + "</a></div>").join("")
    : "-";
}

async function refreshLog() {
  const lines = await api("/api/log");
  document.getElementById("log").textContent = (lines || []).join("\n");
}

document.getElementById("btnReload").onclick = () => reload().catch((e) => alert(e.message));
document.getElementById("btnShow").onclick = () => show().catch((e) => alert(e.message));
document.getElementById("btnPdf").onclick = () => pdfOne().catch((e) => alert(e.message));
document.getElementById("btnSend").onclick = () => sendOne().catch((e) => alert(e.message));
document.getElementById("btnAll").onclick = () => allPdf().catch((e) => alert(e.message));

reload().catch(() => {
  document.getElementById("info").innerHTML = "запусти Main, потом жми загрузить";
});
