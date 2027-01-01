// Generic problem page (templates/problem.html):
// - the workspace: Description / Theory tabs, the phone's bottom view tabs
//   (data-view on <main>), and the draggable divider between the panes;
// - the hint toggle, the method-body editor and Run Tests;
// - the discussion post count next to the "Discussion" link.
import { createJavaEditor, editorLog } from "./editor/java-editor.js";
import { renderConsole, responseMessage } from "./console-output.js";

const mainContainer = document.querySelector("main[data-problem-slug]");
const slug = mainContainer.dataset.problemSlug;
const hintButton = document.getElementById("hintButton");
const hintText = document.getElementById("hintText");
const runTestsButton = document.getElementById("runTestsButton");
const formatButton = document.getElementById("formatButton");
const editorHost = document.getElementById("solutionEditor");
const testConsole = document.getElementById("testConsole");
const testStatus = document.getElementById("testStatus");

const showOutput = (text, running = false) =>
    renderConsole(testConsole, text, { status: testStatus, running });

// Shows or hides the problem hint (a [hidden] paragraph).
if (hintButton && hintText) {
    hintButton.addEventListener("click", () => {
        hintText.hidden = !hintText.hidden;
        hintButton.textContent = hintText.hidden ? "Show Hint" : "Hide Hint";
    });
}

// ---------- Description / Theory tabs ----------
// Standard ARIA tabs: click, or Left/Right arrows while a tab has focus.
const tabs = [...document.querySelectorAll(".pane-tab")];
const problemScroll = document.getElementById("problemScroll");

function selectTab(tab, { focus = false } = {}) {
    tabs.forEach((other) => {
        const selected = other === tab;
        other.setAttribute("aria-selected", String(selected));
        other.tabIndex = selected ? 0 : -1;
        document.getElementById(other.getAttribute("aria-controls")).hidden = !selected;
    });
    problemScroll.scrollTop = 0;
    if (focus) {
        tab.focus();
    }
    // Keeps the phone's bottom tabs in step when the view is a problem view.
    if (workspace.dataset.view === "problem" || workspace.dataset.view === "theory") {
        setView(tab.id === "tabTheory" ? "theory" : "problem", { syncTab: false });
    }
}

tabs.forEach((tab, i) => {
    tab.addEventListener("click", () => selectTab(tab));
    tab.addEventListener("keydown", (event) => {
        const step = { ArrowRight: 1, ArrowLeft: -1 }[event.key];
        if (step) {
            event.preventDefault();
            selectTab(tabs[(i + step + tabs.length) % tabs.length], { focus: true });
        }
    });
});

// "Read the theory" links inside the description open the Theory tab.
document.querySelectorAll("[data-open-tab]").forEach((button) => {
    button.addEventListener("click", () => selectTab(document.getElementById(button.dataset.openTab)));
});

// ---------- Phone views (bottom tab bar) ----------
// problem.css shows one pane per data-view value under 900px; on wider
// screens data-view changes nothing visible, both panes stay side by side.
const workspace = document.getElementById("workspace");
const viewButtons = [...document.querySelectorAll(".mobile-tabs [data-view]")];
const resultsDot = document.getElementById("resultsDot");

function setView(view, { syncTab = true } = {}) {
    workspace.dataset.view = view;
    viewButtons.forEach((button) => button.setAttribute("aria-pressed", String(button.dataset.view === view)));
    if (syncTab && (view === "problem" || view === "theory")) {
        selectTab(document.getElementById(view === "theory" ? "tabTheory" : "tabDescription"));
    }
    if (view === "results") {
        resultsDot.hidden = true;
    }
}

viewButtons.forEach((button) => button.addEventListener("click", () => setView(button.dataset.view)));

// ---------- Resizable divider (desktop) ----------
// The left pane's width is a percentage in the --problem-width custom
// property on <main>, mirrored in the divider's data-width and saved in
// localStorage so it survives page loads. Arrow-key steps are announced
// through #paneWidthStatus, a hidden <output> live region (a button has no
// aria-valuenow).
const divider = document.getElementById("paneDivider");
const widthStatus = document.getElementById("paneWidthStatus");
const WIDTH_KEY = "problem.paneWidth";
const clampWidth = (percent) => Math.min(70, Math.max(25, percent));

