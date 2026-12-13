const assert = require("node:assert/strict");
const {getPlanSliderSegments} = require("../../code/frontend/refined-plan-view.js");

assert.deepEqual(getPlanSliderSegments(6, 6, 24), {shared: 25, changed: 0, difference: 0});
assert.deepEqual(getPlanSliderSegments(6, 12, 24), {shared: 25, changed: 25, difference: 6});
assert.deepEqual(getPlanSliderSegments(12, 6, 24), {shared: 25, changed: 25, difference: -6});
assert.deepEqual(getPlanSliderSegments(6, 0, 24), {shared: 0, changed: 25, difference: -6});
assert.equal(getPlanSliderSegments(5.8, 6.48, 24).difference, 0.68);
console.log("PASS: baseline, increase, decrease, zero and decimal slider values.");
