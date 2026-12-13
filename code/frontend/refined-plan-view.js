function getPlanSliderSegments(current, next, maximum) {
    const difference = next - current;
    return {
        shared: Math.min(current, next) / maximum * 100,
        changed: Math.abs(difference) / maximum * 100,
        difference: Math.round(difference * 100) / 100
    };
}

function displayRefinedPlan(container, data, baseline) {
    const template = document.getElementById("plan-template");
    container.replaceChildren(template.content.cloneNode(true));

    const coach = container.querySelector(".plan-coach");
    const message = coach.querySelector(".coach-message");
    const viewSuggestion = coach.querySelector(".view-suggestion");
    const builderChoice = container.querySelector(".plan-builder-choice");
    const toggleBuilder = builderChoice.querySelector(".toggle-builder");
    const builder = container.querySelector(".plan-builder");
    const form = builder.querySelector("form");
    const totalLabel = form.querySelector(".plan-total");
    const status = form.querySelector(".plan-status");
    const customResult = form.querySelector(".custom-result");
    const viewCustom = form.querySelector(".view-custom-plan");
    const check = form.querySelector('button[type="submit"]');
    const comparison = container.querySelector(".plan-comparison");
    const chartHeading = comparison.querySelector("h2");
    const initialStress = form.querySelectorAll('input[name="stressLevel"]')[Number(baseline.get("stressLevel"))];
    initialStress.checked = true;
    const bands = ["Low", "Medium", "High"];
    let revision = 0;
    let chartObserver;

    function showTarget(text, intro) {
        const target = document.createElement("strong");
        target.className = "band-tone band-mention";
        target.dataset.band = data.targetBand;
        target.textContent = data.targetBand + " band";
        text.replaceChildren(intro, target, ".");
    }

    function showBands(section, nextBand) {
        const current = section.querySelector(".current-plan-band");
        const next = section.querySelector(".new-plan-band");
        current.textContent = data.predictedBand;
        current.parentElement.dataset.band = data.predictedBand;
        next.textContent = nextBand;
        next.parentElement.dataset.band = nextBand;
    }

    const builderMessage = builderChoice.querySelector(".builder-message");
    if (data.targetBand) {
        showTarget(builderMessage, "Adjust your habits and see if you can reach the ");
    } else {
        builderMessage.textContent = "Try a different routine and see what band the model predicts.";
    }
    toggleBuilder.addEventListener("click", () => {
        const opening = builder.hidden;
        builder.hidden = !opening;
        toggleBuilder.setAttribute("aria-expanded", String(opening));
        toggleBuilder.querySelector(".toggle-builder-label").textContent = opening ? "Hide sliders" : "Open sliders";
        toggleBuilder.querySelector("[aria-hidden]").textContent = opening ? "↑" : "↓";
        if (opening) {
            if (comparison.dataset.source === "suggestion") {
                chartObserver?.disconnect();
                comparison.hidden = true;
            }
            const reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
            builder.querySelector("h2").focus({preventScroll: true});
            builder.scrollIntoView({behavior: reduced ? "instant" : "smooth", block: "start"});
        }
    });

    const sliders = comparisonHabits.map(([name, label, fieldId]) => {
        const row = document.createElement("div");
        row.className = "plan-slider";
        row.innerHTML = '<label></label><output></output><div class="slider-control"><div class="habit-track" aria-hidden="true"><i class="base"></i><i class="delta"></i></div><input type="range" min="0"></div>';
        const current = Number(baseline.get(name));
        const input = row.querySelector("input");
        input.id = "plan-" + name;
        input.name = name;
        input.max = "24";
        input.step = "any";
        input.value = String(current);
        const title = row.querySelector("label");
        title.htmlFor = input.id;
        title.append(document.querySelector('label[for="' + fieldId + '"] svg').cloneNode(true), label);
        row.querySelector("output").setAttribute("for", input.id);
        form.querySelector(".plan-sliders").appendChild(row);
        return { row, input, current };
    });

    function updateSliders() {
        let total = 0;
        for (const {row, input, current} of sliders) {
            const next = input.valueAsNumber;
            total += next;
            const {shared, changed, difference: change} = getPlanSliderSegments(current, next, Number(input.max));
            const delta = row.querySelector(".delta");
            row.querySelector(".base").style.width = shared + "%";
            delta.style.left = shared + "%";
            delta.style.width = changed + "%";
            delta.classList.toggle("decrease", next < current);

            input.setAttribute("aria-valuetext", next + " hours per day");
            const output = row.querySelector("output");
            output.textContent = next + " hrs";
            if (change !== 0) {
                output.textContent += " (" + (change > 0 ? "+" : "−") + Math.abs(change) + ")";
            }
            output.className = change > 0 ? "more" : change < 0 ? "less" : "";
        }
        form.classList.toggle("over-limit", total - 24 > 1e-12);
        totalLabel.textContent = "Daily total: " + Number(total.toFixed(2)) + " / 24 hrs";
        return total;
    }

    function showComparison(choices, band, custom) {
        chartObserver?.disconnect();
        comparison.classList.remove("chart-in-view");
        comparison.dataset.source = custom ? "custom" : "suggestion";
        chartHeading.textContent = custom ? "Current habits vs. your new plan" : "Current habits vs. the recommended plan";
        showBands(comparison, band);
        const gaps = {};
        for (const [key] of comparisonHabits) {
            const current = Number(baseline.get(key));
            const target = Number(choices.get(key));
            gaps[key] = [current, target, target - current];
        }
        renderRecommendationChart(comparison.querySelector(".plan-chart"), gaps, true);
        comparison.querySelector(".plan-stress-summary").textContent =
            "Stress level · Current: " + stressNames[Number(baseline.get("stressLevel"))] +
            " · Plan: " + stressNames[Number(choices.get("stressLevel"))];
        comparison.hidden = false;
        chartHeading.focus({preventScroll: true});
        if ("IntersectionObserver" in window) {
            chartObserver = new IntersectionObserver(entries => {
                if (entries.some(entry => entry.isIntersecting)) {
                    comparison.classList.add("chart-in-view");
                    chartObserver.disconnect();
                }
            }, {threshold: 0.2});
            chartObserver.observe(comparison);
        } else {
            comparison.classList.add("chart-in-view");
        }
        const reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
        comparison.scrollIntoView({behavior: reduced ? "instant" : "smooth", block: "start"});
    }

    if (data.found) {
        showTarget(message, "Let me show you a plan the model places in the ");
        const suggestion = new URLSearchParams(baseline);
        for (const [key, , , index] of comparisonHabits) {
            suggestion.set(key, data.refinedPlan[index]);
        }
        viewSuggestion.addEventListener("click", () => showComparison(suggestion, data.targetBand, false));
    } else {
        coach.classList.add("coach-unavailable");
        builderChoice.classList.add("builder-highlight");
        viewSuggestion.hidden = true;
        message.textContent = data.targetBand
            ? "I couldn’t find a higher-band plan. Try building your own."
            : "You’re already in the highest band. You can still check a different routine.";
    }

    function clearCustomResult() {
        revision++;
        customResult.hidden = true;
        viewCustom.disabled = true;
        status.textContent = "";
        if (comparison.dataset.source === "custom") {
            chartObserver?.disconnect();
            comparison.hidden = true;
        }
        updateSliders();
    }

    form.addEventListener("input", event => {
        if (event.target.type === "range") {
            event.target.value = String(Math.round(event.target.valueAsNumber * 100) / 100);
        }
        clearCustomResult();
    });

    form.querySelector(".reset-sliders").addEventListener("click", () => {
        for (const {input, current} of sliders) input.value = String(current);
        initialStress.checked = true;
        clearCustomResult();
    });

    form.addEventListener("submit", async event => {
        event.preventDefault();
        const total = updateSliders();
        if (total === 0) {
            status.textContent = "Enter more than 0 hours for at least one activity.";
            return;
        }
        if (total - 24 > 1e-12) {
            status.textContent = "Keep your activities within 24 hours a day.";
            return;
        }
        const choices = new URLSearchParams(new FormData(form));
        const checkedRevision = revision;
        check.disabled = true;
        status.textContent = "Checking your plan…";
        try {
            const response = await fetch("/api/check-plan", {method: "POST", body: choices});
            if (!response.ok) throw new Error(await response.text());
            const {predictedBand} = await response.json();
            if (revision !== checkedRevision) return;
            if (!bands.includes(predictedBand)) throw new Error("The server returned an unexpected band.");
            const improved = bands.indexOf(predictedBand) > bands.indexOf(data.predictedBand);
            showBands(customResult, predictedBand);
            status.textContent = improved ? "The model predicts a higher band for this plan." : "";
            customResult.hidden = false;
            viewCustom.disabled = !improved;
            viewCustom.onclick = improved ? () => showComparison(choices, predictedBand, true) : null;
        } catch (error) {
            if (revision === checkedRevision) {
                status.textContent = error instanceof TypeError
                    ? "Couldn’t reach the server. Try checking your plan again."
                    : error.message;
            }
        } finally {
            check.disabled = false;
        }
    });

    updateSliders();
}

function clearRefinedPlan(container) {
    container.replaceChildren();
}

if (typeof module !== "undefined" && module.exports) {
    module.exports = {getPlanSliderSegments};
}
