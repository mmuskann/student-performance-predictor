// Grouped bar graph for the Plan Refiner (FR-3):
// the original plan next to the refined plan, one pair of bars per habit.
function buildRefinedPlanChart(originalPlan, refinedPlan) {

    const labels = [
        "Study",
        "Extracurricular",
        "Sleep",
        "Social",
        "Physical activity"
    ];

    if (!Array.isArray(originalPlan) || originalPlan.length !== 5 ||
        !Array.isArray(refinedPlan) || refinedPlan.length !== 5) {
        throw new Error("Five values are needed for each plan");
    }

    const maximum = Math.max(...originalPlan, ...refinedPlan);
    const maxHours = Math.max(4, Math.ceil(maximum / 4) * 4);

    const bottom = 260;
    const chartHeight = 190;

    const scale = hours => hours / maxHours * chartHeight;

    let svg = `
        <svg viewBox="0 0 720 330"
             width="100%"
             role="img"
             aria-label="Original plan and refined plan hours"
             font-family="Arial, sans-serif"
             fill="#333">

        <rect width="720" height="330" fill="white"/>

        <text x="360" y="22"
              text-anchor="middle" font-size="18">
            Original Plan vs Refined Plan
        </text>

        <rect x="210" y="36" width="14" height="14"
              fill="#2563eb"/>
        <text x="230" y="48" font-size="12">
            Original plan
        </text>

        <rect x="360" y="36" width="14" height="14"
              fill="#16a34a"/>
        <text x="380" y="48" font-size="12">
            Refined plan
        </text>

        <text x="15" y="165"
              transform="rotate(-90 15 165)"
              text-anchor="middle" font-size="12">
            Hours per day
        </text>
    `;

    // Scale and grid lines.
    for (let i = 0; i <= 4; i++) {

        const value = maxHours * i / 4;
        const y = bottom - scale(value);

        svg += `
            <line x1="50" y1="${y}"
                  x2="700" y2="${y}"
                  stroke="#dddddd"/>

            <text x="42" y="${y + 4}"
                  text-anchor="end" font-size="11">
                ${value}
            </text>
        `;
    }

    // Two bars for each habit, and how much the refined plan differs.
    labels.forEach((label, i) => {

        const x = 120 + i * 128;

        const original = originalPlan[i];
        const refined = refinedPlan[i];

        const originalHeight = scale(original);
        const refinedHeight = scale(refined);

        const difference = Number((refined - original).toFixed(2));
        const signedDifference =
            (difference > 0 ? "+" : "") + difference.toFixed(2);

        svg += `
            <rect x="${x - 34}"
                  y="${bottom - originalHeight}"
                  width="30" height="${originalHeight}"
                  fill="#2563eb"/>

            <rect x="${x + 4}"
                  y="${bottom - refinedHeight}"
                  width="30" height="${refinedHeight}"
                  fill="#16a34a"/>

            <text x="${x - 19}"
                  y="${bottom - originalHeight - 5}"
                  text-anchor="middle" font-size="11">
                ${original.toFixed(2)}
            </text>

            <text x="${x + 19}"
                  y="${bottom - refinedHeight - 5}"
                  text-anchor="middle" font-size="11">
                ${refined.toFixed(2)}
            </text>

            <text x="${x}" y="283"
                  text-anchor="middle" font-size="12">
                ${label}
            </text>

            <text x="${x}" y="305"
                  text-anchor="middle"
                  font-size="13" fill="#64748b">
                ${signedDifference} h
            </text>
        `;
    });

    return svg + "</svg>";
}

function renderRefinedPlanChart(container, originalPlan, refinedPlan) {

    container.innerHTML = buildRefinedPlanChart(originalPlan, refinedPlan);
}

// Allow the graph function to be tested using Node.js.
if (typeof module !== "undefined" && module.exports) {

    module.exports = {
        buildRefinedPlanChart
    };
}
