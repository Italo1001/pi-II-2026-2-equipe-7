export function normalizeSearch(value) {
  return value.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
}
export function searchTerms(terms, query) {
  const normalized = normalizeSearch(query);
  if (!normalized) return [];
  return terms.filter(term => normalizeSearch(`${term.term} ${term.short_definition}`).includes(normalized));
}

// Sugestões de busca ("Experimente: …") só com termos que existem, com a grafia do dicionário.
export function sugestoesDisponiveis(terms, candidatos, limite = 3) {
  const porNome = new Map(terms.map(term => [normalizeSearch(term.term), term.term]));
  return candidatos
    .map(nome => porNome.get(normalizeSearch(nome)))
    .filter(Boolean)
    .slice(0, limite);
}
