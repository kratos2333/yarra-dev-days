(function () {
  const root = document.querySelector("[data-desk]");
  if (!root) return;
  const panel = root.querySelector("[data-desk-panel]");
  const log = root.querySelector("[data-desk-log]");
  const open = root.querySelector("[data-desk-open]");
  const token = document.querySelector('meta[name="_csrf"]')?.content;
  const header = document.querySelector('meta[name="_csrf_header"]')?.content;

  function headers() {
    const result = { "Content-Type": "application/json" };
    if (token && header) result[header] = token;
    return result;
  }

  function add(text, mine) {
    const p = document.createElement("p");
    p.textContent = text;
    if (mine) p.className = "me";
    log.appendChild(p);
    log.scrollTop = log.scrollHeight;
  }

  open.addEventListener("click", () => { panel.hidden = false; open.hidden = true; });
  root.querySelector("[data-desk-close]").addEventListener("click", () => { panel.hidden = true; open.hidden = false; });
  root.querySelector("[data-desk-reset]").addEventListener("click", async () => {
    await fetch("/ask", { method: "DELETE", headers: headers() });
    log.replaceChildren();
  });
  panel.addEventListener("submit", async (event) => {
    event.preventDefault();
    const field = panel.querySelector("textarea");
    const question = field.value.trim();
    if (!question) return;
    add(question, true);
    field.value = "";
    try {
      const response = await fetch("/ask", { method: "POST", headers: headers(), body: JSON.stringify({ question }) });
      const body = await response.json();
      add(body.text || "No answer.", false);
    } catch (error) {
      add("The desk could not be reached.", false);
    }
  });
})();
