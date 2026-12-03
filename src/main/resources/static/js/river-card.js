class RiverCard extends HTMLElement {
  connectedCallback() {
    const pre = this.querySelector("pre");
    if (!pre) return;
    const text = pre.innerText;
    pre.textContent = "";
    let index = 0;
    const step = () => {
      index += 1;
      pre.textContent = text.slice(0, index);
      if (index < text.length) requestAnimationFrame(step);
    };
    requestAnimationFrame(step);
  }
}
customElements.define("river-card", RiverCard);
