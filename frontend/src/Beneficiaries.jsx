import { useState } from 'react';
import { beneficiaryName } from './format.js';

export function Beneficiaries({ beneficiaries, loading, saving, onCreate }) {
  const [formOpen, setFormOpen] = useState(false);

  async function submit(event) {
    event.preventDefault();
    const values = new FormData(event.currentTarget);
    const saved = await onCreate({
      nom: values.get('nom').trim(),
      prenom: values.get('prenom').trim(),
      rib: values.get('rib').trim(),
      type: values.get('type'),
    });
    if (saved) setFormOpen(false);
  }

  return (
    <section>
      <div className="toolbar">
        <button className="button primary" disabled={saving} aria-expanded={formOpen}
          onClick={() => setFormOpen(!formOpen)}>
          {formOpen ? 'Fermer le formulaire' : 'Nouveau bénéficiaire'}
        </button>
      </div>

      {formOpen && (
        <form className="entry-form" onSubmit={submit}>
          <label>Nom<input name="nom" required /></label>
          <label>Prénom<input name="prenom" required /></label>
          <label>RIB<input name="rib" required inputMode="numeric" pattern="[0-9]{24}" placeholder="24 chiffres" /></label>
          <label>Type<select name="type"><option value="PHYSIQUE">Personne physique</option><option value="MORALE">Personne morale</option></select></label>
          <button type="submit" className="button primary" disabled={saving}>
            {saving ? 'Enregistrement…' : 'Enregistrer'}
          </button>
        </form>
      )}

      <div className="table-scroll">
        <table>
          <thead><tr><th>Bénéficiaire</th><th>RIB</th><th>Type</th></tr></thead>
          <tbody>
            {beneficiaries.map((entry) => (
              <tr key={entry.id}>
                <td><strong>{beneficiaryName(entry)}</strong></td>
                <td className="number">{entry.rib.replace(/(.{4})(?=.)/g, '$1 ')}</td>
                <td>{entry.type === 'MORALE' ? 'Personne morale' : 'Personne physique'}</td>
              </tr>
            ))}
            {!beneficiaries.length && <tr><td colSpan="3" className="empty">{loading ? 'Chargement…' : 'Aucun bénéficiaire enregistré.'}</td></tr>}
          </tbody>
        </table>
      </div>
    </section>
  );
}
