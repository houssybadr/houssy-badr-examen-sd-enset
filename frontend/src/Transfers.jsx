import { useState } from 'react';
import { beneficiaryName, formatAmount, formatDate, transferStatuses } from './format.js';

export function Transfers({ transfers, beneficiaries, loading, saving, onCreate, onStatus }) {
  const [formOpen, setFormOpen] = useState(false);
  const byId = new Map(beneficiaries.map((beneficiary) => [beneficiary.id, beneficiary]));
  const availableRibs = [...new Set(transfers.map((transfer) => transfer.sourceRib))];

  async function submit(event) {
    event.preventDefault();
    const values = new FormData(event.currentTarget);
    const saved = await onCreate({
      beneficiaryId: values.get('beneficiaryId'),
      sourceRib: values.get('sourceRib').trim(),
      amount: Number(values.get('amount')),
      description: values.get('description').trim(),
      type: values.get('type'),
    });
    if (saved) setFormOpen(false);
  }

  return (
    <section>
      <div className="toolbar">
        <button className="button primary" disabled={saving || beneficiaries.length === 0} aria-expanded={formOpen}
          onClick={() => setFormOpen(!formOpen)}>
          {formOpen ? 'Fermer le formulaire' : 'Nouveau virement'}
        </button>
      </div>

      {formOpen && (
        <form className="entry-form" onSubmit={submit}>
          <label>Bénéficiaire
            <select name="beneficiaryId" required defaultValue="">
              <option value="" disabled>Sélectionner</option>
              {beneficiaries.map((entry) => <option value={entry.id} key={entry.id}>{beneficiaryName(entry)}</option>)}
            </select>
          </label>
          <label>RIB du compte débité
            <input name="sourceRib" required inputMode="numeric" pattern="[0-9]{24}" list="source-accounts" placeholder="24 chiffres" />
            <datalist id="source-accounts">{availableRibs.map((rib) => <option key={rib} value={rib} />)}</datalist>
          </label>
          <label>Montant (MAD)<input name="amount" type="number" min="100" step="any" required /></label>
          <label>Type<select name="type"><option value="NORMAL">Normal</option><option value="INSTANTANE">Instantané</option></select></label>
          <label className="wide">Description<input name="description" required /></label>
          <button type="submit" className="button primary" disabled={saving}>
            {saving ? 'Enregistrement…' : 'Enregistrer'}
          </button>
        </form>
      )}

      <div className="table-scroll">
        <table>
          <thead><tr><th>Bénéficiaire</th><th>Date</th><th>Montant</th><th>Type</th><th>État</th><th>Action</th></tr></thead>
          <tbody>
            {[...transfers].reverse().map((transfer) => (
              <tr key={transfer.id}>
                <td><strong>{beneficiaryName(byId.get(transfer.beneficiaryId))}</strong><span className="cell-note">{transfer.description}</span></td>
                <td>{formatDate(transfer.date)}</td>
                <td className="number">{formatAmount(transfer.amount)}</td>
                <td>{transfer.type === 'INSTANTANE' ? 'Instantané' : 'Normal'}</td>
                <td>{transferStatuses[transfer.status]}</td>
                <td>{transfer.status === 'PENDING' ? (
                  <select className="status-select" aria-label="Nouvel état du virement" disabled={saving}
                    value="" onChange={(event) => onStatus(transfer.id, event.target.value)}>
                    <option value="" disabled>Choisir</option>
                    <option value="EXECUTED">Exécuter</option><option value="REJECTED">Rejeter</option>
                    <option value="CANCELED">Annuler</option>
                  </select>
                ) : <span aria-label="État final">—</span>}</td>
              </tr>
            ))}
            {!transfers.length && <tr><td colSpan="6" className="empty">{loading ? 'Chargement…' : 'Aucun virement enregistré.'}</td></tr>}
          </tbody>
        </table>
      </div>
    </section>
  );
}
