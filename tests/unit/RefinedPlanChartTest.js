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
