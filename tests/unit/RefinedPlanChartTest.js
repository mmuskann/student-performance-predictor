const assert = require("node:assert/strict");

const { buildRefinedPlanChart } =
    require("../../code/frontend/refined-plan-chart.js");

function test(name, action) {
    action();
    console.log("PASS: " + name);
}

// Worked example from Assignment 3 (section 2.8).
const originalPlan = [9, 1, 7, 3, 4];
const refinedPlan = [7.5, 2, 7.5, 3, 4];
const chart = buildRefinedPlanChart(originalPlan, refinedPlan);

test("Refined chart: SVG generated", () => {
    assert.ok(chart.includes("<svg"));
    assert.ok(chart.includes("</svg>"));
});

test("Refined chart: all five habits displayed", () => {
    for (const label of ["Study", "Extracurricular", "Sleep", "Social", "Physical activity"]) {
        assert.ok(chart.includes(label));
    }
});

test("Refined chart: ten bars, one pair per habit", () => {
    const bars = chart.match(/width="30"\s+height="/g);
    assert.equal(bars.length, 10);
});

test("Refined chart: legend and axis label", () => {
    assert.ok(chart.includes("Original plan"));
    assert.ok(chart.includes("Refined plan"));
    assert.ok(chart.includes("Hours per day"));
});

test("Refined chart: values of both plans shown", () => {
    assert.ok(chart.includes("9.00"));   // original study
    assert.ok(chart.includes("7.50"));   // refined study and sleep
});

test("Refined chart: difference refined - original shown", () => {
    assert.ok(chart.includes("-1.50 h"));   // study 7.5 - 9
    assert.ok(chart.includes("+1.00 h"));   // extracurricular 2 - 1
    assert.ok(chart.includes("0.00 h"));    // social and physical activity unchanged
});

// Bars of the chart as numbers: [{x, y, height}, ...] (bars are the 30-wide rects).
function bars(svg) {
    const found = [];
    const pattern = /<rect x="([\d.-]+)"\s+y="([\d.-]+)"\s+width="30" height="([\d.-]+)"/g;
    let match;
    while ((match = pattern.exec(svg)) !== null) {
        found.push({ x: Number(match[1]), y: Number(match[2]), height: Number(match[3]) });
    }
    return found;
}

test("TC24: Refined chart: wrong number of values is rejected", () => {
    assert.throws(() => buildRefinedPlanChart([1, 2, 3], refinedPlan),
        /Five values are needed for each plan/);
});

test("TC25: Refined chart: no bar is taller than the chart area", () => {
    const tall = buildRefinedPlanChart([9, 1, 7, 3, 4.5], refinedPlan);
    for (const bar of bars(tall)) {
        assert.ok(bar.y >= 70, "bar top at y = " + bar.y);
    }
});

test("TC26: Refined chart: five grid lines, including the top one", () => {
    assert.equal(chart.match(/<line /g).length, 5);
});

test("TC27: Refined chart: grid labels are 0, 3, 6, 9, 12", () => {
    const labels = [...chart.matchAll(/text-anchor="end" font-size="11">\s*([\d.]+)/g)]
        .map(m => Number(m[1]));
    assert.deepEqual(labels, [0, 3, 6, 9, 12]);
});

test("TC28: Refined chart: unchanged habit has no + sign", () => {
    assert.ok(!chart.includes("+0.00 h"));
});

test("TC29: Refined chart: every bar sits on the baseline", () => {
    for (const bar of bars(chart)) {
        assert.ok(Math.abs(bar.y + bar.height - 260) < 0.0001,
            "bar bottom at " + (bar.y + bar.height));
    }
});

test("TC30: Refined chart: all bars fit inside the 720-wide graph", () => {
    for (const bar of bars(chart)) {
        assert.ok(bar.x + 30 <= 720, "bar right edge at " + (bar.x + 30));
    }
});
