// Run with the actual website, model and data available on a local server.
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");

const [driver, chrome, url = "http://127.0.0.1:8080", reportPath] = process.argv.slice(2);
const {chromium} = require(path.resolve(driver));
const names = ["studyHours", "extracurricularHours", "sleepHours", "socialHours", "physicalActivityHours"];
const ordinary = [7, 2, 8, 3, 4];
const low = [5.8, 0.4, 5.7, 5.3, 6.8];
const high = [9.8, 2.2, 9.7, 0.1, 2.2];
const training = fs.readFileSync("code/model/training-students.csv", "utf8").trim().split(/\r?\n/).slice(1)
    .map(line => {
        const columns = line.split(",");
        return {id: Number(columns[0]), hours: columns.slice(1, 6).map(Number), band: columns.at(-1)};
    });
const results = [];
const usabilityCards = [];

async function run() {
    const browser = await chromium.launch({executablePath: chrome});
    try {
        const page = await browser.newPage({viewport: {width: 1280, height: 900}, reducedMotion: "reduce"});
        page.setDefaultTimeout(5000);
        const form = page.locator("#prediction-form");
        const submit = form.getByRole("button", {name: /Predict GPA band|Compare predictions/});
        const displayedBand = page.locator("#result");
        const chart = page.locator(".plan-comparison");
        const planTab = page.getByRole("button", {name: "Recommended plan", exact: true});
        const viewPlan = page.getByRole("button", {name: "View plan", exact: true});
        const checkPlan = page.getByRole("button", {name: "Check plan", exact: true});
        const average = page.getByRole("radio", {name: "Average of 10 peers", exact: true});
        const hour = name => form.locator('[name="' + name + '"]');
        const modelApi = url + "/api/predict";

        async function fill(hours, stress = "1") {
            for (const [index, name] of names.entries()) await hour(name).fill(String(hours[index]));
            await form.locator("select").selectOption(stress);
        }

        async function start(hours, stress) {
            await page.goto(url);
            await fill(hours, stress);
        }

        async function predict() {
            const wait = page.waitForResponse(response => response.url() === modelApi);
            await submit.click();
            const response = await wait;
            assert.equal(response.status(), 200);
            await displayedBand.waitFor();
            return response.json();
        }

        async function check(id, action) {
            try {
                const actual = await action();
                results.push({id, status: "Pass", actual});
            } catch (error) {
                results.push({id, status: "Fail", actual: error.message.split("\n")[0]});
            }
            console.log(id, results.at(-1).status, results.at(-1).actual);
        }

        async function verifyPeers(data, input, band) {
            const distance = student => student.hours.reduce(
                (sum, hours, index) => sum + (hours - input[index]) ** 2, 0);
            const expected = training.filter(student => student.band === band)
                .sort((a,b) => distance(a) - distance(b) || a.id - b.id).slice(0, 10);
            assert.equal(expected.length, 10);
            assert.deepEqual(data.peers.map(peer => peer.hours), expected.map(peer => peer.hours));
            assert(data.peers.every(peer => peer.band === band));
            assert.equal(await page.getByRole("radio", {name: /^Peer \d+$/}).count(), 10);
            return expected.map(peer => peer.hours);
        }

        await check("ST-02", async () => {
            await start(ordinary);
            await predict();
            assert.equal(await displayedBand.innerText(), "Medium");
            return "The 24-hour routine showed Medium without an error.";
        });
        await check("ST-03", async () => {
            await start(ordinary);
            await predict();
            const first = await displayedBand.innerText();
            await page.locator("#edit-answers").click();
            await predict();
            assert.equal(await displayedBand.innerText(), first);
            assert.equal(await page.locator("#result:visible").count(), 1);
            return "Both attempts showed Medium with one result on screen.";
        });
        await check("ST-04", async () => {
            await start(ordinary);
            await hour("studyHours").fill("");
            await submit.click();
            assert(await hour("studyHours").evaluate(input => input.validity.valueMissing));
            assert(!(await displayedBand.isVisible()));
            return "The blank study field was marked and no result appeared.";
        });
        await check("ST-05", async () => {
            for (const value of ["25", "-1"]) {
                await start(ordinary);
                await hour("sleepHours").fill(value);
                await submit.click();
                assert(await hour("sleepHours").evaluate(input => !input.validity.valid));
                assert(!(await displayedBand.isVisible()));
            }
            await start(ordinary);
            await hour("sleepHours").fill("");
            await hour("sleepHours").pressSequentially("eight");
            await submit.click();
            assert(await hour("sleepHours").evaluate(input => !input.validity.valid));
            assert(!(await displayedBand.isVisible()));
            return "25, −1 and nonnumeric sleep entries were blocked.";
        });
        await check("ST-06", async () => {
            await start([10, 4, 5, 3, 2.1]);
            await submit.click();
            assert.match(await page.locator("#form-error").innerText(), /24 hours or less/);
            assert(!(await displayedBand.isVisible()));
            return "24.1 hours showed the daily-limit message.";
        });
        await check("ST-07", async () => {
            await start([8, 2, 8, 3, 4]);
            await submit.click();
            await page.getByText(/24 hours or less/).waitFor();
            await hour("studyHours").fill("7");
            await predict();
            assert.equal(await page.locator("#form-error").textContent(), "");
            assert.equal(await displayedBand.innerText(), "Medium");
            return "Correcting the hours cleared the error and showed Medium.";
        });
        await check("ST-08", async () => {
            await start(low, "2");
            const result = await predict();
            assert.equal(await displayedBand.innerText(), "Low");
            await verifyPeers(result, low, "Medium");
            await planTab.click();
            await viewPlan.click();
            assert.equal(await chart.locator(".new-plan-band").innerText(), "Medium");
            return "Low showed 10 closest Medium peers and a Medium plan.";
        });
        await check("ST-09", async () => {
            const input = [8.1, 0.3, 5.6, 0.3, 9.7];
            await start(input, "2");
            const result = await predict();
            assert.equal(await displayedBand.innerText(), "Medium");
            await verifyPeers(result, input, "High");
            await planTab.click();
            await viewPlan.click();
            assert.equal(await chart.locator(".new-plan-band").innerText(), "High");
            return "Medium showed 10 closest High peers and a High plan.";
        });
        await check("ST-10", async () => {
            await start(high);
            const result = await predict();
            assert.equal(await displayedBand.innerText(), "High");
            assert.match(await page.locator("#band-message").innerText(), /highest performance band/);
            await verifyPeers(result, high, "High");
            await average.check();
            assert.match(await page.locator("#selected-peer").innerText(), /High band/);
            await planTab.click();
            assert(!(await viewPlan.isVisible()));
            assert.equal(result.refinedPlan, null);
            return "High showed its top-band message and 10 High peers without a higher plan.";
        });
        await check("ST-11", async () => {
            await start(low, "2");
            const result = await predict();
            await page.getByRole("radio", {name: "Peer 10", exact: true}).check();
            assert.match(await page.locator("#selected-peer").innerText(), /Peer 10/);
            const studyRow = page.locator(".habit-row").first();
            const peerHours = result.peers[9].hours[0];
            assert.match(await studyRow.getAttribute("title"), new RegExp(String(Number(peerHours.toFixed(2)))));
            await page.getByRole("radio", {name: "My habits", exact: true}).check();
            assert.equal(await studyRow.locator(".delta").evaluate(bar => bar.style.width), "0%");
            return "Peer 10 could be selected and the original habits could be restored.";
        });
        await check("ST-12", async () => {
            const input = [8.1, 0.3, 5.6, 0.3, 9.7];
            await start(input, "2");
            const result = await predict();
            const neighbors = await verifyPeers(result, input, "High");
            await average.check();
            for (const [index, name] of names.entries()) {
                const calculated = neighbors.reduce((sum, hours) => sum + hours[index], 0) / 10;
                assert(Math.abs(result.gaps[name][2] - (calculated - input[index])) < 1e-9);
            }
            const expected = Number(result.gaps.studyHours[2].toFixed(2));
            const sign = expected < 0 ? "−" : "+";
            assert.equal(await page.locator(".habit-row").first().locator("small").innerText(), sign + Math.abs(expected) + " hrs");
            await page.getByRole("button", {name: "View bar chart"}).click();
            assert.equal(await page.locator("#average-chart-plot .average-chart-bar").count(), 10);
            return "All five averages and gaps matched the independent calculation.";
        });
        await check("ST-13", async () => {
            await start(low, "2");
            const result = await predict();
            await planTab.click();
            await viewPlan.click();
            const reported = await chart.locator("svg").getAttribute("aria-label");
            assert.match(reported, /Study: your hours 5\.80, plan hours 6\.48/);
            const verified = await page.request.post(url + "/api/check-plan", {form: {
                ...Object.fromEntries(names.map((name,index) => [name, String(result.refinedPlan[index])])),
                stressLevel: "2"
            }});
            assert.equal((await verified.json()).predictedBand, "Medium");
            assert(result.refinedPlan.reduce((sum, hours) => sum + hours, 0) <= 24 + 1e-12);
            return "The chart showed study 5.80 to 6.48 h. The plan stayed within 24 h and scored Medium.";
        });
        await check("ST-14", async () => {
            await start([0, 0, 0, 0, 0]);
            await submit.click();
            assert.match(await page.locator("#form-error").innerText(), /at least one activity/);
            assert(!(await displayedBand.isVisible()));
            return "The all-zero routine showed an error and no band.";
        });
        await check("ST-15", async () => {
            await start([24, 0, 0, 0, 0]);
            const result = await predict();
            await average.check();
            assert(result.gaps.studyHours[2] < 0);
            assert.match(await page.locator(".habit-row").first().locator("small").innerText(), /^−/);
            return "24 study hours and zeros in all other hours were accepted. The study gap was negative.";
        });
        await check("ST-16", async () => {
            await start([7.3, 2.6, 7.6, "", 2.1]);
            await submit.click();
            assert(await hour("socialHours").evaluate(input => input.validity.valueMissing));
            await hour("socialHours").fill("4.4");
            const result = await predict();
            assert.equal(result.predictedBand, "Medium");
            assert.equal(result.found, false);
            await planTab.click();
            assert(await page.locator(".builder-highlight").isVisible());
            await page.getByRole("button", {name: "Open sliders"}).click();
            for (const [index, name] of names.entries()) {
                await page.locator("#plan-" + name).evaluate((input,value) => {
                    input.value = String(value);
                    input.dispatchEvent(new Event("input", {bubbles: true}));
                }, high[index]);
            }
            await checkPlan.click();
            await page.getByRole("button", {name: "View new plan"}).click();
            assert.equal(await chart.locator(".current-plan-band").innerText(), "Medium");
            assert.equal(await chart.locator(".new-plan-band").innerText(), "High");
            return "A student fixed a blank field, built a plan after the fallback, and saw Medium → High.";
        });
        await check("ST-20", async () => {
            await start(ordinary);
            await page.route(modelApi, route => route.abort("connectionrefused"));
            await submit.click();
            await page.getByText(/Could not reach/).waitFor();
            assert(!(await displayedBand.isVisible()));
            await page.unroute(modelApi);
            await predict();
            assert.equal(await displayedBand.innerText(), "Medium");
            return "A blocked connection showed an error. Retrying after reconnection worked.";
        });
        await check("ST-21", async () => {
            await start(ordinary);
            await predict();
            await planTab.click();
            await page.getByRole("button", {name: "Open sliders"}).click();
            await checkPlan.click();
            const badges = page.locator(".custom-result .band-tone");
            await page.locator(".custom-result").waitFor();
            assert.deepEqual(await badges.locator("strong").allTextContents(), ["Medium", "Medium"]);
            for (const width of [1280, 1170, 390, 320]) {
                await page.setViewportSize({width, height: 900});
                await page.evaluate(() => new Promise(requestAnimationFrame));
                const fits = await badges.evaluateAll(items => items.every(badge => {
                    const word = document.createRange();
                    word.selectNodeContents(badge.querySelector("strong"));
                    const text = word.getBoundingClientRect();
                    const box = badge.getBoundingClientRect();
                    return text.left >= box.left + 2 && text.right <= box.right - 2;
                }));
                assert(fits, "Medium text extended past a badge at " + width + " px.");
            }
            return "Both Medium labels fit inside their cards at 320, 390, 1170 and 1280 px.";
        });

        await page.setViewportSize({width: 1280, height: 900});
        const cards = [
            [[5.8,0.4,5.7,5.3,6.8],"2"], [[8.1,0.3,5.6,0.3,9.7],"2"],
            [[6.7,0.9,7.4,3.3,5.7],"1"], [[7.6,1.7,6.6,2.6,5.5],"1"], [[7.8,2.2,9.4,1.9,2.7],"1"]
        ];
        for (const [index, [hours, stress]] of cards.entries()) {
            await start(hours, stress);
            const result = await predict();
            await average.check();
            const gap = await page.locator(".habit-row").first().locator("small").innerText();
            await planTab.click();
            await viewPlan.click();
            assert(await chart.locator(".plan-chart svg").isVisible());
            usabilityCards.push({card: "ABCDE"[index], band: result.predictedBand, study: hours[0],
                planStudy: result.refinedPlan[0], gap});
        }
    } finally {
        await browser.close();
    }
    if (reportPath) fs.writeFileSync(reportPath, JSON.stringify({results, usabilityCards}, null, 2) + "\n");
    if (results.some(result => result.status === "Fail")) process.exitCode = 1;
}

run().catch(error => {console.error(error); process.exitCode = 1;});
