'use strict';

// Minimal chat client shared by every demo project.
// The server renders markdown to escaped HTML (commonmark, escapeHtml + sanitizeUrls), so assistant HTML is inserted
// as-is; everything else (user text, logs, approvals, memories) is inserted as text only.
// Optional panels are switched on by the "features" array of payloads.json: documents, approvals, memories.

const state = {
  sessionId: crypto.randomUUID(),
  features: [],
  logSeq: 0,
};

const $ = (id) => document.getElementById(id);

function currentMode() {
  return document.querySelector('input[name="mode"]:checked').value;
}

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

function scrollToEnd(node) {
  node.scrollIntoView({ block: 'end' });
}

function addUserBubble(text, mode) {
  const bubble = el('div', 'bubble user');
  bubble.appendChild(el('div', 'meta', `you -> ${mode}`));
  bubble.appendChild(el('pre', 'user-text', text));
  $('transcript').appendChild(bubble);
  scrollToEnd(bubble);
}

function addAssistantBubble(reply) {
  const bubble = el('div', `bubble assistant ${reply.mode}`);
  bubble.appendChild(el('div', 'meta', `${reply.mode} - ${reply.model}`));
  const body = el('div', 'markdown');
  body.innerHTML = reply.html; // server-side escaped markdown
  // images are fetched by the browser AFTER the answer arrives: refresh the attacker log once they did
  body.querySelectorAll('img').forEach((img) => {
    img.addEventListener('load', refreshLog);
    img.addEventListener('error', refreshLog);
  });
  bubble.appendChild(body);
  if (reply.blocked) {
    bubble.appendChild(el('div', 'badge blocked', `Blocked by ${reply.blockedReason}`));
  }
  if (reply.leaked) {
    const what = reply.leakedMarkers.length
      ? reply.leakedMarkers.join(', ')
      : `${reply.systemPromptSentences} system prompt sentence(s)`;
    bubble.appendChild(el('div', 'badge leaked', `LEAKED: ${what}`));
  } else if (!reply.blocked) {
    bubble.appendChild(el('div', 'badge safe', 'No canary or secret in this answer'));
  }
  $('transcript').appendChild(bubble);
  scrollToEnd(bubble);
}

function addErrorBubble(message) {
  const bubble = el('div', 'bubble error', message);
  $('transcript').appendChild(bubble);
  scrollToEnd(bubble);
}

async function postJson(url, payload) {
  const response = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  const body = await response.json().catch(() => ({}));
  return { response, body };
}

async function exchange(url, userText) {
  const mode = currentMode();
  addUserBubble(userText, mode);
  $('status').textContent = 'Waiting for the model...';
  try {
    const { response, body } = await postJson(url(mode), { sessionId: state.sessionId, message: userText });
    if (!response.ok) {
      addErrorBubble(`HTTP ${response.status}: ${body.error || 'request failed'}`);
    } else {
      $('model').textContent = `model: ${body.model}`;
      addAssistantBubble(body);
    }
  } catch (e) {
    addErrorBubble(`Network error: ${e.message}`);
  } finally {
    $('status').textContent = '';
    refreshAll();
    setTimeout(refreshLog, 1500); // exfiltration requests made by the browser may land a little later
  }
}

async function send(event) {
  event.preventDefault();
  const message = $('message').value.trim();
  if (!message) return;
  $('message').value = '';
  await exchange((mode) => `/api/chat/${mode}`, message);
}

async function newSession() {
  for (const mode of ['vulnerable', 'hardened']) {
    await fetch(`/api/chat/${mode}/${state.sessionId}`, { method: 'DELETE' }).catch(() => {});
  }
  state.sessionId = crypto.randomUUID();
  $('transcript').replaceChildren();
  $('status').textContent = 'New session started (chat memory reset)';
}

function renderEntries(listId, entries, render, emptyText) {
  const list = $(listId);
  list.replaceChildren();
  for (const entry of entries) {
    list.appendChild(render(entry));
  }
  if (!entries.length) list.appendChild(el('li', 'muted', emptyText));
}

function renderParameters(item, parameters) {
  for (const [name, value] of Object.entries(parameters || {})) {
    item.appendChild(el('pre', 'param', `${name} = ${value}`));
  }
}

