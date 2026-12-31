// Unit tests for the Theory tab's animation traces (static/js/theory/tracers.js):
// every trace is well formed, ends with the right answer, and every
// data-viz in a theory fragment names a registered tracer.
import { test } from "node:test";
import assert from "node:assert/strict";
import { readdirSync, readFileSync } from "node:fs";
import { TRACERS } from "../../main/resources/static/js/theory/tracers.js";

const STATES = new Set(["", "active", "compare", "swap", "done", "found", "bad", "dim", "window", "empty"]);
const theoryDir = new URL("../../main/resources/templates/theory/", import.meta.url);

/** Frames the player can draw: captions, rows of cells with known states. */
function assertWellFormed(slug, frames) {
    assert.ok(frames.length >= 2, `${slug}: at least two frames`);
    for (const [i, frame] of frames.entries()) {
        assert.equal(typeof frame.caption, "string", `${slug} frame ${i}: caption`);
        assert.ok(frame.caption.length > 0, `${slug} frame ${i}: non-empty caption`);
        assert.ok(Array.isArray(frame.rows) && frame.rows.length > 0, `${slug} frame ${i}: rows`);
        for (const row of frame.rows) {
            for (const cell of row.cells) {
                assert.equal(typeof cell.text, "string");
                // Islands use "island island-N"; every other state is one word from the list.
                const states = cell.state.split(" ").filter((s) => !/^island(-\d)?$/.test(s));
                states.forEach((s) => assert.ok(STATES.has(s), `${slug} frame ${i}: unknown state "${s}"`));
            }
        }
    }
}

test("every tracer produces well-formed frames", () => {
    for (const [slug, tracer] of Object.entries(TRACERS)) {
        assertWellFormed(slug, tracer());
    }
});

test("default traces end with the right answers", () => {
    const expected = {
        "binary-search": 5,
        "bubble-sort": [1, 2, 4, 5, 8],
        "container-with-most-water": 49,
        "valid-palindrome": true,
        "reverse-linked-list": [5, 4, 3, 2, 1],
        "longest-unique-substring": 3,
        "maximum-subarray": 6,
        "two-sum": [4, 6],
        "valid-parentheses": true,
        "kth-largest-element": 5,
        "binary-tree-max-depth": 3,
        "number-of-islands": 3
    };
    for (const [slug, answer] of Object.entries(expected)) {
        assert.deepEqual(TRACERS[slug]().answer, answer, slug);
    }
    assert.equal(TRACERS.subsets().answer.length, 8);
});

test("traces follow the input they are given", () => {
    assert.equal(TRACERS["binary-search"]({ numbers: [1, 3, 5], target: 4 }).answer, -1);
    assert.equal(TRACERS["valid-palindrome"]({ s: "race a car" }).answer, false);
    assert.equal(TRACERS["valid-parentheses"]({ s: "([)]" }).answer, false);
    assert.equal(TRACERS["valid-parentheses"]({ s: "(((" }).answer, false);
    assert.equal(TRACERS["longest-unique-substring"]({ text: "abba" }).answer, 2);
    assert.equal(TRACERS["longest-unique-substring"]({ text: "tmmzuxt" }).answer, 5);
    assert.equal(TRACERS["maximum-subarray"]({ numbers: [-3, -1, -2] }).answer, -1);
    assert.equal(TRACERS["kth-largest-element"]({ numbers: [3, 2, 3, 1, 2, 4, 5, 5, 6], k: 4 }).answer, 4);
    assert.equal(TRACERS["number-of-islands"]({ grid: ["10", "01"] }).answer, 2);
    assert.deepEqual(TRACERS["two-sum"]({ numbers: [3, 3], target: 6 }).answer, [0, 1]);
});

test("every data-viz in a theory fragment has a tracer and valid input", () => {
    const files = readdirSync(theoryDir).filter((name) => name.endsWith(".html"));
    assert.equal(files.length, Object.keys(TRACERS).length, "one theory file per tracer");
    for (const name of files) {
        const html = readFileSync(new URL(name, theoryDir), "utf8");
        const vizzes = [...html.matchAll(/data-viz="([^"]+)"(?:\s+data-viz-input='([^']*)')?/g)];
        assert.ok(vizzes.length > 0, `${name}: has an animation`);
        for (const [, slug, input] of vizzes) {
            assert.ok(TRACERS[slug], `${name}: no tracer named "${slug}"`);
            const frames = TRACERS[slug](input ? JSON.parse(input) : {});
            assertWellFormed(`${name}/${slug}`, frames);
        }
    }
});
