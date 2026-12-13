function buildRecommendationChart(gaps, planMode = false) {

    const comparisonLabel = planMode ? "Plan hours" : "Peer average";

    const habits = [
        ["studyHours", "Study"],
        ["sleepHours", "Sleep"],
        ["socialHours", "Social time"],
        ["extracurricularHours", "Extracurriculars"],
        ["physicalActivityHours", "Physical activity"]
    ];

    if (!gaps) {
        throw new Error("Gap data is required");
    }

    const data = habits.map(([key, label]) => {

        const values = gaps[key];

        if (!Array.isArray(values) ||
            values.length !== 3 ||
            !values.every(Number.isFinite)) {

            throw new Error("Invalid gap data: " + key);
        }

        const [current, target, gap] = values;

        if (current < 0 || current > 24 ||
            target < 0 || target > 24 ||
            Math.abs(gap - (target - current)) > 0.00000001) {

            throw new Error("Invalid habit values: " + key);
        }

        return { label, current, target, gap };
    });

    const maximum = Math.max(
        ...data.map(d => Math.max(d.current, d.target))
    );

    const maxHours = Math.max(4, Math.ceil(maximum / 4) * 4);

    const bottom = 260;
    const chartHeight = 190;

    const scale = hours =>
        hours / maxHours * chartHeight;

    let svg = `
        <svg viewBox="0 0 720 318"
             width="100%"
             role="img"
             aria-label="Hours per day. ${data.map(habit => `${habit.label}: your hours ${habit.current.toFixed(2)}, ${comparisonLabel.toLowerCase()} ${habit.target.toFixed(2)}.`).join(" ")}"
             font-family="Segoe UI, Arial, sans-serif"
             fill="#dceaf4">

        <rect x="229" y="20" width="14" height="14" rx="3"
              fill="#aad9f0"/>
        <text x="251" y="32" font-size="14">
            My habits
        </text>

        <rect x="374" y="20" width="14" height="14" rx="3"
              fill="#f8db85"/>
        <text x="396" y="32" font-size="14">
            ${comparisonLabel}
        </text>

        <text x="15" y="165"
              transform="rotate(-90 15 165)"
              text-anchor="middle" font-size="12">
            Hours per day
        </text>
    `;

    // Draw the vertical scale and grid lines.
    for (let i = 0; i <= 4; i++) {

        const value = maxHours * i / 4;
        const y = bottom - scale(value);

        svg += `
            <line x1="50" y1="${y}"
                  x2="700" y2="${y}"
                  stroke="#4b637b"/>

            <text x="42" y="${y + 4}"
                  text-anchor="end" font-size="11">
                ${value}
            </text>
        `;
    }

    // Draw two bars for each habit.
    data.forEach((habit, i) => {

        const x = 120 + i * 128;

        const currentHeight = scale(habit.current);
        const targetHeight = scale(habit.target);

        const roundedGap = Number(habit.gap.toFixed(2));

        const signedGap =
            (roundedGap > 0 ? "+" : "") +
            roundedGap.toFixed(2);

        const gapColor = roundedGap > 0 ? "#a6e1b7" :
                         roundedGap < 0 ? "#f4b2ad" :
                         "#bbcbd9";

        svg += `
            <rect class="average-chart-bar" x="${x - 34}"
                  y="${bottom - currentHeight}"
                  width="30" height="${currentHeight}"
                  rx="5" fill="#aad9f0"/>

            <rect class="average-chart-bar" x="${x + 4}"
                  y="${bottom - targetHeight}"
                  width="30" height="${targetHeight}"
                  rx="5" fill="#f8db85"/>

            <text class="average-chart-value" x="${x - 19}"
                  y="${bottom - currentHeight - 5}"
                  text-anchor="middle" font-size="11">
                ${habit.current.toFixed(2)}
            </text>

            <text class="average-chart-value" x="${x + 19}"
                  y="${bottom - targetHeight - 5}"
                  text-anchor="middle" font-size="11">
                ${habit.target.toFixed(2)}
            </text>

            <text x="${x}" y="283"
                  text-anchor="middle" font-size="12">
                ${habit.label}
            </text>

            <text x="${x}" y="305"
                  text-anchor="middle"
                  font-size="13" fill="${gapColor}">
                ${signedGap} h
            </text>
        `;
    });

    return svg + "</svg>";
}

function renderRecommendationChart(container, gaps, planMode = false) {

    container.innerHTML = buildRecommendationChart(gaps, planMode);
}

// Allow the graph function to be tested using Node.js.
if (typeof module !== "undefined" && module.exports) {

    module.exports = {
        buildRecommendationChart
    };
}
