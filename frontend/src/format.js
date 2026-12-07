export const transferStatuses = {
  PENDING: 'En attente',
  EXECUTED: 'Exécuté',
  REJECTED: 'Rejeté',
  CANCELED: 'Annulé',
};

export function beneficiaryName(beneficiary) {
  if (!beneficiary) return 'Bénéficiaire indisponible';
  return beneficiary.type === 'MORALE'
    ? `${beneficiary.nom} ${beneficiary.prenom}`
    : `${beneficiary.prenom} ${beneficiary.nom}`;
}

const currency = new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD' });
const calendar = new Intl.DateTimeFormat('fr-FR', {
  day: 'numeric', month: 'short', year: 'numeric', timeZone: 'Africa/Casablanca',
});

export const formatAmount = (amount) => currency.format(amount);
export const formatDate = (date) => calendar.format(new Date(date));
