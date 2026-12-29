// Bright Ideas — Utilitaire front-end (exportCsv) (formatage, validation, helpers).
import { categoryLabel } from '../config/categories';

// Gestionnaire cell.
const cell = (value) => {
  let text = String(value ?? '');
  // A leading = + - @ would be run as a formula by spreadsheet programs.
  if (/^[=+\-@]/.test(text) && Number.isNaN(Number(text))) text = `'${text}`;
  return /[",\n]/.test(text) ? `"${text.replaceAll('"', '""')}"` : text;
};

/** The dashboard numbers as CSV text (three small tables separated by blank lines). */
export function overviewToCsv(overview, rangeLabel) {
  const { kpis, velocity, categories, gifts } = overview;
  const rows = [
    ['Staff dashboard', rangeLabel, `Generated ${overview.generatedAt}`],
    [],
    ['Indicator', 'Value'],
    ['Total ideas', kpis.totalIdeas],
    ['Active members', kpis.activeMembers],
    ['Open reports', kpis.openReports],
    ['Reports needing attention', kpis.reportsNeedingAttention],
    [],
    ['Period', 'Submitted', 'Published'],
    ...velocity.labels.map((label, index) => [label, velocity.submitted[index], velocity.published[index]]),
    [],
    ['Category', 'Ideas', 'Share %'],
    ...categories.map((item) => [categoryLabel(item.category), item.count, item.sharePercent]),
    [],
    ['Gift', 'Sent'],
    ...(gifts ? gifts.byTier.map((tier) => [tier.label, tier.count]) : []),
    [],
    ['Gifts by idea category', 'Gifts', 'Share %'],
    ...(gifts ? gifts.byCategory.map((item) => [categoryLabel(item.category), item.count, item.sharePercent]) : []),
  ];
  return rows.map((row) => row.map(cell).join(',')).join('\n');
}

// Fonction / Composant downloadCsv.
export function downloadCsv(filename, text) {
  const url = URL.createObjectURL(new Blob([`\uFEFF${text}`], { type: 'text/csv;charset=utf-8' }));
  const link = document.createElement('a');
  link.href = url;
  link.download = filename;
  document.body.append(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}
