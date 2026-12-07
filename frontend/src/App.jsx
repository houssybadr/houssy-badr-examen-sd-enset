import { useEffect, useState } from 'react';
import { request, waitForProjection } from './api.js';
import { Beneficiaries } from './Beneficiaries.jsx';
import { Transfers } from './Transfers.jsx';
import { Assistant } from './Assistant.jsx';

const sections = {
  transfers: 'Virements',
  beneficiaries: 'Bénéficiaires',
  assistant: 'Assistant',
};

export default function App() {
  const [section, setSection] = useState('transfers');
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [transfers, setTransfers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');

  async function loadLists() {
    const [people, payments] = await Promise.all([
      request('/api/beneficiaries'), request('/api/transfers'),
    ]);
    setBeneficiaries(people);
    setTransfers(payments);
  }

  async function refresh() {
    setLoading(true);
    setError('');
    try {
      await loadLists();
    } catch (cause) {
      setError(cause.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { void refresh(); }, []);

  function openSection(nextSection) {
    setSection(nextSection);
    setNotice('');
    setError('');
  }

  async function save({ path, method = 'POST', body, projection, isReady = () => true, success }) {
    setSaving(true);
    setNotice('');
    setError('');

    try {
      const result = await request(path, { method, body });
      setNotice(success);
      try {
        const ready = await waitForProjection(projection(result), isReady);
        if (ready) await loadLists();
        else setNotice(`${success} Actualisez la liste dans quelques secondes.`);
      } catch {
        setNotice(`${success} Actualisez la liste pour voir le résultat.`);
      }
      return true;
    } catch (cause) {
      setError(cause.message);
      return false;
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <header className="topbar">
        <div className="topbar-content">
          <strong>Gestion bancaire</strong>
          <nav aria-label="Navigation principale">
            {Object.entries(sections).map(([key, label]) => (
              <button key={key} aria-current={section === key ? 'page' : undefined}
                onClick={() => openSection(key)}>
                {label}
              </button>
            ))}
          </nav>
        </div>
      </header>
      <main>
        <div className="page-heading">
          <h1>{sections[section]}</h1>
          {section !== 'assistant' && (
            <button className="button" disabled={loading || saving} onClick={refresh}>Actualiser</button>
          )}
        </div>

        {section !== 'assistant' && error && <p className="feedback error" role="alert">{error}</p>}
        {section !== 'assistant' && notice && <p className="feedback" role="status">{notice}</p>}

        {section === 'transfers' && (
          <Transfers transfers={transfers} beneficiaries={beneficiaries} loading={loading} saving={saving}
            onCreate={(body) => save({
              path: '/api/transfers', body, projection: ({ id }) => `/api/transfers/${id}`,
              success: 'Virement enregistré.',
            })}
            onStatus={(id, status) => save({
              path: `/api/transfers/${id}/status`, method: 'PATCH', body: { status },
              projection: () => `/api/transfers/${id}`,
              isReady: (transfer) => transfer.status === status,
              success: 'État du virement mis à jour.',
            })} />
        )}
        {section === 'beneficiaries' && (
          <Beneficiaries beneficiaries={beneficiaries} loading={loading} saving={saving}
            onCreate={(body) => save({
              path: '/api/beneficiaries', body, projection: ({ id }) => `/api/beneficiaries/${id}`,
              success: 'Bénéficiaire enregistré.',
            })} />
        )}
        <div hidden={section !== 'assistant'}><Assistant /></div>
      </main>
    </>
  );
}
