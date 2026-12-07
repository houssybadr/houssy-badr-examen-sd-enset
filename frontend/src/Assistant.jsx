import { useState } from 'react';
import { request } from './api.js';

function Answer({ text }) {
  const parts = text.replace(/^\s*[*-] /gm, '• ').split(/(\*\*[^*]+\*\*)/);
  return parts.map((part, index) => index % 2 ? <strong key={index}>{part.slice(2, -2)}</strong> : part);
}

export function Assistant() {
  const [question, setQuestion] = useState('');
  const [messages, setMessages] = useState([]);
  const [waiting, setWaiting] = useState(false);
  const [error, setError] = useState('');

  async function send(message) {
    const text = message.trim();
    if (!text || waiting) return;

    setWaiting(true);
    setError('');
    setQuestion('');
    setMessages((items) => [...items, { role: 'user', text }]);
    try {
      const result = await request('/api/chat', { method: 'POST', body: { message: text } });
      if (!result.answer) throw new Error('Réponse indisponible. Réessayez.');
      setMessages((items) => [...items, { role: 'assistant', text: result.answer }]);
    } catch (cause) {
      setQuestion(text);
      setError(cause.message);
    } finally {
      setWaiting(false);
    }
  }

  return (
    <section className="assistant" aria-label="Conversation">
      <div className="conversation" role="log" aria-label="Messages">
        {!messages.length && <p className="empty">Posez une question sur vos bénéficiaires ou vos virements.</p>}
        {messages.map((message, index) => (
          <article className="message" key={index}>
            <span className="message-author">{message.role === 'user' ? 'Vous' : 'Assistant'}</span>
            <div>{message.role === 'assistant' ? <Answer text={message.text} /> : message.text}</div>
          </article>
        ))}
        {waiting && <p className="chat-status" role="status">Consultation des données…</p>}
      </div>
      {error && <p className="feedback error" role="alert">{error}</p>}
      <form className="chat-form" onSubmit={(event) => { event.preventDefault(); void send(question); }}>
        <label className="visually-hidden" htmlFor="question">Votre question</label>
        <input id="question" value={question} onChange={(event) => setQuestion(event.target.value)} placeholder="Écrivez votre question…" />
        <button type="submit" className="button primary" disabled={waiting || !question.trim()}>Envoyer</button>
      </form>
    </section>
  );
}
