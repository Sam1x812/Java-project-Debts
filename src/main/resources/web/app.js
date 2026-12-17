let students = [];
let selectedKey = null;

function enc(k) {
  return encodeURIComponent(k);
}

async function api(url, opt) {
  const r = await fetch(url, opt);
  const t = await r.text();
  let d;
  try {
    d = JSON.parse(t);
  } catch {
    d = t;
  }
  if (!r.ok) throw new Error(typeof d === "string" ? d : d.error || r.status);
  return d;
}

function setBusy(on) {
  document.querySelectorAll("button").forEach((b) => (b.disabled = on));
}

function showView(name) {
  document.querySelectorAll(".view").forEach((v) => (v.hidden = true));
  document.getElementById("view-" + name).hidden = false;
  document.querySelectorAll(".nav-item").forEach((b) => {
    b.classList.toggle("active", b.dataset.view === name);
  });
  if (name === "pdfs") refreshPdfs();
}

async function reload() {
  setBusy(true);
  try {
    await api("/api/reload", { method: "POST" });
    students = await api("/api/students");
    renderStudents();
    if (selectedKey) {
      const still = students.some((s) => s.key === selectedKey);
      if (still) await selectStudent(selectedKey);
      else clearDetail();
    }
  } finally {
    setBusy(false);
  }
}

function clearDetail() {
  selectedKey = null;
  document.getElementById("detailCard").hidden = true;
  document.getElementById("detailEmpty").hidden = false;
}

function renderStudents() {
  const q = (document.getElementById("search").value || "").trim().toLowerCase();
  const rows = students.filter((s) => {
    if (!q) return true;
    return (
      s.fullName.toLowerCase().includes(q) ||
      String(s.group).toLowerCase().includes(q) ||
      String(s.parentName || "").toLowerCase().includes(q)
    );
  });

  document.getElementById("countLabel").textContent = rows.length + " из " + students.length;
  const tbody = document.getElementById("studentRows");
  if (!rows.length) {
    tbody.innerHTML = '<tr><td colspan="4" class="muted">Нет данных — загрузите Excel</td></tr>';
    return;
  }

  tbody.innerHTML = rows
    .map((s) => {
      const active = s.key === selectedKey ? "active" : "";
      return `<tr class="${active}" data-key="${escapeAttr(s.key)}">
        <td>${escapeHtml(s.fullName)}</td>
        <td>${escapeHtml(s.group)}</td>
        <td><strong>${s.debtSum}</strong></td>
        <td>${escapeHtml(s.parentName || "—")}</td>
      </tr>`;
    })
    .join("");

  tbody.querySelectorAll("tr[data-key]").forEach((tr) => {
    tr.addEventListener("click", () => selectStudent(tr.dataset.key));
  });
}

async function selectStudent(key) {
  selectedKey = key;
  renderStudents();
  const d = await api("/api/students/" + enc(key));
  document.getElementById("detailEmpty").hidden = true;
  const card = document.getElementById("detailCard");
  card.hidden = false;
  document.getElementById("detailTitle").textContent = d.fullName;
  document.getElementById("detailMeta").textContent =
    "Группа " + d.group +
    " · заказчик: " + (d.parentName || "—") +
    " · " + (d.parentEmail || "нет почты");

  document.getElementById("detailRows").innerHTML = (d.rows || [])
    .map(
      (r) => `<tr>
        <td>${escapeHtml(r.name)}</td>
        <td>${r.started}</td>
        <td>${r.passed}</td>
        <td>${r.waiting}</td>
        <td>${r.debt}</td>
        <td>${r.available}</td>
        <td>${r.earned}</td>
      </tr>`
    )
    .join("") || '<tr><td colspan="7">Нет дисциплин</td></tr>';
}

async function pdfOne() {
  if (!selectedKey) return alert("Выберите студента");
  setBusy(true);
  try {
    const r = await api("/api/generate/" + enc(selectedKey), { method: "POST" });
    await refreshPdfs();
    alert("PDF готов: " + r.file);
  } catch (e) {
    alert(e.message);
  } finally {
    setBusy(false);
  }
}

async function sendOne() {
  if (!selectedKey) return alert("Выберите студента");
  setBusy(true);
  try {
    const r = await api("/api/send/" + enc(selectedKey), { method: "POST" });
    alert(r.message);
  } catch (e) {
    alert(e.message);
  } finally {
    setBusy(false);
  }
}

async function refreshPdfs() {
  const files = await api("/api/pdfs");
  const ul = document.getElementById("pdfList");
  ul.innerHTML = files.length
    ? files
        .map(
          (f) =>
            `<li><a href="/files/${encodeURIComponent(f)}" target="_blank">${escapeHtml(f)}</a></li>`
        )
        .join("")
    : "<li class='muted'>Пока пусто</li>";
}

async function uploadFile(kind, file) {
  const status = document.getElementById("st-" + kind);
  status.textContent = "загрузка…";
  try {
    const buf = await file.arrayBuffer();
    const r = await api("/api/upload/" + kind, {
      method: "POST",
      headers: {
        "Content-Type": "application/octet-stream",
        "X-Filename": file.name,
      },
      body: buf,
    });
    status.textContent = "ок: " + (r.file || file.name);
    await reload();
  } catch (e) {
    status.textContent = "ошибка: " + e.message;
  }
}

function escapeHtml(s) {
  return String(s ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function escapeAttr(s) {
  return escapeHtml(s).replaceAll("'", "&#39;");
}

document.querySelectorAll(".nav-item").forEach((b) => {
  b.addEventListener("click", () => showView(b.dataset.view));
});
document.getElementById("btnPdf").onclick = () => pdfOne();
document.getElementById("btnSend").onclick = () => sendOne();
document.getElementById("search").oninput = () => renderStudents();

document.querySelectorAll(".upload-card input").forEach((input) => {
  input.addEventListener("change", () => {
    if (input.files && input.files[0]) {
      uploadFile(input.dataset.kind, input.files[0]);
    }
  });
});

reload().catch((e) => {
  console.error(e);
  document.getElementById("studentRows").innerHTML =
    '<tr><td colspan="4" class="muted">Сервер недоступен</td></tr>';
});
