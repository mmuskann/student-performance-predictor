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
        listeners: {},

        appendChild(child) {
            this.children.push(child);
        },

        replaceChildren() {
            this.children = [];
            this.innerHTML = "";
            this.textContent = "";
        },

        addEventListener(type, handler) {
            this.listeners[type] = handler;
        }
    };
}

const context = vm.createContext({
    document: { createElement }
});

// Load the actual frontend JavaScript files.
const frontend = path.join(__dirname, "../../code/frontend");

vm.runInContext(fs.readFileSync(path.join(frontend, "refined-plan-chart.js"), "utf8"), context);
vm.runInContext(fs.readFileSync(path.join(frontend, "refined-plan-view.js"), "utf8"), context);

function test(name, action) {
    action();
    console.log("PASS: " + name);
}

// Worked example from Assignment 3 (section 2.8).
function foundData() {
    return {
        found: true,
        originalPlan: [9, 1, 7, 3, 4],
        refinedPlan: [7.5, 2, 7.5, 3, 4],
        originalAdjustment: 2.4495,
        refinedAdjustment: 0.7071,
        gaps: { studyHours: [7, 9, 2], sleepHours: [7.5, 7, -0.5] }
    };
}

test("Refined view: heading, target hours, distances and graph", () => {
    const container = createElement("section");
    context.displayRefinedPlan(container, foundData());

    const [heading, intro, highlight, details] = container.children;
    const [summary, list, change, chart] = details.children;

    assert.equal(heading.textContent, "Your suggested routine");
    assert.ok(highlight.textContent.includes("Study goes from 7 to 7.5"));
    assert.equal(details.tagName, "details");
    assert.equal(summary.tagName, "summary");
    assert.equal(list.children.length, 5);
    assert.equal(list.children[0].textContent, "Study: 7.5 hours per day");
    assert.equal(list.children[2].textContent, "Sleep: 7.5 hours per day");
    assert.ok(change.textContent.includes("original plan (peer average) 2.45 hours"));
    assert.ok(change.textContent.includes("refined plan 0.71 hours"));
    assert.ok(chart.innerHTML.includes("Original Plan vs Refined Plan"));
});

test("Refined view: no better plan found", () => {
    const container = createElement("section");
    context.displayRefinedPlan(container, { found: false, targetBand: "High" });

    assert.equal(container.children.length, 2);
    assert.ok(container.children[1].textContent.includes("couldn't find a plan"));
    assert.ok(container.children[1].textContent.includes("reach the High band"));
});

test("Refined view: showing a new result replaces the old one", () => {
    const container = createElement("section");
    context.displayRefinedPlan(container, foundData());
    context.displayRefinedPlan(container, { found: false, originalPlan: [9, 1, 7, 3, 4] });

    assert.equal(container.children.length, 2);
});

test("Refine button: label and click", () => {
    let clicked = false;
    const button = context.createRefineButton(() => { clicked = true; });

    assert.equal(button.textContent, "Refine plan");
    button.listeners.click();
    assert.ok(clicked);
});

test("Refined view: clear removes everything", () => {
    const container = createElement("section");
    context.displayRefinedPlan(container, foundData());
    context.clearRefinedPlan(container);

    assert.equal(container.children.length, 0);
});

test("TC31: Refined view: graph gets the original plan first and the refined plan second", () => {
    const container = createElement("section");
    context.displayRefinedPlan(container, foundData());

    const chart = container.children.at(-1).children.at(-1);
    const expected = context.buildRefinedPlanChart([9, 1, 7, 3, 4], [7.5, 2, 7.5, 3, 4]);
    assert.equal(chart.innerHTML, expected);
});

test("TC32: Refine button does not submit a form", () => {
    const button = context.createRefineButton(() => {});
    assert.equal(button.type, "button");
});
