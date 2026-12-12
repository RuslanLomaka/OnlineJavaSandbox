// Generic problem page: hint toggle, the method-body editor, Run Tests, and
// the discussion post count next to the "Discussion" link.
import { createJavaEditor, editorLog } from "./editor/java-editor.js";
import { renderConsole } from "./console-output.js";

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

// Shows or hides the problem hint.
if (hintButton && hintText) {
    hintButton.addEventListener("click", () => {
        const isHidden = hintText.style.display === "none";
        hintText.style.display = isHidden ? "block" : "none";
        hintButton.textContent = isHidden ? "Hide Hint" : "Show Hint";
    });
}

let editor;

// Runs the user's method body against the problem's hidden tests (server side).
async function runTests() {
    runTestsButton.disabled = true;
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
        const result = await response.text();
        showOutput(response.ok ? result : `Error (${response.status}): ${result}`);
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

// Shows the number of discussion posts next to the "Discussion" link.
const discussionLink = document.getElementById("discussionLink");
if (discussionLink) {
    fetch(`/api/problems/${encodeURIComponent(slug)}/summary`, {
        headers: { Accept: "application/json" }
    })
        .then((response) => (response.ok ? response.json() : null))
        .then((summary) => {
            if (summary) {
                discussionLink.textContent = `💬 Discussion (${summary.postCount})`;
            }
        })
        .catch(() => {
            // The count is optional; leave the plain link.
        });
}
