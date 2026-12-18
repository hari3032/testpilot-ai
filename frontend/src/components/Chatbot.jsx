import React, { useEffect, useRef, useState } from 'react';
import { api } from '../services/api.js';
import { localAiAnswer } from '../services/aiFallback.js';

// Quick-action buttons: label shown to the user + prompt sent to the assistant.
const QUICK_ACTIONS = [
  { label: 'Generate test scenarios', prompt: 'Generate test scenarios for login page' },
  { label: 'Bug life cycle', prompt: 'Explain bug life cycle' },
  { label: 'Severity help', prompt: 'How to choose severity?' },
  { label: 'Sprint risk', prompt: 'Explain sprint risk' },
  { label: 'Smoke vs sanity', prompt: 'Smoke vs sanity testing' },
  { label: 'Draft a bug report', prompt: 'Draft a bug report for search not working' }
];

// "Ask TestPilot AI" chatbot. Calls the Spring Boot /api/ai/chat endpoint
// (Spring AI when a key is configured, built-in fallback otherwise - the
// returned mode is labelled on each reply). If the backend is offline, the
// local built-in assistant answers.
export default function Chatbot({ demoMode }) {
  const [messages, setMessages] = useState([
    { from: 'bot', text: 'Hello! I am TestPilot AI, your QA assistant. Ask me to generate test cases, draft a bug report, or explain STLC / bug life cycle.' }
  ]);
  const [input, setInput] = useState('');
  const [busy, setBusy] = useState(false);
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, busy]);

  const send = async (text) => {
    const message = (text ?? input).trim();
    if (!message || busy) return;
    setMessages((m) => [...m, { from: 'user', text: message }]);
    setInput('');
    setBusy(true);
    try {
      if (demoMode) throw new Error('demo');
      const res = await api.chat(message);
      setMessages((m) => [...m, { from: 'bot', text: res.reply || res.message || '', mode: res.mode }]);
    } catch (e) {
      setMessages((m) => [...m, { from: 'bot', text: localAiAnswer(message), mode: 'built-in-fallback' }]);
    } finally {
      setBusy(false);
    }
  };

  const modeText = (mode) => {
    if (mode === 'spring-ai') return 'Answered by Spring AI (mode: spring-ai)';
    if (mode === 'built-in-fallback') return 'Built-in QA assistant (mode: built-in-fallback)';
    return 'Mode: ' + mode;
  };

  return (
    <section data-testid="chatbot-page">
      <h2>Ask TestPilot AI</h2>
      <p className="subtitle">AI chatbot for test scenarios, bug reports and QA concepts.
        {demoMode ? ' (Demo mode: built-in assistant)' : ' (Backend AI - mode shown on each reply)'}</p>

      <div className="quick-prompts" data-testid="chat-quick-actions">
        {QUICK_ACTIONS.map((q) => (
          <button key={q.label} className="chip"
                  data-testid={'quick-action-' + q.label.toLowerCase().replace(/[^a-z0-9]+/g, '-')}
                  onClick={() => send(q.prompt)}>
            {q.label}
          </button>
        ))}
      </div>

      <div className="chat-box" data-testid="chat-box">
        {messages.map((m, i) => (
          <div key={i} className={'chat-msg ' + m.from} data-testid={m.from === 'bot' ? 'bot-message' : 'user-message'}>
            <pre>{m.text}</pre>
            {m.mode && <span className="chat-mode">{modeText(m.mode)}</span>}
          </div>
        ))}
        {busy && <div className="chat-msg bot"><pre>Thinking...</pre></div>}
        <div ref={bottomRef} />
      </div>

      <form className="chat-input" onSubmit={(e) => { e.preventDefault(); send(); }}>
        <input data-testid="chat-input" placeholder="Ask about test cases, defects, STLC..."
               value={input} onChange={(e) => setInput(e.target.value)} />
        <button className="btn primary" data-testid="chat-send-btn" type="submit" disabled={busy}>Send</button>
      </form>
    </section>
  );
}
