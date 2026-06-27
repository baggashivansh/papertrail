const $ = (sel) => document.querySelector(sel);

const workplaceSelect = $('#workplace');
const entryContent = $('#entry-content');
const entryDate = $('#entry-date');
const logBtn = $('#log-btn');
const logStatus = $('#log-status');
const chatMessages = $('#chat-messages');
const chatInput = $('#chat-input');
const chatBtn = $('#chat-btn');
const entriesList = $('#entries-list');
const refreshEntries = $('#refresh-entries');
const addWorkplaceBtn = $('#add-workplace-btn');
const workplaceDialog = $('#workplace-dialog');
const workplaceForm = $('#workplace-form');
const workplaceName = $('#workplace-name');
const cancelWorkplace = $('#cancel-workplace');
const forgetWorkplaceBtn = $('#forget-workplace-btn');
const forgetAllBtn = $('#forget-all-btn');

entryDate.valueAsDate = new Date();

async function api(path, options = {}) {
    const res = await fetch(path, {
        headers: { 'Content-Type': 'application/json' },
        ...options,
    });
    const data = await res.json();
    if (!res.ok || data.success === false) {
        throw new Error(data.message || 'Request failed');
    }
    return data.data;
}

function getWorkplaceId() {
    return workplaceSelect.value;
}

function setStatus(msg, isError = false) {
    logStatus.textContent = msg;
    logStatus.className = 'status' + (isError ? ' error' : '');
}

async function loadWorkplaces() {
    const workplaces = await api('/api/workplaces');
    workplaceSelect.innerHTML = '';

    if (!workplaces.length) {
        const opt = document.createElement('option');
        opt.value = '';
        opt.textContent = 'No workplaces yet';
        workplaceSelect.appendChild(opt);
        return;
    }

    workplaces.forEach((w) => {
        const opt = document.createElement('option');
        opt.value = w.name || w.id;
        opt.textContent = w.name;
        opt.dataset.id = w.id;
        workplaceSelect.appendChild(opt);
    });

    await loadEntries();
}

async function loadEntries() {
    const workplaceId = getWorkplaceId();
    if (!workplaceId) {
        entriesList.innerHTML = '<li class="empty">Create a workplace to start logging.</li>';
        return;
    }

    try {
        const entries = await api(`/api/entries?workplaceId=${encodeURIComponent(workplaceId)}`);
        entriesList.innerHTML = '';

        if (!entries.length) {
            entriesList.innerHTML = '<li class="empty">No memories yet. Log your first entry above.</li>';
            return;
        }

        entries.forEach((e, i) => {
            const li = document.createElement('li');
            li.textContent = e.text || `Entry ${i + 1}`;
            entriesList.appendChild(li);
        });
    } catch {
        entriesList.innerHTML = '<li class="empty">Could not load entries. Log something new to get started.</li>';
    }
}

function addChatMessage(text, role) {
    const div = document.createElement('div');
    div.className = `message ${role}`;
    const p = document.createElement('p');
    p.textContent = text;
    div.appendChild(p);
    chatMessages.appendChild(div);
    chatMessages.scrollTop = chatMessages.scrollHeight;
}

logBtn.addEventListener('click', async () => {
    const workplaceId = getWorkplaceId();
    const content = entryContent.value.trim();

    if (!workplaceId) {
        setStatus('Create a workplace first.', true);
        return;
    }
    if (!content) {
        setStatus('Write something to log.', true);
        return;
    }

    logBtn.classList.add('loading');
    try {
        await api('/api/entries', {
            method: 'POST',
            body: JSON.stringify({
                workplaceId,
                content,
                occurredAt: entryDate.value || null,
            }),
        });
        entryContent.value = '';
        setStatus('Entry logged to memory.');
        await loadEntries();
    } catch (err) {
        setStatus(err.message, true);
    } finally {
        logBtn.classList.remove('loading');
    }
});

chatBtn.addEventListener('click', async () => {
    const workplaceId = getWorkplaceId();
    const message = chatInput.value.trim();

    if (!workplaceId || !message) return;

    addChatMessage(message, 'user');
    chatInput.value = '';
    chatBtn.classList.add('loading');

    try {
        const result = await api('/api/chat', {
            method: 'POST',
            body: JSON.stringify({ workplaceId, message }),
        });
        addChatMessage(result.answer, 'assistant');
    } catch (err) {
        addChatMessage('Sorry, I could not recall that. ' + err.message, 'assistant');
    } finally {
        chatBtn.classList.remove('loading');
    }
});

chatInput.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') chatBtn.click();
});

refreshEntries.addEventListener('click', loadEntries);
workplaceSelect.addEventListener('change', loadEntries);

addWorkplaceBtn.addEventListener('click', () => {
    workplaceName.value = '';
    workplaceDialog.showModal();
});

cancelWorkplace.addEventListener('click', () => workplaceDialog.close());

workplaceForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const name = workplaceName.value.trim();
    if (!name) return;

    try {
        await api('/api/workplaces', {
            method: 'POST',
            body: JSON.stringify({ name }),
        });
        workplaceDialog.close();
        await loadWorkplaces();
        workplaceSelect.value = `workplace_${name.toLowerCase().replace(/[^a-z0-9]+/g, '_').replace(/^_|_$/g, '')}`;
        setStatus(`Workplace "${name}" created.`);
    } catch (err) {
        setStatus(err.message, true);
    }
});

forgetWorkplaceBtn.addEventListener('click', async () => {
    const workplaceId = getWorkplaceId();
    if (!workplaceId) return;

    if (!confirm('Delete all memories for this workplace? This cannot be undone.')) return;

    try {
        const selected = workplaceSelect.selectedOptions[0];
        const id = selected.dataset.id || workplaceId;
        await api(`/api/workplaces/${encodeURIComponent(id)}`, { method: 'DELETE' });
        setStatus('Workplace memory deleted.');
        await loadWorkplaces();
    } catch (err) {
        setStatus(err.message, true);
    }
});

forgetAllBtn.addEventListener('click', async () => {
    if (!confirm('Delete ALL your PaperTrail data? This cannot be undone.')) return;

    try {
        await api('/api/account', { method: 'DELETE' });
        setStatus('All data deleted.');
        await loadWorkplaces();
        chatMessages.innerHTML = '<div class="message assistant"><p>All memories cleared. Start fresh whenever you are ready.</p></div>';
    } catch (err) {
        setStatus(err.message, true);
    }
});

loadWorkplaces().catch(() => {
    setStatus('Could not connect to the server.', true);
});
