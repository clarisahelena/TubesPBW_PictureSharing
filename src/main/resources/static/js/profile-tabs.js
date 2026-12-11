const tabs = document.querySelectorAll(".profile-tab");
const panels = document.querySelectorAll(".profile-panel");

function showTab(target) {
  tabs.forEach((tab) => {
    const active = tab.dataset.tab === target;

    tab.classList.toggle("active", active);
    tab.setAttribute("aria-pressed", String(active));
  });

  panels.forEach((panel) => {
    panel.hidden = panel.id !== target;
  });
}

tabs.forEach((tab) => {
  tab.addEventListener("click", () => {
    showTab(tab.dataset.tab);
  });
});

const settingsErrors = document.querySelectorAll(
  "#settings .field-error:not([hidden])",
);

const hasError = Array.from(settingsErrors).some(
  (error) => error.textContent.trim() !== "",
);

if (hasError) {
  showTab("settings");
} else {
  showTab("pictures");
}
