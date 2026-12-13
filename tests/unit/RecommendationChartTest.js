const assert = require("node:assert/strict");

const { buildRecommendationChart } =
    require("../../code/frontend/recommendation-chart.js");

function createGaps() {
    return {
        studyHours: [4, 6, 2],
        extracurricularHours: [2, 2, 0],
        sleepHours: [7, 8, 1],
        socialHours: [5, 3, -2],
        physicalActivityHours: [2, 2, 0]
    };
}

function test(name, action) {
    action();
    console.log("PASS: " + name);
}

const gaps = createGaps();
const chart = buildRecommendationChart(gaps);

test("UT-G01: SVG generated", () => {
    assert.ok(chart.includes("<svg"));
    assert.ok(chart.includes("</svg>"));
});

test("UT-G02: All five habits displayed", () => {
    const labels = [
        "Study",
        "Extracurricular",
        "Sleep",
        "Social",
        "Physical activity"
    ];

    for (const label of labels) {
        assert.ok(chart.includes(label));
    }
});

test("UT-G03: Ten comparison bars", () => {
    const bars = chart.match(/width="30"\s+height="/g);
    assert.equal(bars.length, 10);
});

test("UT-G04: Legend and axis labels", () => {
    assert.ok(chart.includes("My habits"));
    assert.ok(chart.includes("Peer average"));
    assert.ok(chart.includes("Hours per day"));
});

test("UT-G05: Positive gap displayed", () => {
    assert.ok(chart.includes("+2.00 h"));
});

test("UT-G06: Negative gap displayed", () => {
    assert.ok(chart.includes("-2.00 h"));
});

test("UT-G07: Zero gap displayed", () => {
    assert.ok(chart.includes("0.00 h"));
});

test("UT-G08: Stress excluded from graph", () => {
    const data = createGaps();
    data.stressLevel = [1, 2, 1];

    assert.equal(buildRecommendationChart(data), chart);
});

test("UT-G09: Missing habit rejected", () => {
    const data = createGaps();
    delete data.studyHours;

    assert.throws(() => buildRecommendationChart(data));
});

test("UT-G10: Invalid numeric value rejected", () => {
    const data = createGaps();
    data.studyHours = [NaN, 6, 2];

    assert.throws(() => buildRecommendationChart(data));
});

test("UT-G11: Incorrect gap rejected", () => {
    const data = createGaps();
    data.studyHours = [4, 6, 9];

    assert.throws(() => buildRecommendationChart(data));
});

test("UT-G12: Hours outside range rejected", () => {
    const data = createGaps();
    data.studyHours = [4, 25, 21];

    assert.throws(() => buildRecommendationChart(data));
});

test("UT-G13: All zero hours handled", () => {
    const data = createGaps();

    for (const key of Object.keys(data)) {
        data[key] = [0, 0, 0];
    }

    const zeroChart = buildRecommendationChart(data);

    assert.ok(!zeroChart.includes("NaN"));
    assert.ok(!zeroChart.includes("Infinity"));
});

test("UT-G14: Original data unchanged", () => {
    const data = createGaps();
    const original = JSON.stringify(data);

    buildRecommendationChart(data);

    assert.equal(JSON.stringify(data), original);
});

console.log("All 14 graph unit tests passed.");
