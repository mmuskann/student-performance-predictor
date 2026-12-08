function buildRecommendationChart(gaps) {

    const habits = [
        ["studyHours", "Study"],
        ["extracurricularHours", "Extracurricular"],
        ["sleepHours", "Sleep"],
        ["socialHours", "Social"],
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
        <svg viewBox="0 0 720 330"
             width="100%"
             role="img"
             aria-label="Current and recommended daily habit hours"
             font-family="Arial, sans-serif"
             fill="#333">

        <rect width="720" height="330" fill="white"/>

        <text x="360" y="22"
              text-anchor="middle" font-size="18">
            Current vs Recommended Habits
        </text>

        <rect x="210" y="36" width="14" height="14"
              fill="#94a3b8"/>
        <text x="230" y="48" font-size="12">
            Current
        </text>

        <rect x="360" y="36" width="14" height="14"
              fill="#2563eb"/>
        <text x="380" y="48" font-size="12">
            Recommended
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
                  stroke="#dddddd"/>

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

        const gapColor = roundedGap > 0 ? "#15803d" :
                         roundedGap < 0 ? "#dc2626" :
                         "#64748b";

        svg += `
            <rect x="${x - 34}"
                  y="${bottom - currentHeight}"
                  width="30" height="${currentHeight}"
                  fill="#94a3b8"/>

            <rect x="${x + 4}"
                  y="${bottom - targetHeight}"
                  width="30" height="${targetHeight}"
                  fill="#2563eb"/>

            <text x="${x - 19}"
                  y="${bottom - currentHeight - 5}"
                  text-anchor="middle" font-size="11">
                ${habit.current.toFixed(2)}
            </text>

            <text x="${x + 19}"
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

function renderRecommendationChart(container, gaps) {

    container.innerHTML = buildRecommendationChart(gaps);
}

// Allow the graph function to be tested using Node.js.
if (typeof module !== "undefined" && module.exports) {

    module.exports = {
        buildRecommendationChart
    };
}
