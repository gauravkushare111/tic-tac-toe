// All calls to the Spring Boot backend live here.
// If your backend runs on another port, change BASE.
const BASE = "http://localhost:8080/api/game";

async function request(path, options) {
  const res = await fetch(BASE + path, options);
  const text = await res.text();
  if (!res.ok) throw new Error(text || "Request failed (" + res.status + ")");
  return text ? JSON.parse(text) : null;
}

export const api = {
  newGame: () => request("/new", { method: "POST" }),
  getGame: (id) => request("/" + id),
  getMoves: (id) => request("/" + id + "/moves"),
  makeMove: (id, x, y) =>
    request("/" + id + "/move", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ x, y }),
    }),
};
