const form = document.getElementById("prediction-form");
const formError = document.getElementById("form-error");
const resultSection = document.getElementById("prediction-result");
const resultHeading = document.getElementById("result-heading");
const result = document.getElementById("result");
const recommendationContainer =
  document.getElementById("recommendation-result");
const editAnswersButton = document.getElementById("edit-answers");
const studyHoursInput = document.getElementById("study-hours");
const hourInputs = form.querySelectorAll('input[type="number"]');
const submitButton = form.querySelector('button[type="submit"]');
let submitting = false;

form.addEventListener("input", () => {
  formError.textContent = "";
});

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  if (submitting || !form.reportValidity()) return;

  let totalHours = 0;
  for (const input of hourInputs) {
    totalHours += input.valueAsNumber;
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
  submitButton.textContent = "Predicting…";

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

    displayRecommendation(recommendationContainer, data);
    result.textContent = `Predicted GPA band: ${data.predictedBand}`;
    form.hidden = true;
    resultSection.hidden = false;
    resultHeading.focus();
  } catch (error) {
    formError.textContent = error instanceof TypeError
      ? "Could not reach the prediction server. Check that it is running."
      : error.message;
  } finally {
    submitting = false;
    controls.forEach((control, index) => {
      control.disabled = previousDisabled[index];
    });
    submitButton.textContent = "Predict GPA Band";
  }
});

editAnswersButton.addEventListener("click", () => {
  clearRecommendation(recommendationContainer);
  resultSection.hidden = true;
  form.hidden = false;
  studyHoursInput.focus();
});
