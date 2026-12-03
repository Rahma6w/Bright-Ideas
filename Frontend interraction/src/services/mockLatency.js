// TEMPORARY MOCK IMPLEMENTATION
// Imitates network delay so loading states are visible during development.
// Delete this file once the services call a real API.
export const mockLatency = (milliseconds = 450) =>
  new Promise((resolve) => setTimeout(resolve, milliseconds));
