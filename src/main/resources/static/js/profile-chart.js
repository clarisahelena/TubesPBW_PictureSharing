(function () {
  const box = document.getElementById("upload-chart");
  if (!box) {
    return;
  }

  const labels = (box.dataset.labels || "").split(",").filter(Boolean);
  const values = (box.dataset.values || "").split(",").filter(Boolean).map(Number);

  if (labels.length === 0 || labels.length !== values.length) {
    box.textContent = "No data to display yet.";
    return;
  }

  const NS = "http://www.w3.org/2000/svg";
  const W = 640;
  const H = 300;
  const PAD = { top: 28, right: 16, bottom: 40, left: 40 };
  const plotW = W - PAD.left - PAD.right;
  const plotH = H - PAD.top - PAD.bottom;

  // sumbu Y: kelipatan bilangan bulat supaya tidak muncul "1.5 gambar"
  const maxValue = Math.max(...values);
  const yMax = Math.max(4, Math.ceil(maxValue / 4) * 4);
  const yStep = yMax / 4;

  // helper: bikin elemen SVG dengan atribut + teks
  function el(name, attrs, text) {
    const node = document.createElementNS(NS, name);
    for (const key in attrs) {
      node.setAttribute(key, attrs[key]);
    }
    if (text !== undefined) {
      node.textContent = text;
    }
    return node;
  }

  const svg = el("svg", {
    viewBox: "0 0 " + W + " " + H,
    role: "img",
    "aria-label": "Bar chart of monthly photo uploads",
  });

  // garis bantu horizontal + angka sumbu Y
  for (let i = 0; i <= 4; i++) {
    const y = PAD.top + plotH - (i / 4) * plotH;
    svg.appendChild(
      el("line", {
        x1: PAD.left, x2: W - PAD.right, y1: y, y2: y,
        class: i === 0 ? "chart-axis" : "chart-grid",
      })
    );
    svg.appendChild(
      el("text", { x: PAD.left - 8, y: y + 4, class: "chart-text chart-ytick" }, String(i * yStep))
    );
  }

  // batang
  const slot = plotW / values.length;
  const barW = Math.min(56, slot * 0.6);

  values.forEach((value, i) => {
    const barH = (value / yMax) * plotH;
    const x = PAD.left + i * slot + (slot - barW) / 2;
    const y = PAD.top + plotH - barH;

    const bar = el("rect", {
      x: x, y: y, width: barW, height: barH, rx: 4, class: "chart-bar",
    });
    // tooltip bawaan browser saat kursor diarahkan ke batang
    bar.appendChild(el("title", {}, `${labels[i]}: ${value} ${value === 1 ? "photo" : "photos"}`));
    svg.appendChild(bar);

    // angka di atas batang (bulan dengan 0 upload tidak diberi angka supaya tidak ramai)
    if (value > 0) {
      svg.appendChild(
        el("text", { x: x + barW / 2, y: y - 6, class: "chart-text chart-value" }, String(value))
      );
    }

    // label bulan di bawah sumbu X
    svg.appendChild(
      el("text", { x: x + barW / 2, y: H - PAD.bottom + 20, class: "chart-text chart-label" }, labels[i])
    );
  });

  box.textContent = "";     // buang teks <noscript>/placeholder
  box.appendChild(svg);

  // total di bawah grafik, buat pembaca layar dan ringkasan cepat
  const total = values.reduce((a, b) => a + b, 0);
  const summary = document.createElement("p");
  summary.className = "section-note";
  summary.textContent = "Total photos in the last six months: " + total + ".";
  box.appendChild(summary);
})();
