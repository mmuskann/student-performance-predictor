const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

// Simulate basic browser elements.
function createElement(tag) {
    return {
        tagName: tag,
        textContent: "",
        innerHTML: "",
        children: [],
        style: {},

        appendChild(child) {
            this.children.push(child);
        },

        replaceChildren() {
            this.children = [];
            this.innerHTML = "";
            this.textContent = "";
        }
    };
}

const context = vm.createContext({
    document: { createElement }
});

// Load the actual frontend JavaScript files.
const frontend = path.join(
    __dirname, "../../code/frontend");

vm.runInContext(
    fs.readFileSync(
        path.join(frontend, "recommendation-chart.js"),
        "utf8"), context);

vm.runInContext(
    fs.readFileSync(
        path.join(frontend, "recommendation-view.js"),
        "utf8"), context);

const display = context.displayRecommendation;
const clear = context.clearRecommendation;

function createData() {
    return {
        predictedBand: "Low",
        targetBand: "Medium",
        peerCount: 2,
        recommendation: "Increase study hours by 2.00.",
        gaps: {
            studyHours: [4, 6, 2],
            extracurricularHours: [2, 2, 0],
            sleepHours: [7, 8, 1],
            socialHours: [5, 3, -2],
            physicalActivityHours: [2, 2, 0]
        }
    };
}

function test(name, action) {
    action();
    console.log("PASS: " + name);
}

const container = createElement("div");

display(container, createData());

test("UT-V01: Recommendation heading", () => {
    assert.equal(
        container.children[0].textContent,
        "Personalized Recommendations");
});

test("UT-V02: Target band displayed", () => {
    assert.equal(
        container.children[1].textContent,
        "Target GPA band: Medium");
});

test("UT-V03: Peer count displayed", () => {
    assert.equal(
        container.children[2].textContent,
        "Matched students: 2");
});

test("UT-V04: Advice displayed", () => {
    assert.equal(
        container.children[3].textContent,
        "Increase study hours by 2.00.");
});

test("UT-V05: Comparison graph displayed", () => {
    assert.ok(
        container.children[4].innerHTML.includes("<svg"));
});

test("UT-V06: High band without graph", () => {
    display(container, {
        predictedBand: "High",
        targetBand: null,
        peerCount: 0,
        recommendation:
            "You are already in the highest performance band.",
        gaps: {}
    });

    assert.equal(container.children.length, 2);

    assert.equal(container.children[1].textContent,
        "You are already in the highest performance band.");
});

test("UT-V07: No eligible peers", () => {
    display(container, {
        predictedBand: "Low",
        targetBand: "Medium",
        peerCount: 0,
        recommendation:
            "No eligible next-band peers were found.",
        gaps: {}
    });

    assert.equal(container.children.length, 2);

    assert.equal(container.children[1].textContent,
        "No eligible next-band peers were found.");
});

test("UT-V08: Previous results replaced", () => {
    display(container, createData());
    display(container, createData());

    assert.equal(container.children.length, 5);
});

test("UT-V09: Clear recommendation", () => {
    clear(container);

    assert.equal(container.children.length, 0);
});

test("UT-V10: Invalid recommendation data", () => {
    assert.throws(() => display(container, null));
});

test("UT-V11: Invalid peer count", () => {
    const data = createData();
    data.peerCount = 11;

    assert.throws(() => display(container, data));
});

test("UT-V12: Missing recommendation text", () => {
    const data = createData();
    delete data.recommendation;

    assert.throws(() => display(container, data));
});

test("UT-V13: Peer rows keep the order and hours sent by the server", () => {
    const data = createData();
    data.peers = [
        {band: "Medium", hours: [6, 2, 7, 3, 2]},
        {band: "Medium", hours: [6, 2, 9, 3, 2]}
    ];
    display(container, data, true);
    const table = container.children.at(-1).children[0];
    const rows = table.children[2].children;
    assert.deepEqual(rows.map(row => row.children.map(cell => cell.textContent)), [
        ["Peer 1", "Medium", "6", "2", "7", "3", "2"],
        ["Peer 2", "Medium", "6", "2", "9", "3", "2"]
    ]);
});

test("UT-V14: A mismatched peer count is reported", () => {
    const data = createData();
    data.peers = [];
    assert.throws(() => display(container, data, true), /incomplete peer list/);
});

console.log("All 14 recommendation view tests passed.");
