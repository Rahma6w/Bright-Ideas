// Bright Ideas — Utilitaire front-end (fetchAll) (formatage, validation, helpers).
/** Reads every page of a server list, so reports can be split by type and matched with their idea or member. */
export async function fetchAll(getPage) {
  const items = [];
  for (let page = 0; ; page += 1) {
    const result = await getPage(page);
    items.push(...result.items);
    const total = result.totalItems ?? result.total;
    if (result.items.length === 0 || items.length >= total) return items;
  }
}
