function displayRecommendation(container, data, peerComparison = false) {

    container.replaceChildren();

    if (!data ||
        typeof data.recommendation !== "string" ||
        !Number.isInteger(data.peerCount) ||
        data.peerCount < 0 ||
        data.peerCount > 10) {

        throw new Error("Invalid recommendation data");
    }
    if (peerComparison && (!Array.isArray(data.peers) || data.peers.length !== data.peerCount)) {
        throw new Error("The server returned an incomplete peer list.");
    }

    const heading = document.createElement("h3");
    heading.textContent = peerComparison ? "Habit gaps" : "Personalized Recommendations";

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


    const peerCount = document.createElement("p");

    peerCount.textContent =
        "Matched students: " + data.peerCount;

    if (peerComparison) {
        const explanation = document.createElement("p");
        explanation.textContent = "These changes would match the peer average.";
        container.appendChild(explanation);
    } else {
        container.appendChild(target);
        container.appendChild(peerCount);
    }
    container.appendChild(advice);

    // Display the comparison graph.
    const chart = document.createElement("div");
    chart.className = "result-chart";

    renderRecommendationChart(chart, data.gaps);

    container.appendChild(chart);

    if (peerComparison) {
        displayPeerTable(container, data.peers);
    }
}

function displayPeerTable(container, peers) {
    const wrapper = document.createElement("div");
    wrapper.className = "peer-table-wrapper";
    const table = document.createElement("table");
    const caption = document.createElement("caption");
    caption.textContent = "Closest students in the target band (hours per day)";
    table.appendChild(caption);

    const head = document.createElement("thead");
    const headers = document.createElement("tr");
    for (const title of ["Peer", "Band", "Study", "Extracurricular", "Sleep", "Social", "Physical activity"]) {
        const cell = document.createElement("th");
        cell.scope = "col";
        cell.textContent = title;
        headers.appendChild(cell);
    }
    head.appendChild(headers);
    table.appendChild(head);

    const body = document.createElement("tbody");
    peers.forEach((peer, index) => {
        const row = document.createElement("tr");
        const label = document.createElement("th");
        label.scope = "row";
        label.textContent = "Peer " + (index + 1);
        row.appendChild(label);
        for (const value of [peer.band, ...peer.hours]) {
            const cell = document.createElement("td");
            cell.textContent = String(value);
            row.appendChild(cell);
        }
        body.appendChild(row);
    });
    table.appendChild(body);
    wrapper.appendChild(table);
    container.appendChild(wrapper);
}

function clearRecommendation(container) {

    container.replaceChildren();
}

const comparisonHabits = [
    ["studyHours", "Study", "study-hours", 0],
    ["sleepHours", "Sleep", "sleep-hours", 2],
    ["socialHours", "Social time", "social-hours", 3],
    ["extracurricularHours", "Extracurriculars", "extracurricular-hours", 1],
    ["physicalActivityHours", "Physical activity", "physical-activity-hours", 4]
];
const stressNames = ["Low", "Medium", "High"];

function mostCommonStress(peers) {
    const levels = peers.map(peer => peer.stressLevel).filter(level => stressNames[level] !== undefined);
    const counts = [0, 0, 0];
    for (const level of levels) counts[level]++;
    // In a tie, use the tied category of the closest peer.
    return levels.find(level => counts[level] === Math.max(...counts));
}

function comparisonRow(label, fieldId) {
    const row = document.createElement("div");
    row.className = "habit-row";
    row.innerHTML = '<div class="habit-name"></div><div class="habit-track" aria-hidden="true"><i class="base"></i><i class="delta"></i></div><div class="habit-reading"><strong></strong><small></small></div>';
    const icon = document.querySelector('label[for="' + fieldId + '"] svg').cloneNode(true);
    row.firstElementChild.append(icon, label);
    return row;
}

