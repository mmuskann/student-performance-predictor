// Shows the result of the Plan Refiner (FR-3).
//
// data = {
//     found: true or false,
//     originalPlan: [5 hours],        peer averages from the recommendation
//     refinedPlan: [5 hours],         only when found is true
//     originalAdjustment: number,     A0, how much the original plan changes
//     refinedAdjustment: number       A(V), how much the refined plan changes
// }
const REFINED_HABIT_LABELS = [
    "Study",
    "Extracurricular",
    "Sleep",
    "Social",
    "Physical activity"
];

function displayRefinedPlan(container, data) {

    container.replaceChildren();

    const heading = document.createElement("h3");
    heading.textContent = "Refined Plan";
    container.appendChild(heading);

    // No smaller plan reaches the next band: keep the original recommendation.
    if (!data.found) {

        const message = document.createElement("p");
        message.textContent =
            "No improved recommendation found. " +
            "Keep following the original recommendation above.";

        container.appendChild(message);
        return;
    }

    const intro = document.createElement("p");
    intro.textContent =
        "This plan asks for a smaller change and still reaches the target band.";
    container.appendChild(intro);

    // Target hours for each habit.
    const list = document.createElement("ul");

    REFINED_HABIT_LABELS.forEach((label, i) => {

        const item = document.createElement("li");
        item.textContent =
            label + ": " + data.refinedPlan[i].toFixed(2) + " hours per day";

        list.appendChild(item);
    });

    container.appendChild(list);

    // Both distances, so the user can see how much smaller the change is.
    const change = document.createElement("p");
    change.textContent =
        "Total change needed: original plan " +
        data.originalAdjustment.toFixed(2) + " hours, refined plan " +
        data.refinedAdjustment.toFixed(2) + " hours.";

    container.appendChild(change);

    // Graph of the original plan and the refined plan.
    const chart = document.createElement("div");
    renderRefinedPlanChart(chart, data.originalPlan, data.refinedPlan);
    container.appendChild(chart);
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
