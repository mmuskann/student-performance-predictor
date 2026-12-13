const form = document.getElementById("prediction-form");
const formError = document.getElementById("form-error");
const resultSection = document.getElementById("prediction-result");
const resultHeading = document.getElementById("result-heading");
const result = document.getElementById("result");
const recommendationContainer =
  document.getElementById("recommendation-result");
const refinedPlanContainer = document.getElementById("refined-plan-result");
const editAnswersButton = document.getElementById("edit-answers");
const studyHoursInput = document.getElementById("study-hours");
const hourInputs = form.querySelectorAll('input[type="number"]');
const submitLabel = document.getElementById("submit-label");
const formTitle = document.getElementById("form-title");
const compareHint = document.getElementById("compare-hint");
const comparison = document.getElementById("comparison");
const about = document.getElementById("about");
const workspace = document.getElementById("workspace");
const showPeers = document.getElementById("show-peers");
const showPlan = document.getElementById("show-plan");
const bandSummary = document.getElementById("band-summary");
const bandControls = document.getElementById("band-controls");
const faq = document.getElementById("home-faq");
const heroIntro = document.getElementById("hero-intro");
let firstBand = null;
let submitting = false;

document.getElementById("open-about").addEventListener("click", () => about.showModal());
function selectResultView(peersSelected) {
  recommendationContainer.hidden = !peersSelected;
  refinedPlanContainer.hidden = peersSelected;
  showPeers.setAttribute("aria-pressed", String(peersSelected));
  showPlan.setAttribute("aria-pressed", String(!peersSelected));
}
showPeers.addEventListener("click", () => selectResultView(true));
showPlan.addEventListener("click", () => selectResultView(false));

// Fade panels at the edge of the viewport. CSS keeps them still for reduced motion.
if ("IntersectionObserver" in window) {
  const observer = new IntersectionObserver(entries => {
    for (const entry of entries) {
      entry.target.classList.toggle("in-view", entry.isIntersecting);
    }
  }, { rootMargin: "-8px 0px" });
  for (const panel of document.querySelectorAll(".card, .hero")) {
    panel.classList.add("scroll-panel");
    observer.observe(panel);
  }
}

function updateHours() {
  let total = 0;
  for (const input of hourInputs) {
    if (Number.isFinite(input.valueAsNumber)) total += input.valueAsNumber;
  }
  const over = total - 24 > 1e-12;
  const format = hours => Number(hours.toFixed(2));
  document.getElementById("hours-total").textContent = format(total);
  document.getElementById("hours-fill").style.width = Math.max(0, Math.min(100, total / 24 * 100)) + "%";
  document.getElementById("hours-left").textContent = over
    ? format(total - 24) + " hours over the daily limit"
    : format(24 - total) + " hours left in your day";
  document.querySelector(".day-card").classList.toggle("over", over);
}

updateHours();
form.addEventListener("input", () => {
  formError.textContent = "";
  updateHours();
});

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  if (submitting || !form.reportValidity()) return;

  let totalHours = 0;
  for (const input of hourInputs) {
    totalHours += input.valueAsNumber;
  }

  if (totalHours === 0) {
    formError.textContent = "Enter more than 0 hours for at least one activity.";
    return;
  }

  if (!Number.isFinite(totalHours) || totalHours - 24 > 1e-12) {
    formError.textContent =
      "Your five activities must add up to 24 hours or less.";
    return;
  }

  const body = new URLSearchParams(new FormData(form));
  const controls = Array.from(form.elements);
  const previousDisabled = controls.map(control => control.disabled);

  formError.textContent = "";
  submitting = true;
  controls.forEach(control => { control.disabled = true; });
  submitLabel.textContent = "Predicting…";

  try {
    const response = await fetch("/api/predict", {
      method: "POST",
      body
    });
    const text = (await response.text()).trim();

    if (!response.ok) {
      throw new Error(text || "Prediction failed. Please try again.");
    }

    let data;
    try {
      data = JSON.parse(text);
    } catch {
      throw new Error("The server returned an invalid response.");
    }

    if (!data || !["Low", "Medium", "High"].includes(data.predictedBand)) {
      throw new Error("The server returned an unexpected prediction.");
    }

    clearRefinedPlan(refinedPlanContainer);
    const hasPeers = data.peerCount > 0;
    if (hasPeers) {
      displayPeerComparison(data, Number(body.get("stressLevel")));
    }
    displayRefinedPlan(refinedPlanContainer, data, body);
    showPeers.hidden = !hasPeers;
    selectResultView(hasPeers);
    result.textContent = data.predictedBand;
    bandSummary.dataset.band = data.predictedBand;
    const bandMessage = document.getElementById("band-message");
    bandMessage.hidden = hasPeers && data.predictedBand !== "High";
    bandMessage.textContent = data.recommendation;
    comparison.hidden = firstBand === null;
    if (firstBand !== null) {
      comparison.textContent = "Original routine: " + firstBand + " band. Updated routine: " + data.predictedBand + " band.";
    } else {
      firstBand = data.predictedBand;
    }
    form.hidden = true;
    bandSummary.hidden = false;
    bandControls.hidden = false;
    faq.hidden = true;
    heroIntro.hidden = true;
    document.querySelector("aside").hidden = true;
    workspace.classList.add("results-mode");
    resultSection.hidden = false;
    resultHeading.focus({ preventScroll: true });
    window.scrollTo(0, 0);
  } catch (error) {
    formError.textContent = error instanceof TypeError
      ? "Could not reach the prediction server. Check that it is running."
      : error.message;
  } finally {
    submitting = false;
    controls.forEach((control, index) => {
      control.disabled = previousDisabled[index];
    });
    submitLabel.textContent = compareHint.hidden ? "Predict GPA band" : "Compare predictions";
  }
});

function openForm() {
  clearRefinedPlan(refinedPlanContainer);
  resultSection.hidden = true;
  bandSummary.hidden = true;
  bandControls.hidden = true;
  faq.hidden = false;
  heroIntro.hidden = false;
  document.querySelector("aside").hidden = false;
  workspace.classList.remove("results-mode");
  form.hidden = false;
  studyHoursInput.focus();
}

editAnswersButton.addEventListener("click", () => {
  formTitle.textContent = "Try a different routine";
  submitLabel.textContent = "Compare predictions";
  compareHint.textContent = "Original prediction: " + firstBand + " band";
  compareHint.hidden = false;
  openForm();
});

document.getElementById("start-over").addEventListener("click", () => {
  firstBand = null;
  form.reset();
  updateHours();
  formTitle.textContent = "Your daily routine";
  compareHint.hidden = true;
  submitLabel.textContent = "Predict GPA band";
  openForm();
});
