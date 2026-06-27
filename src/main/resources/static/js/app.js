const $ = (sel) => document.querySelector(sel);
const $$ = (sel) => document.querySelectorAll(sel);

const SECTIONS = {
    log: { label: 'Quick Log', title: 'Record what happened' },
    chat: { label: 'Memory Chat', title: 'Ask about your memories' },
    timeline: { label: 'Timeline', title: 'Your memory log' },
};

const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

const workplaceSelect = $('#workplace');
const entryContent = $('#entry-content');
const entryDate = $('#entry-date');
const logBtn = $('#log-btn');
const chatMessages = $('#chat-messages');
const chatInput = $('#chat-input');
const chatBtn = $('#chat-btn');
const entriesList = $('#entries-list');
const entryCount = $('#entry-count');
const refreshEntries = $('#refresh-entries');
const addWorkplaceBtn = $('#add-workplace-btn');
const workplaceDialog = $('#workplace-dialog');
const workplaceForm = $('#workplace-form');
const workplaceName = $('#workplace-name');
const cancelWorkplace = $('#cancel-workplace');
const forgetWorkplaceBtn = $('#forget-workplace-btn');
const forgetAllBtn = $('#forget-all-btn');
const toast = $('#toast');
const activeSectionLabel = $('#active-section-label');
const activeSectionTitle = $('#active-section-title');

let toastTimer;

if (entryDate) entryDate.valueAsDate = new Date();

async function api(path, options = {}) {
    const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
    const res = await fetch(path, { ...options, headers });
    const data = await res.json();

    if (!res.ok || data.success === false) {
        throw new Error(data.message || 'Request failed');
    }
    return data.data;
}

function getWorkplaceId() {
    const selected = workplaceSelect.selectedOptions[0];
    if (!selected || !selected.value) return '';
    return selected.dataset.name || selected.value;
}

function showToast(msg, isError = false) {
    clearTimeout(toastTimer);
    toast.textContent = msg;
    toast.className = 'toast visible' + (isError ? ' error' : '');
    toastTimer = setTimeout(() => toast.classList.remove('visible'), 3200);
}

function switchSection(name) {
    $$('.nav-item, .mobile-nav-item[data-section]').forEach((btn) => {
        btn.classList.toggle('active', btn.dataset.section === name);
    });
    $$('.section').forEach((sec) => {
        const isActive = sec.id === `section-${name}`;
        sec.classList.toggle('active', isActive);
        if (isActive) {
            sec.removeAttribute('hidden');
        } else {
            sec.setAttribute('hidden', '');
        }
    });
    const meta = SECTIONS[name];
    activeSectionLabel.textContent = meta.label;
    activeSectionTitle.textContent = meta.title;
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function parseEntry(raw) {
    const text = raw.text || '';
    const isSystem = text.startsWith('Workplace memory initialized');
    const isCorrection = text.startsWith('[correction]');

    let content = text;
    let dateStr = null;

    const dateMatch = text.match(/\(occurred:\s*(\d{4}-\d{2}-\d{2})\)/);
    if (dateMatch) {
        dateStr = dateMatch[1];
        content = text.replace(/\s*\(occurred:\s*\d{4}-\d{2}-\d{2}\)/, '').trim();
    }

    if (isCorrection) content = content.replace('[correction]', '').trim();

    return { content, dateStr, isSystem, isCorrection, raw: text };
}

function formatDateBadge(dateStr) {
    if (!dateStr) {
        const now = new Date();
        return { month: MONTHS[now.getMonth()], day: '—' };
    }
    const [, m, d] = dateStr.split('-').map(Number);
    return { month: MONTHS[m - 1], day: String(d) };
}

function renderEntryCard(entry) {
    const parsed = parseEntry(entry);
    if (parsed.isSystem) return null;

    const badge = formatDateBadge(parsed.dateStr);
    const card = document.createElement('article');
    card.className = 'entry-card' + (parsed.isCorrection ? ' correction' : '');
    card.innerHTML = `
        <div class="entry-date-badge">
            <span class="month">${badge.month}</span>
            <span class="day">${badge.day}</span>
        </div>
        <div class="entry-body">
            <div class="entry-meta">
                <span class="entry-type">${parsed.isCorrection ? 'Correction' : 'Memory'}</span>
                ${parsed.dateStr ? `<span class="entry-time">${parsed.dateStr}</span>` : ''}
            </div>
            <p class="entry-text">${escapeHtml(parsed.content)}</p>
        </div>
    `;
    return card;
}

function escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}

function renderTimelineEmpty(message, sub) {
    entriesList.innerHTML = `
        <div class="timeline-empty">
            <div class="timeline-empty-icon" aria-hidden="true">
                <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/></svg>
            </div>
            <h3>${message}</h3>
            <p>${sub}</p>
        </div>
    `;
    entryCount.textContent = '0 memories';
}

async function loadWorkplaces() {
    const workplaces = await api('/api/workplaces');
    workplaceSelect.innerHTML = '';

    if (!workplaces.length) {
        const opt = document.createElement('option');
        opt.value = '';
        opt.textContent = 'No workplaces yet';
        workplaceSelect.appendChild(opt);
        renderTimelineEmpty('No workplace selected', 'Create one to start building your memory log.');
        return;
    }

    workplaces.forEach((w) => {
        const opt = document.createElement('option');
        opt.value = w.id;
        opt.dataset.id = w.id;
        opt.dataset.name = w.datasetName || w.name;
        opt.textContent = capitalize(w.name);
        workplaceSelect.appendChild(opt);
    });

    await loadEntries();
}

