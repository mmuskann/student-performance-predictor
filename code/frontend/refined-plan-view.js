// Shows the result of the Plan Refiner (FR-3).
//
// data = {
//     found: true or false,
//     originalPlan: [5 hours],        peer averages from the recommendation
//     refinedPlan: [5 hours],         only when found is true
//     originalAdjustment: number,     A0, how much the original plan changes
//     refinedAdjustment: number       A(V), how much the refined plan changes
// }
const PLAN_HABITS = [
    ["studyHours", "Study"],
    ["extracurricularHours", "Extracurriculars"],
    ["sleepHours", "Sleep"],
    ["socialHours", "Social time"],
    ["physicalActivityHours", "Physical activity"]
];

function displayRefinedPlan(container, data) {

    container.replaceChildren();

    const heading = document.createElement("h2");
    heading.textContent = data.found ? "Your suggested routine" : "Try another routine";
    container.appendChild(heading);

    // The peer comparison is shown separately when the search comes up empty.
    if (!data.found) {

        const message = document.createElement("p");
        message.textContent =
            "We couldn't find a plan that the model predicts would reach the " +
            (data.targetBand || "next") + " band. Open How you compare to explore peer habits, or try different hours.";

        container.appendChild(message);
        return;
    }

    const details = document.createElement("details");
    const summary = document.createElement("summary");
    summary.textContent = "See the full routine and chart";
    details.appendChild(summary);

    const intro = document.createElement("p");
    intro.textContent = data.targetBand
        ? "The model predicts that this plan would reach the " + data.targetBand + " band."
        : "The model predicts that this plan would reach the target band.";
    container.appendChild(intro);

    // Target hours for each habit.
    const list = document.createElement("ul");

    let largestChange = 0;
    let highlight = "";
    PLAN_HABITS.forEach(([key, label], i) => {
        const target = Number(data.refinedPlan[i].toFixed(2));
        const current = data.gaps?.[key]?.[0];
        const item = document.createElement("li");
        item.textContent = label + ": " + target + " hours per day";
        if (Number.isFinite(current)) {
            const difference = Math.abs(target - current);
            if (difference > largestChange) {
                largestChange = difference;
                highlight = label + " goes from " + current + " to " + target + " hours a day.";
            }
        }

        list.appendChild(item);
    });

    if (highlight) {
        const changeSummary = document.createElement("p");
        changeSummary.className = "change-summary";
        changeSummary.textContent = "Largest change · " + highlight;
        container.appendChild(changeSummary);
    }
    details.appendChild(list);

    // Compare each plan's distance from the student's current routine.
    const change = document.createElement("p");
    change.textContent =
        "Change from your current routine: original plan (peer average) " +
        data.originalAdjustment.toFixed(2) + " hours, refined plan " +
        data.refinedAdjustment.toFixed(2) + " hours.";

    details.appendChild(change);

    // Graph of the original plan and the refined plan.
    const chart = document.createElement("div");
    chart.className = "result-chart";
    renderRefinedPlanChart(chart, data.originalPlan, data.refinedPlan);
    details.appendChild(chart);
    container.appendChild(details);
}

// The "Refine plan" button shown under the recommendation.
function createRefineButton(onRefine) {

    const button = document.createElement("button");
    button.type = "button";
    button.textContent = "Refine plan";
    button.addEventListener("click", onRefine);

    return button;
}

function clearRefinedPlan(container) {

    container.replaceChildren();
}
