const form = document.getElementById("prediction-form");
const formError = document.getElementById("form-error");
const resultSection = document.getElementById("prediction-result");
const resultHeading = document.getElementById("result-heading");
const result = document.getElementById("result");
const editAnswersButton = document.getElementById("edit-answers");
const studyHoursInput = document.getElementById("study-hours");
const hourInputs = form.querySelectorAll('input[type="number"]');

form.addEventListener("input", () => {
  formError.textContent = "";
});

form.addEventListener("submit", (event) => {
  event.preventDefault();

  let totalHours = 0;
  for (const input of hourInputs) {
    totalHours += input.valueAsNumber;
  }

  if (totalHours - 24 > 1e-12) {
    formError.textContent = "Your five activities must add up to 24 hours or less.";
    return;
  }

  formError.textContent = "";
  result.textContent = "Sample GPA band: Medium";
  form.hidden = true;
  resultSection.hidden = false;
  resultHeading.focus();
});

editAnswersButton.addEventListener("click", () => {
  resultSection.hidden = true;
  form.hidden = false;
  studyHoursInput.focus();
});