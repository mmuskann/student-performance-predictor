function displayRecommendation(container, data) {

    container.replaceChildren();

    if (!data ||
        typeof data.recommendation !== "string" ||
        !Number.isInteger(data.peerCount) ||
        data.peerCount < 0 ||
        data.peerCount > 10) {

        throw new Error("Invalid recommendation data");
    }

    const heading = document.createElement("h3");
    heading.textContent = "Personalized Recommendations";

    container.appendChild(heading);

    const advice = document.createElement("p");

    advice.textContent = data.recommendation;
    advice.style.whiteSpace = "pre-line";

    // Handle High-band users and missing peers.
    if (data.peerCount === 0) {

        container.appendChild(advice);
        return;
    }

    const target = document.createElement("p");

    target.textContent =
        "Target GPA band: " + data.targetBand;

    container.appendChild(target);

    const peerCount = document.createElement("p");

    peerCount.textContent =
        "Matched students: " + data.peerCount;

    container.appendChild(peerCount);
    container.appendChild(advice);

    // Display the comparison graph.
    const chart = document.createElement("div");

    renderRecommendationChart(chart, data.gaps);

    container.appendChild(chart);
}

function clearRecommendation(container) {

    container.replaceChildren();
}
