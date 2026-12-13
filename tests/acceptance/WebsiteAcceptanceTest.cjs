// AT-02 and AT-04. Run from the project root with a local copy of the app running.
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");

const [playwrightPath, browserPath, evidencePath, appUrl = "http://127.0.0.1:8080"] = process.argv.slice(2);
if (!playwrightPath || !browserPath || !evidencePath) {
    console.error("Usage: node WebsiteAcceptanceTest.cjs <playwright-core directory> <browser exe> <output JSON> [local app URL]");
    process.exit(2);
}
const { chromium } = require(path.resolve(playwrightPath));
const minimumCompleteResults = 85;

const habits = ["studyHours", "extracurricularHours", "sleepHours", "socialHours", "physicalActivityHours"];
const rows = fs.readFileSync("code/model/testing-students.csv", "utf8").trim().split(/\r?\n/).slice(1);
const profiles = rows.map(row => row.split(",").slice(0, 6));
assert.equal(profiles.length, 100);
assert.equal(new Set(profiles.map(row => row.map(Number).join(","))).size, 100, "Expected 100 different profiles");
for (const profile of profiles) {
    const hours = profile.slice(0, 5).map(Number);
    assert.equal(profile.length, 6);
    assert.ok(hours.every(hour => Number.isFinite(hour) && hour >= 0 && hour <= 24));
    assert.ok(hours.reduce((total, hour) => total + hour, 0) <= 24 + 1e-12);
    assert.ok(["0", "1", "2"].includes(profile[5]));
}

// Start at the click and wait for the result and two browser frames.
async function measureNextSubmission(page) {
    await page.evaluate(() => {
        window.acceptanceResult = null;
        const button = document.querySelector("#prediction-form button[type=submit]");
        const result = document.querySelector("#prediction-result");
        const error = document.querySelector("#form-error");
        button.addEventListener("click", () => {
            const start = performance.now();
            const observer = new MutationObserver(() => {
                if (result.hidden && !error.textContent.trim()) return;
                observer.disconnect();
                requestAnimationFrame(() => requestAnimationFrame(() => {
                    window.acceptanceResult = {
                        startedAt: start,
                        milliseconds: performance.now() - start,
                        error: error.textContent.trim()
                    };
                }));
            });
            observer.observe(result, {attributes: true, attributeFilter: ["hidden"]});
            observer.observe(error, {childList: true, characterData: true, subtree: true});
        }, {capture: true, once: true});
    });
}

async function inspectResult(page) {
    const comparison = page.locator("#recommendation-result");
    const peers = await comparison.getByRole("radio", {name: /^Peer \d+$/}).count();
    const hasBars = await comparison.locator(".habit-row:not(.stress-row):visible").count() === 5;
    if (await page.locator("#show-plan").isVisible()) await page.locator("#show-plan").click();
    const routine = page.locator("#refined-plan-result .view-suggestion");
    if (await routine.isVisible()) {
        await routine.click();
        const chart = page.locator(".plan-comparison.chart-in-view");
        await chart.waitFor();
        await chart.evaluate(async panel => {
            const bars = panel.querySelectorAll(".average-chart-bar");
            await Promise.all([...bars].flatMap(bar => bar.getAnimations().map(animation => animation.finished)));
        });
    }
    return page.evaluate(({peers, hasBars}) => {
        const band = document.querySelector("#result").textContent;
        const refinement = document.querySelector("#refined-plan-result");
        const shown = element => Boolean(element && element.getClientRects().length);
        const hourBars = [...refinement.querySelectorAll(".plan-chart .average-chart-bar")].filter(shown);
        const targetBand = band === "Low" ? "Medium" : band === "Medium" ? "High" : null;
        const higherBandPlan = targetBand && hourBars.length === 10 &&
            refinement.querySelector(".plan-comparison .new-plan-band").textContent === targetBand;
        const highestMessage = band === "High" && peers === 10 && hasBars && hourBars.length === 0 &&
            document.querySelector("#band-message").textContent.includes("already in the highest performance band");
        const fallback = Boolean(targetBand && hasBars && peers === 10 &&
            refinement.querySelector(".plan-coach").classList.contains("coach-unavailable"));
        return {
            band,
            targetBand,
            peers,
            planShown: Boolean(higherBandPlan),
            fallback,
            complete: Boolean(highestMessage || (higherBandPlan && hasBars && peers === 10))
        };
    }, {peers, hasBars});
}

