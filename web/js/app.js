const form = document.getElementById("profileForm");
const fields = ["name", "education", "semester", "career", "skills"];

// When the page opens, fill the form with the saved profile
async function loadProfile() {
    const response = await fetch("/api/profile");
    const profile = await response.json();

    for (const field of fields) {
        if (profile[field]) {
            document.getElementById(field).value = profile[field];
        }
    }
}

// When you click Save, send the form to Java
form.addEventListener("submit", async function (event) {
    event.preventDefault(); // stops the page from reloading

    const profile = {};
    for (const field of fields) {
        profile[field] = document.getElementById(field).value;
    }

    const response = await fetch("/api/profile", {
        method: "POST",
        body: JSON.stringify(profile)
    });
    const result = await response.json();

    document.getElementById("message").textContent = result.message;
});

loadProfile();
document.getElementById("analyzeButton").addEventListener("click", async function () {
    const response = await fetch("/api/analyze");
    const result = await response.json();

    if (result.error) {
        document.getElementById("match").textContent = result.error;
        return;
    }

    document.getElementById("match").textContent = result.match + "% match";
    document.getElementById("bar").value = result.match;
    document.getElementById("acquired").textContent = "✅ You have: " + result.acquired.join(", ");
    document.getElementById("missing").textContent = "📌 To learn: " + result.missing.join(", ");
});
async function askAi(type) {
    const box = document.getElementById("aiAnswer");
    box.textContent = "Thinking... please wait ⏳";

    const response = await fetch("/api/ai?type=" + type);
    const result = await response.json();
    box.textContent = result.text;
}
async function uploadResume() {
    const file = document.getElementById("resume").files[0];
    const message = document.getElementById("resumeMessage");

    if (!file) {
        message.textContent = "Please choose a PDF first.";
        return;
    }
    message.textContent = "Reading your resume... ⏳";

    const response = await fetch("/api/resume", { method: "POST", body: file });
    const result = await response.json();

    if (result.skills) {
        document.getElementById("skills").value = result.skills;
    }
    message.textContent = result.message;
}
// Show a "Completed" button for every missing skill
async function showTodo() {
    const response = await fetch("/api/analyze");
    const result = await response.json();
    const box = document.getElementById("todo");
    box.innerHTML = "";
    if (result.error) return;

    for (const skill of result.missing) {
        const button = document.createElement("button");
        button.className = "button";
        button.style.margin = "4px";
        button.textContent = "✔ I learned " + skill;
        button.onclick = function () { completeSkill(skill); };
        box.appendChild(button);
    }
}

// Add the skill to your profile, save it and analyze again
async function completeSkill(skill) {
    const input = document.getElementById("skills");
    input.value = input.value ? input.value + ", " + skill : skill;

    const profile = {};
    for (const field of fields) {
        profile[field] = document.getElementById(field).value;
    }
    await fetch("/api/profile", { method: "POST", body: JSON.stringify(profile) });

    document.getElementById("analyzeButton").click();
}

document.getElementById("analyzeButton").addEventListener("click", showTodo);
async function compareCareers() {
    const response = await fetch("/api/compare");
    const results = await response.json();
    const box = document.getElementById("compare");
    box.innerHTML = "";

    for (const career in results) {
        const r = results[career];
        const item = document.createElement("div");
        item.style.marginTop = "16px";
        item.innerHTML =
            "<b>" + career + ": " + r.match + "%</b><br>" +
            "<progress value='" + r.match + "' max='100' style='width:100%'></progress><br>" +
            "<small>Still need: " + (r.missing.join(", ") || "nothing 🎉") + "</small>";
        box.appendChild(item);
    }
}
// Build the sidebar from the card headings
function buildSidebar() {
    const sidebar = document.createElement("div");
    sidebar.className = "sidebar";
    sidebar.innerHTML = "<span class='logo'>SkillGap AI</span><a href='index.html'>🏠 Home</a>";

    document.querySelectorAll(".form h3").forEach(function (heading, number) {
        heading.id = "section" + number;
        const link = document.createElement("a");
        link.href = "#section" + number;
        link.textContent = heading.textContent;
        sidebar.appendChild(link);
    });

    document.body.prepend(sidebar);
    document.body.classList.add("with-sidebar");
}

buildSidebar();
// Draw a radar chart of your match for each career
async function drawRadar() {
    const response = await fetch("/api/compare");
    const results = await response.json();
    const careers = Object.keys(results);
    const ctx = document.getElementById("radar").getContext("2d");
    ctx.clearRect(0, 0, 420, 340);

    // Finds a point for career number i, at a distance from the centre
    function point(i, distance) {
        const angle = (Math.PI * 2 * i) / careers.length - Math.PI / 2;
        return [210 + distance * Math.cos(angle), 170 + distance * Math.sin(angle)];
    }

    // Draws one closed shape
    function shape(distances) {
        ctx.beginPath();
        distances.forEach(function (d, i) { ctx.lineTo(...point(i, d)); });
        ctx.closePath();
    }

    // Background rings: 25%, 50%, 75%, 100%
    ctx.strokeStyle = "#334155";
    [30, 60, 90, 120].forEach(function (ring) {
        shape(careers.map(function () { return ring; }));
        ctx.stroke();
    });

    // Your scores
    shape(careers.map(function (c) { return results[c].match * 1.2; }));
    ctx.fillStyle = "rgba(34, 211, 238, 0.35)";
    ctx.strokeStyle = "#22d3ee";
    ctx.fill();
    ctx.stroke();

    // Career names
    ctx.fillStyle = "#e2e8f0";
    ctx.font = "13px Segoe UI";
    ctx.textAlign = "center";
    careers.forEach(function (c, i) {
        ctx.fillText(c, ...point(i, 142));
    });
}

document.querySelector("[onclick='compareCareers()']").addEventListener("click", drawRadar);