function setPaneWidth(percent) {
    const width = clampWidth(percent);
    workspace.style.setProperty("--problem-width", `${width}%`);
    divider.dataset.width = String(Math.round(width));
    return width;
}

const savedWidth = Number(localStorage.getItem(WIDTH_KEY));
if (savedWidth) {
    setPaneWidth(savedWidth);
}

divider.addEventListener("pointerdown", (event) => {
    divider.setPointerCapture(event.pointerId);
    workspace.classList.add("is-resizing");
    const bounds = workspace.getBoundingClientRect();
    const move = (moveEvent) => {
        setPaneWidth(((moveEvent.clientX - bounds.left) / bounds.width) * 100);
    };
    const stop = () => {
        workspace.classList.remove("is-resizing");
        localStorage.setItem(WIDTH_KEY, divider.dataset.width);
        divider.removeEventListener("pointermove", move);
        divider.removeEventListener("pointerup", stop);
        divider.removeEventListener("pointercancel", stop);
    };
    divider.addEventListener("pointermove", move);
    divider.addEventListener("pointerup", stop);
    divider.addEventListener("pointercancel", stop);
});

divider.addEventListener("keydown", (event) => {
    const step = { ArrowLeft: -2, ArrowRight: 2 }[event.key];
    if (step) {
        event.preventDefault();
        const width = setPaneWidth(Number(divider.dataset.width) + step);
        localStorage.setItem(WIDTH_KEY, String(width));
        widthStatus.textContent = `Problem pane ${Math.round(width)}% wide`;
    }
});

let editor;

// Runs the user's method body against the problem's hidden tests (server side).
async function runTests() {
    runTestsButton.disabled = true;
    // On a phone the results are a separate view: show it while tests run.
    if (workspace.dataset.view === "code") {
        setView("results");
    }
    showOutput("Running tests...", true);
    try {
        const response = await fetch(`/problems/${encodeURIComponent(slug)}/run`, {
            method: "POST",
            headers: {
                "Content-Type": "text/plain",
                // Required in production: this endpoint is CSRF-protected.
                ...csrfHeaders()
            },
            body: editor.getValue()
        });
        // 401: the login session ran out. 403: it ran out and took the CSRF
        // token with it (a new session gets a new token).
        if (response.status === 401 || response.status === 403) {
            showOutput("Your session has expired. Reload the page and sign in again.");
            return;
        }
        showOutput(await responseMessage(response));
        // A dot on the phone's Results tab when results arrive out of view.
        resultsDot.hidden = workspace.dataset.view === "results";
    } catch (error) {
        showOutput(`Request failed: ${error.message}`);
    } finally {
        runTestsButton.disabled = false;
    }
}

try {
    editor = await createJavaEditor(editorHost, {
        value: editorHost.dataset.starterCode ?? "",
        kind: "methodBody",
        onRun: runTests,
        statusElement: document.getElementById("editorStatus")
    });
    runTestsButton.addEventListener("click", runTests);
    formatButton.addEventListener("click", () => editor.format());
} catch (error) {
    editorLog.error("editor failed to load", error);
    editorHost.textContent = "The code editor failed to load. Please reload the page.";
    runTestsButton.disabled = true;
}

// Shows the number of discussion posts as a small badge in the "Discussion" tab.
const discussionLink = document.getElementById("discussionLink");
if (discussionLink) {
    fetch(`/api/problems/${encodeURIComponent(slug)}/summary`, {
        headers: { Accept: "application/json" }
    })
        .then((response) => (response.ok ? response.json() : null))
        .then((summary) => {
            const badge = document.getElementById("discussionCount");
            if (summary && badge) {
                badge.textContent = String(summary.postCount);
                badge.hidden = false;
            }
        })
        .catch(() => {
            // The count is optional; leave the plain link.
        });
}
