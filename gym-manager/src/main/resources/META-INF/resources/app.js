// gemeinsame Funktionen fuer alle Seiten
const API = '/api';

async function api(path, method = 'GET', body = null) {
    const options = { method: method, headers: {} };
    if (body !== null) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }
    const res = await fetch(API + path, options);
    if (!res.ok) {
        let msg = 'Fehler ' + res.status;
        try {
            const err = await res.json();
            if (err.message) msg += ': ' + err.message;
        } catch (e) { /* kein json */ }
        throw new Error(msg);
    }
    if (res.status === 204) return null;
    return res.json();
}

function showMessage(text, isError) {
    const el = document.getElementById('message');
    el.textContent = text;
    el.className = isError ? 'error' : 'success';
}

function formatDateTime(value) {
    if (!value) return '-';
    const d = new Date(value);
    return d.toLocaleDateString('de-AT') + ' ' + d.toLocaleTimeString('de-AT', { hour: '2-digit', minute: '2-digit' });
}

function formatDate(value) {
    if (!value) return '-';
    return new Date(value).toLocaleDateString('de-AT');
}

// Dropdown mit allen Mitgliedern fuellen
async function loadMemberSelect(selectId) {
    const members = await api('/members');
    const select = document.getElementById(selectId);
    select.innerHTML = '<option value="">-- Mitglied waehlen --</option>';
    for (const m of members) {
        select.innerHTML += `<option value="${m.id}">${m.lastName} ${m.firstName}</option>`;
    }
}

function nav() {
    document.getElementById('nav').innerHTML = `
        <a href="courses.html">Kurse buchen</a>
        <a href="index.html">Meine Buchungen</a>
        <a href="membership.html">Mitgliedschaften</a>
        <a href="checkin.html">Empfang</a>
        <a href="equipment.html">Geraete</a>
        <a href="stats.html">Statistik</a>`;
}