function capitalize(str) {
    if (!str) return '';
    return str.charAt(0).toUpperCase() + str.slice(1);
}

async function loadEntries() {
    const workplaceId = getWorkplaceId();
    if (!workplaceId) {
        renderTimelineEmpty('No workplace selected', 'Create one to start building your memory log.');
        return;
    }

    try {
        const entries = await api(`/api/entries?workplaceId=${encodeURIComponent(workplaceId)}`);
        const cards = entries.map(renderEntryCard).filter(Boolean);

        entriesList.innerHTML = '';
        entryCount.textContent = `${cards.length} ${cards.length === 1 ? 'memory' : 'memories'}`;

        if (!cards.length) {
            renderTimelineEmpty('No memories yet', 'Go to Quick Log and record your first entry.');
            return;
        }

        cards.reverse().forEach((card) => entriesList.appendChild(card));
    } catch {
        renderTimelineEmpty('Could not load memories', 'Try logging a new entry or refreshing.');
    }
}

function clearChatEmpty() {
    const empty = chatMessages.querySelector('.chat-empty');
    if (empty) empty.remove();
}

function addChatMessage(text, role) {
    clearChatEmpty();
    const wrap = document.createElement('div');
    wrap.className = `message ${role}`;
    wrap.innerHTML = `
        <div class="message-label">${role === 'user' ? 'You' : 'PaperTrail'}</div>
        <div class="message-bubble">${escapeHtml(text)}</div>
    `;
    chatMessages.appendChild(wrap);
    chatMessages.scrollTop = chatMessages.scrollHeight;
}

function resetChat() {
    chatMessages.innerHTML = `
        <div class="chat-empty">
            <div class="chat-empty-icon" aria-hidden="true">
                <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
            </div>
            <h3>Ask about your memories</h3>
            <p>People, patterns, timelines — recall anything you've logged.</p>
        </div>
    `;
}

async function initApp() {
    await loadWorkplaces();
}

$$('.nav-item, .mobile-nav-item[data-section]').forEach((btn) => {
    btn.addEventListener('click', () => switchSection(btn.dataset.section));
});

const privacyDialog = $('#privacy-dialog');
const mobilePrivacyBtn = $('#mobile-privacy-btn');
const closePrivacy = $('#close-privacy');
const forgetWorkplaceMobile = $('#forget-workplace-mobile');
const forgetAllMobile = $('#forget-all-mobile');

if (mobilePrivacyBtn) {
    mobilePrivacyBtn.addEventListener('click', () => privacyDialog.showModal());
}
if (closePrivacy) {
    closePrivacy.addEventListener('click', () => privacyDialog.close());
}
if (forgetWorkplaceMobile) {
    forgetWorkplaceMobile.addEventListener('click', async () => {
        privacyDialog.close();
        await handleForgetWorkplace();
    });
}
if (forgetAllMobile) {
    forgetAllMobile.addEventListener('click', async () => {
        privacyDialog.close();
        await handleForgetAll();
    });
}

logBtn.addEventListener('click', async () => {
    const workplaceId = getWorkplaceId();
    const content = entryContent.value.trim();

    if (!workplaceId) return showToast('Create a workplace first.', true);
    if (!content) return showToast('Write something to log.', true);

    logBtn.classList.add('loading');
    try {
        await api('/api/entries', {
            method: 'POST',
            body: JSON.stringify({ workplaceId, content, occurredAt: entryDate.value || null }),
        });
        entryContent.value = '';
        showToast('Saved to memory');
        await loadEntries();
        switchSection('timeline');
    } catch (err) {
        showToast(err.message, true);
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
        addChatMessage('I could not recall that right now. ' + err.message, 'assistant');
    } finally {
        chatBtn.classList.remove('loading');
    }
});

chatInput.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
        e.preventDefault();
        chatBtn.click();
    }
});

refreshEntries.addEventListener('click', loadEntries);
workplaceSelect.addEventListener('change', () => { loadEntries(); resetChat(); });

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
        const created = await api('/api/workplaces', {
            method: 'POST',
            body: JSON.stringify({ name }),
        });
        workplaceDialog.close();
        await loadWorkplaces();
        workplaceSelect.value = created.id;
        showToast(`"${name}" workspace created`);
    } catch (err) {
        showToast(err.message, true);
    }
});

forgetWorkplaceBtn.addEventListener('click', () => handleForgetWorkplace());
forgetAllBtn.addEventListener('click', () => handleForgetAll());

async function handleForgetWorkplace() {
    const workplaceId = getWorkplaceId();
    if (!workplaceId) return;
    if (!confirm('Delete all memories for this workplace? This cannot be undone.')) return;

    try {
        const selected = workplaceSelect.selectedOptions[0];
        const id = selected.dataset.id || workplaceId;
        await api(`/api/workplaces/${encodeURIComponent(id)}`, { method: 'DELETE' });
        showToast('Workplace memory deleted');
        await loadWorkplaces();
        resetChat();
    } catch (err) {
        showToast(err.message, true);
    }
}

async function handleForgetAll() {
    if (!confirm('Delete ALL your PaperTrail data? This cannot be undone.')) return;

    try {
        await api('/api/account', { method: 'DELETE' });
        showToast('All data deleted');
        await loadWorkplaces();
        resetChat();
    } catch (err) {
        showToast(err.message, true);
    }
}

initApp().catch((err) => showToast(err.message || 'Failed to load app', true));