function displayPeerComparison(data, userStress) {
    const peers = data.peers;
    if (!Array.isArray(peers) || peers.length !== data.peerCount || !peers.length) {
        throw new Error("The server returned an incomplete peer list.");
    }

    const bars = document.getElementById("habit-bars");
    const picker = document.getElementById("peer-options");
    bars.replaceChildren();
    picker.querySelectorAll("label").forEach(label => label.remove());
    document.getElementById("peer-icon").replaceChildren(
        document.querySelector('label[for="social-hours"] svg').cloneNode(true)
    );
    const rows = comparisonHabits.map(([key, label, fieldId, index]) => {
        const [current, average] = data.gaps[key];
        const maximum = Math.max(current, ...peers.map(peer => peer.hours[index]));
        const scale = Math.max(2, Math.ceil(maximum / 2) * 2);
        const row = comparisonRow(label, fieldId);
        row.querySelector("strong").textContent = current + " h/day";
        bars.appendChild(row);
        return { row, current, average, scale, index };
    });

    const stressRow = comparisonRow("Stress level", "stress-level");
    stressRow.classList.add("stress-row");
    stressRow.querySelector("small").textContent = "You: " + stressNames[userStress];
    bars.appendChild(stressRow);
    const groupStress = mostCommonStress(peers);
    const averageLabel = "Average of " + peers.length + " peers";
    const comparisonBand = data.targetBand ?? data.predictedBand;
    document.querySelector(".compare-note").textContent = data.targetBand
        ? "Compare your habits with similar students in a higher band to see what changes may help you improve."
        : "You’re already in the highest band. Explore how your routine compares with similar students in High.";
    const options = ["My habits", averageLabel, ...peers.map((peer, index) => "Peer " + (index + 1))];

    function selectPeer(option) {
        const peer = peers[option - 2];
        const name = options[option];
        const comparing = option > 0;
        document.getElementById("selected-peer").textContent =
            comparing ? name + " · " + comparisonBand + " band" : name;
        for (const {row, current, average, scale, index} of rows) {
            const target = comparing ? (peer ? peer.hours[index] : average) : current;
            const difference = Number((target - current).toFixed(2));
            const shared = Math.min(current, target) / scale * 100;
            const delta = row.querySelector(".delta");
            row.querySelector(".base").style.width = shared + "%";
            delta.style.left = shared + "%";
            delta.style.width = Math.abs(target - current) / scale * 100 + "%";
            delta.classList.toggle("decrease", difference < 0);
            const note = row.querySelector("small");
            note.textContent = difference === 0 ? "" : (difference > 0 ? "+" : "−") + Math.abs(difference) + " hrs";
            note.className = difference < 0 ? "less" : "more";
            row.title = name + ": " + Number(target.toFixed(2)) + " h/day";
        }
        const stress = comparing ? (peer ? peer.stressLevel : groupStress) : userStress;
        stressRow.dataset.level = stressNames[stress] || "Unavailable";
        stressRow.querySelector("strong").textContent = stressRow.dataset.level;
        stressRow.querySelector("small").hidden = !comparing;
    }

    options.forEach((option, index) => {
        const label = document.createElement("label");
        const radio = document.createElement("input");
        radio.type = "radio";
        radio.name = "comparison-peer";
        radio.value = String(index);
        radio.checked = index === 0;
        label.append(radio, option);
        picker.appendChild(label);
    });
    picker.onchange = event => selectPeer(Number(event.target.value));
    picker.scrollTop = 0;
    selectPeer(0);

    document.getElementById("open-average-chart").onclick = () => {
        document.getElementById("average-chart-heading").textContent = "My habits vs. " + averageLabel.toLowerCase();
        renderRecommendationChart(document.getElementById("average-chart-plot"), data.gaps);
        document.getElementById("average-chart-stress").textContent =
            "Stress level · You: " + stressNames[userStress] + " · Most common among peers: " +
            (stressNames[groupStress] || "Unavailable");
        document.getElementById("average-chart-dialog").showModal();
    };
}