async function main() {
    const browser = await chromium.launch({ executablePath: browserPath, headless: true });
    const samples = [];
    const usabilityCards = [];
    try {
        const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });
        let pageError = null;
        page.on("pageerror", error => { pageError = error.message; });
        await page.goto(appUrl);
        await page.locator("#prediction-form").waitFor({state: "visible"});
        for (const [index, profile] of profiles.entries()) {
            pageError = null;
            const sample = {submission: index + 1, complete: false, fallback: false, withinFiveSeconds: false};
            try {
                if (await page.locator("#edit-answers").isVisible()) {
                    await page.locator("#edit-answers").click();
                }
                for (let i = 0; i < habits.length; i++) {
                    await page.locator("[name=" + habits[i] + "]").fill(profile[i]);
                }
                await page.locator("#stress-level").selectOption(profile[5]);
                await measureNextSubmission(page);
                const response = page.waitForResponse(res => res.url().endsWith("/api/predict") &&
                    res.request().method() === "POST", {timeout: 15000}).catch(() => null);
                await page.locator("#prediction-form button[type=submit]").click({timeout: 15000});
                await page.waitForFunction(() => window.acceptanceResult !== null, null, {timeout: 15000});
                const timing = await page.evaluate(() => window.acceptanceResult);
                sample.milliseconds = Math.round(timing.milliseconds * 10) / 10;
                const api = await response;
                sample.error = pageError || timing.error || (api?.ok() ? null : "Missing or unsuccessful API response");
                if (!sample.error) {
                    Object.assign(sample, await inspectResult(page));
                    if (sample.complete) {
                        sample.milliseconds = await page.evaluate(() =>
                            new Promise(resolve => requestAnimationFrame(() => requestAnimationFrame(() =>
                                resolve(Math.round((performance.now() - window.acceptanceResult.startedAt) * 10) / 10)))));
                    }
                    sample.withinFiveSeconds = sample.complete && sample.milliseconds <= 5000;
                    if (sample.planShown && usabilityCards.filter(card => card.band === sample.band).length < 3) {
                        const result = await api.json();
                        usabilityCards.push({profile, band: sample.band, refinedPlan: result.refinedPlan, gaps: result.gaps});
                    }
                }
            } catch (error) {
                sample.error = String(error.message).split("\n")[0];
            }
            samples.push(sample);
            if ((index + 1) % 25 === 0) console.log("Checked " + (index + 1) + " profiles");
        }

        const complete = samples.filter(sample => sample.complete);
        const withinFiveSeconds = samples.filter(sample => sample.withinFiveSeconds);
        const results = {
            browser: browser.version(),
            viewport: "1280 x 900",
            submitted: samples.length,
            complete: complete.length,
            completeWithinFiveSeconds: withinFiveSeconds.length,
            fallback: samples.filter(sample => sample.fallback).length,
            errors: samples.filter(sample => sample.error).length
        };
        results.reliabilityPassed = results.submitted === 100 && results.errors === 0 &&
            results.complete >= minimumCompleteResults && results.complete + results.fallback === 100;
        results.responseTimePassed = results.completeWithinFiveSeconds >= minimumCompleteResults;
        fs.writeFileSync(evidencePath, JSON.stringify({results, samples, usabilityCards}, null, 2) + "\n");
        console.log(JSON.stringify(results, null, 2));
        if (!results.reliabilityPassed || !results.responseTimePassed) process.exitCode = 1;
    } finally {
        await browser.close();
    }
}

main().catch(error => {
    console.error(error);
    process.exitCode = 2;
});
