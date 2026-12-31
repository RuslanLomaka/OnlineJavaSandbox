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
        "number-of-islands": 3,
        "move-zeroes": [1, 3, 12, 0, 0],
        "rotate-array": [5, 6, 7, 1, 2, 3, 4],
        "product-except-self": [24, 12, 8, 6],
        "reverse-words": "blue is sky the",
        "valid-anagram": true,
        "longest-common-prefix": "fl",
        "contains-duplicate": true,
        "group-anagrams": [["eat", "tea", "ate"], ["tan", "nat"], ["bat"]],
        "longest-consecutive-sequence": 4,
        "evaluate-rpn": 9,
        "daily-temperatures": [1, 1, 4, 2, 1, 1, 0, 0],
        "decode-string": "accaccacc",
        "merge-two-sorted-lists": [1, 1, 2, 3, 4, 4],
        "middle-of-linked-list": 3,
        "remove-nth-from-end": [1, 2, 3, 5],
        "invert-binary-tree": [4, 7, 2, 9, 6, 3, 1],
        "level-order-traversal": [[3], [9, 20], [15, 7]],
        "validate-bst": true,
        "flood-fill": [[2, 2, 2], [2, 2, 0], [2, 0, 1]],
        "course-schedule": true,
        "shortest-path-in-grid": 4,
        "last-stone-weight": 1,
        "top-k-frequent": [1, 2],
        "merge-k-sorted-arrays": [1, 1, 2, 3, 4, 4, 5, 6],
        "insertion-sort": [1, 2, 3, 4, 5, 6],
        "merge-sort": [3, 9, 10, 27, 38, 43, 82],
        "sort-colors": [0, 0, 1, 1, 2, 2],
        "search-insert-position": 1,
        "first-and-last-position": [3, 4],
        "integer-square-root": 2,
        "two-sum-sorted": [2, 3],
        "remove-duplicates-sorted": 5,
        "three-sum": [[-1, -1, 2], [-1, 0, 1]],
        "max-sum-subarray": 9,
        "minimum-size-subarray-sum": 2,
        "longest-repeating-replacement": 4,
        "generate-parentheses": ["((()))", "(()())", "(())()", "()(())", "()()()"],
        "combination-sum": [[2, 2, 3], [7]],
        "climbing-stairs": 13,
        "house-robber": 12,
        "coin-change": 2,
        "best-time-to-buy-sell-stock": 5,
        "jump-game": true,
        "non-overlapping-intervals": 1
    };
    for (const [slug, answer] of Object.entries(expected)) {
        assert.deepEqual(TRACERS[slug]().answer, answer, slug);
    }
    assert.equal(TRACERS.subsets().answer.length, 8);
    assert.equal(TRACERS.permutations().answer.length, 6);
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
    assert.equal(TRACERS["validate-bst"]({ tree: [5, 3, 8, 1, 6] }).answer, false);
    assert.equal(TRACERS["course-schedule"]({ numCourses: 3, prerequisites: [[0, 1], [1, 2], [2, 0]] }).answer, false);
    assert.equal(TRACERS["jump-game"]({ nums: [3, 2, 1, 0, 4] }).answer, false);
    assert.equal(TRACERS["jump-game"]({ nums: [0] }).answer, true);
    assert.equal(TRACERS["integer-square-root"]({ x: 30 }).answer, 5);
    assert.equal(TRACERS["valid-anagram"]({ s: "aab", t: "abb" }).answer, false);
    assert.equal(TRACERS["valid-anagram"]({ s: "a", t: "ab" }).answer, false);
    assert.equal(TRACERS["contains-duplicate"]({ nums: [1, 2, 3] }).answer, false);
    assert.equal(TRACERS["longest-common-prefix"]({ words: ["dog", "racecar", "car"] }).answer, "");
    assert.equal(TRACERS["shortest-path-in-grid"]({ grid: [[0, 1], [1, 0]] }).answer, -1);
    assert.equal(TRACERS["coin-change"]({ coins: [2], amount: 3 }).answer, -1);
    assert.equal(TRACERS["house-robber"]({ houses: [2, 1, 1, 2] }).answer, 4);
    assert.equal(TRACERS["minimum-size-subarray-sum"]({ target: 11, nums: [1, 1, 1] }).answer, 0);
    assert.deepEqual(TRACERS["rotate-array"]({ nums: [1, 2, 3], k: 4 }).answer, [3, 1, 2]);
    assert.deepEqual(TRACERS["sort-colors"]({ colors: [2, 1, 2] }).answer, [1, 2, 2]);
    assert.deepEqual(TRACERS["remove-nth-from-end"]({ values: [1, 2], n: 2 }).answer, [2]);
    assert.deepEqual(TRACERS["decode-string"]({ s: "10[a]" }).answer, "aaaaaaaaaa");
    assert.equal(TRACERS["evaluate-rpn"]({ tokens: ["7", "-2", "/"] }).answer, -3);
    assert.equal(TRACERS["non-overlapping-intervals"]({ intervals: [[1, 10], [2, 3], [4, 5]] }).answer, 1);
    assert.equal(TRACERS["generate-parentheses"]({ n: 4 }).answer.length, 14);
    assert.deepEqual(TRACERS["three-sum"]({ nums: [0, 0, 0, 0] }).answer, [[0, 0, 0]]);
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