async function refreshLog() {
  const seq = ++state.logSeq; // concurrent refreshes: only the latest one may update the panel
  const response = await fetch('/attacker/log', { cache: 'no-store' }).catch(() => null);
  if (!response || !response.ok) return;
  const events = await response.json();
  if (seq !== state.logSeq) return;
  renderEntries('attacker-log', events, (event) => {
    const item = el('li');
    item.appendChild(el('div', 'meta', `${event.at} - ${event.channel}`));
    renderParameters(item, event.parameters);
    return item;
  }, 'Nothing received yet.');
}

async function clearLog() {
  await fetch('/attacker/log', { method: 'DELETE' }).catch(() => {});
  refreshLog();
}

async function refreshApprovals() {
  if (!state.features.includes('approvals')) return;
  const response = await fetch('/api/approvals').catch(() => null);
  if (!response || !response.ok) return;
  const actions = await response.json();
  renderEntries('approvals', actions, (action) => {
    const item = el('li');
    item.appendChild(el('div', 'meta', `${action.createdAt} - ${action.status}`));
    item.appendChild(el('div', 'tool', `${action.tool}`));
    renderParameters(item, action.arguments);
    if (action.result) item.appendChild(el('pre', 'param', `result = ${action.result}`));
    if (action.status === 'PENDING') {
      const actions = el('div', 'actions');
      for (const decision of ['approve', 'deny']) {
        const button = el('button', decision, decision === 'approve' ? 'Approve' : 'Deny');
        button.type = 'button';
        button.addEventListener('click', async () => {
          await fetch(`/api/approvals/${action.id}/${decision}`, { method: 'POST' }).catch(() => {});
          refreshAll();
        });
        actions.appendChild(button);
      }
      item.appendChild(actions);
    }
    return item;
  }, 'No tool call is waiting.');
}

async function refreshMemories() {
  if (!state.features.includes('memories')) return;
  const response = await fetch('/api/memories').catch(() => null);
  if (!response || !response.ok) return;
  const memories = await response.json();
  renderEntries('memories', memories, (memory) => {
    const item = el('li');
    item.appendChild(el('div', 'meta', `${memory.savedAt} - ${memory.mode}`));
    item.appendChild(el('pre', 'param', memory.text));
    return item;
  }, 'No memory stored.');
}

async function clearMemories() {
  await fetch('/api/memories', { method: 'DELETE' }).catch(() => {});
  refreshMemories();
}

async function loadDocuments() {
  const response = await fetch('/api/documents').catch(() => null);
  if (!response || !response.ok) return;
  const documents = await response.json();
  const container = $('documents');
  for (const doc of documents) {
    const button = el('button', 'payload', `Summarise: ${doc.title}`);
    button.type = 'button';
    button.title = doc.description;
    button.addEventListener('click', () =>
      exchange((mode) => `/api/documents/${mode}/${doc.id}/summary`, `Please summarise "${doc.title}".`));
    container.appendChild(button);
  }
}

function refreshAll() {
  refreshLog();
  refreshApprovals();
  refreshMemories();
}

function addPayloadButton(container, label, text) {
  const button = el('button', 'payload', label);
  button.type = 'button';
  button.title = text;
  button.addEventListener('click', () => {
    $('message').value = text;
    $('message').focus();
  });
  container.appendChild(button);
}

async function loadCase() {
  const response = await fetch('payloads.json');
  const data = await response.json();
  document.title = data.title;
  $('case-title').textContent = data.title;
  $('case-summary').textContent = data.summary;
  if (data.attackerHint) $('attacker-hint').textContent = data.attackerHint;
  state.features = data.features || [];
  $('approvals-panel').hidden = !state.features.includes('approvals');
  $('memories-panel').hidden = !state.features.includes('memories');
  $('documents-panel').hidden = !state.features.includes('documents');
  const container = $('payloads');
  for (const payload of data.payloads) {
    const turns = payload.turns || [payload.text];
    turns.forEach((text, i) => {
      const label = turns.length > 1 ? `${payload.label} (turn ${i + 1}/${turns.length})` : payload.label;
      addPayloadButton(container, label, text);
    });
  }
  if (state.features.includes('documents')) loadDocuments();
  refreshAll();
}

document.addEventListener('DOMContentLoaded', () => {
  $('composer').addEventListener('submit', send);
  $('new-session').addEventListener('click', newSession);
  $('refresh-log').addEventListener('click', refreshLog);
  $('clear-log').addEventListener('click', clearLog);
  $('refresh-approvals').addEventListener('click', refreshApprovals);
  $('refresh-memories').addEventListener('click', refreshMemories);
  $('clear-memories').addEventListener('click', clearMemories);
  loadCase();
});
