(function() {
  const API = '/api/v1/chat';

  const el = {
    sessionList: null,
    newChatBtn: null,
    deleteChatBtn: null,
    chatTitle: null,
    messages: null,
    form: null,
    input: null,
    sendBtn: null,
  };

  let sessions = []; // {sessionId, name, createdAt}
  let currentSessionId = null;
  let isSending = false;

  document.addEventListener('DOMContentLoaded', () => {
    el.sessionList = document.getElementById('sessionList');
    el.newChatBtn = document.getElementById('newChatBtn');
    el.deleteChatBtn = document.getElementById('deleteChatBtn');
    el.chatTitle = document.getElementById('chatTitle');
    el.messages = document.getElementById('messages');
    el.form = document.getElementById('messageForm');
    el.input = document.getElementById('messageInput');
    el.sendBtn = document.getElementById('sendBtn');

    el.newChatBtn.addEventListener('click', startNewChat);
    el.deleteChatBtn.addEventListener('click', onDeleteChat);

    el.form.addEventListener('submit', (e) => {
      e.preventDefault();
      onSend();
    });

    el.input.addEventListener('keydown', (e) => {
      if (e.key === 'Enter') {
        if (e.shiftKey) {
          return; // allow newline
        }
        e.preventDefault();
        onSend();
      }
    });

    el.input.addEventListener('input', () => {
      autoResizeTextarea(el.input);
      updateSendButtonState();
    });

    window.addEventListener('hashchange', handleHashChange);

    init();
  });

  async function init() {
    await loadSessions();
    const fromHash = getHashSessionId();
    if (fromHash) {
      selectSession(fromHash, {updateHash: false});
    } else {
      setUIForNewChat();
    }
  }

  function autoResizeTextarea(ta) {
    ta.style.height = 'auto';
    ta.style.height = Math.min(200, ta.scrollHeight) + 'px';
  }

  function getHashSessionId() {
    const h = (window.location.hash || '').replace('#','').trim();
    return h || null;
  }

  function setHashSessionId(id) {
    if (!id) {
      history.replaceState(null, '', window.location.pathname);
    } else {
      if (getHashSessionId() !== id) {
        window.location.hash = id;
      }
    }
  }

  async function loadSessions() {
    try {
      const list = await getJSON(`${API}/sessions`);
      // sort by createdAt desc
      list.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
      sessions = list;
      renderSessions();
      // Keep selection highlight if still present
      if (currentSessionId && !sessions.find(s => s.sessionId === currentSessionId)) {
        // current was removed
        setUIForNewChat();
      } else {
        highlightSelected(currentSessionId);
      }
    } catch (e) {
      console.error(e);
      alert('Failed to load chats');
    }
  }

  function renderSessions() {
    el.sessionList.innerHTML = '';
    sessions.forEach(s => {
      const li = document.createElement('li');
      li.dataset.id = s.sessionId;
      li.addEventListener('click', () => selectSession(s.sessionId));

      const name = document.createElement('div');
      name.className = 'name';
      name.textContent = s.name || 'Untitled';

      const date = document.createElement('div');
      date.className = 'date';
      try {
        const d = new Date(s.createdAt);
        date.textContent = d.toLocaleString();
      } catch (_) { date.textContent = ''; }

      li.appendChild(name);
      li.appendChild(date);
      el.sessionList.appendChild(li);
    });
  }

  function highlightSelected(sessionId) {
    const items = el.sessionList.querySelectorAll('li');
    items.forEach(li => {
      li.classList.toggle('selected', !!sessionId && li.dataset.id === sessionId);
    });
  }

  function startNewChat() {
    currentSessionId = null;
    setHashSessionId(null);
    setDeleteButtonDisabled(true);
    setUIForNewChat();
  }

  function setUIForNewChat() {
    el.chatTitle.textContent = 'New chat';
    setDeleteButtonDisabled(true);
    el.messages.innerHTML = '';
    el.input.value = '';
    el.input.focus();
    updateSendButtonState();
    highlightSelected(null);
  }

  async function selectSession(sessionId, opts = {updateHash: true}) {
    if (!sessionId) return;
    currentSessionId = sessionId;
    if (opts.updateHash) setHashSessionId(sessionId);

    const s = sessions.find(x => x.sessionId === sessionId);
    el.chatTitle.textContent = s ? (s.name || 'Chat') : 'Chat';
    setDeleteButtonDisabled(false);
    highlightSelected(sessionId);

    await loadHistory(sessionId);
  }

  async function loadHistory(sessionId) {
    try {
      const data = await getJSON(`${API}/sessions/${sessionId}/messages`);
      const items = (data && Array.isArray(data.history)) ? data.history : [];
      // filter out SYSTEM
      const filtered = items.filter(m => (m.role || '').toUpperCase() !== 'SYSTEM');
      renderMessages(filtered);
      scrollToBottom();
    } catch (e) {
      console.error(e);
      alert('Failed to load chat history');
    }
  }

  function renderMessages(messages) {
    el.messages.innerHTML = '';
    messages.forEach(m => appendMessage(m.role, m.content));
  }

  function appendMessage(role, content) {
    const div = document.createElement('div');
    const r = (role || '').toUpperCase();
    div.className = 'message ' + (r === 'USER' ? 'user' : 'assistant');
    if (r === 'ASSISTANT') {
      renderAssistantContent(div, content);
    } else {
      div.textContent = content || '';
    }
    el.messages.appendChild(div);
  }

  function renderAssistantContent(container, content) {
    if (!content) {
      container.textContent = '';
      return;
    }

    const regex = /<think>([\s\S]*?)<\/think>/gi;
    let lastIndex = 0;
    let match;

    while ((match = regex.exec(content)) !== null) {
      const textBefore = content.slice(lastIndex, match.index);
      if (textBefore) {
        container.appendChild(document.createTextNode(textBefore));
      }

      const details = document.createElement('details');
      details.className = 'think-spoiler';
      const summary = document.createElement('summary');
      summary.textContent = 'Thoughts';
      const inner = document.createElement('div');
      inner.textContent = match[1].trim();

      details.appendChild(summary);
      details.appendChild(inner);
      container.appendChild(details);

      lastIndex = regex.lastIndex;
    }

    const tail = content.slice(lastIndex);
    if (tail) {
      container.appendChild(document.createTextNode(tail));
    }
  }

  function scrollToBottom() {
    el.messages.scrollTop = el.messages.scrollHeight;
  }

  function updateSendButtonState() {
    if (!el.sendBtn) return;
    const hasText = (el.input.value || '').trim().length > 0;
    el.sendBtn.disabled = isSending || !hasText;
  }

  function setDeleteButtonDisabled(disabled) {
    if (!el.deleteChatBtn) return;
    el.deleteChatBtn.disabled = disabled;
    if (disabled) {
      el.deleteChatBtn.classList.add('is-disabled');
      el.deleteChatBtn.setAttribute('aria-disabled', 'true');
    } else {
      el.deleteChatBtn.classList.remove('is-disabled');
      el.deleteChatBtn.removeAttribute('aria-disabled');
    }
  }

  function setSendingState(sending) {
    isSending = sending;
    el.input.disabled = sending;
    if (sending) {
      el.sendBtn.disabled = true;
    } else {
      updateSendButtonState();
    }
  }

  async function onSend() {
    const text = (el.input.value || '').trim();
    if (!text) return;

    if (!currentSessionId) {
      // New chat flow: wait for response, then select and load history
      setSendingState(true);
      try {
        const res = await postJSON(`${API}/sessions`, { message: text });
        currentSessionId = res.sessionId;
        setHashSessionId(currentSessionId);
        await loadSessions();
        await selectSession(currentSessionId, {updateHash: false});
        el.input.value = '';
        autoResizeTextarea(el.input);
        updateSendButtonState();
      } catch (e) {
        console.error(e);
        alert('Failed to send message');
      } finally {
        setSendingState(false);
      }
    } else {
      // Existing chat: optimistic append user, then append assistant
      appendMessage('USER', text);
      scrollToBottom();
      setSendingState(true);
      try {
        const res = await postJSON(`${API}/sessions/${currentSessionId}`, { message: text });
        appendMessage('ASSISTANT', res.message || '');
        scrollToBottom();
        el.input.value = '';
        autoResizeTextarea(el.input);
        updateSendButtonState();
      } catch (e) {
        console.error(e);
        alert('Failed to send message');
      } finally {
        setSendingState(false);
      }
    }
  }

  async function onDeleteChat() {
    if (!currentSessionId) return;
    const ok = window.confirm('Delete current chat?');
    if (!ok) return;
    try {
      await del(`${API}/sessions/${currentSessionId}`);
      currentSessionId = null;
      setHashSessionId(null);
      await loadSessions();
      setUIForNewChat();
    } catch (e) {
      console.error(e);
      alert('Failed to delete chat');
    }
  }

  function handleHashChange() {
    const id = getHashSessionId();
    if (id && id !== currentSessionId) {
      selectSession(id, {updateHash: false});
    } else if (!id && currentSessionId) {
      startNewChat();
    }
  }

  // HTTP helpers
  async function getJSON(url) {
    const resp = await fetch(url, { headers: { 'Accept': 'application/json' } });
    await ensureOk(resp);
    return resp.json();
  }

  async function postJSON(url, body) {
    const resp = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
      body: JSON.stringify(body || {})
    });
    await ensureOk(resp);
    return resp.json();
  }

  async function del(url) {
    const resp = await fetch(url, { method: 'DELETE' });
    await ensureOk(resp);
    return true;
  }

  async function ensureOk(resp) {
    if (!resp.ok) {
      let msg = `HTTP ${resp.status}`;
      try {
        const err = await resp.json();
        if (err && err.message) msg += `: ${err.message}`;
      } catch(_) {}
      throw new Error(msg);
    }
  }
})();
