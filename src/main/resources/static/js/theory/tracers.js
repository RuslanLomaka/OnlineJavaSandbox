/*
 * Step-by-step traces for the Theory tab's animations (viz-player.js).
 *
 * Each tracer runs the real algorithm on an input and records a "frame" at
 * every interesting step, so the animation always matches what the code
 * would do. Tracers are pure functions (no DOM), unit-tested with
 * node --test in src/test/js/theory-tracers.test.mjs, which also checks
 * that each trace ends with the right answer.
 *
 * Frame format, rendered by viz-player.js:
 *
 *   {
 *     caption: "What happens in this step, in one or two sentences.",
 *     rows: [{
 *       label: "nums",               // shown left of the row (optional)
 *       kind: "cells" | "bars",      // boxes, or vertical bars sized by value
 *       cells: [{ text: "5", value: 5, state: "active" }],
 *       marks: { 3: "mid" }          // pointer labels under cells, by index
 *     }],
 *     vars: [["lo", 0], ["hi", 9]]   // variable chips under the stage
 *   }
 *
 * Cell states (colours in theory.css): "" normal, "active" being looked at,
 * "compare" second value being compared, "swap" being moved, "done" final,
 * "found" the answer, "bad" a conflict, "dim" no longer considered,
 * "window" inside the current window or range, "empty" a placeholder.
 *
 * Register a tracer under the problem's slug in TRACERS at the bottom;
 * a theory fragment uses it with <div class="viz" data-viz="slug"></div>,
 * optionally with data-viz-input='{"...": ...}' to override the defaults.
 */

/** One cell. */
const cell = (text, state = "", value) => ({ text: String(text), state, value });

/** A row of plain values, each given a state by stateOf(index). */
const row = (label, values, stateOf = () => "", marks = {}, kind = "cells") => ({
    label,
    kind,
    cells: values.map((value, i) => cell(value, stateOf(i), typeof value === "number" ? value : undefined)),
    marks
});

/** Pointer labels; several pointers on one index are joined ("lo hi"). */
const marksOf = (pointers) => {
    const marks = {};
    for (const [name, index] of Object.entries(pointers)) {
        if (index !== null && index !== undefined && index >= 0) {
            marks[index] = marks[index] ? `${marks[index]} ${name}` : name;
        }
    }
    return marks;
};

/** Shown in captions for arrays. */
const list = (values) => `[${values.join(", ")}]`;

// ---------------------------------------------------------------- searching

function binarySearch({ numbers = [2, 5, 8, 12, 16, 23, 38, 56, 72, 91], target = 23 } = {}) {
    const frames = [];
    let lo = 0;
    let hi = numbers.length - 1;
    const snapshot = (caption, mid, found = -1) => frames.push({
        caption,
        rows: [row("numbers", numbers, (i) => {
            if (i === found) return "found";
            if (i < lo || i > hi) return "dim";
            if (i === mid) return "active";
            return "window";
        }, marksOf({ lo, mid, hi }))],
        vars: [["target", target], ["lo", lo], ["hi", hi], ["size", Math.max(0, hi - lo + 1)]]
    });

    snapshot(`Looking for ${target}. The whole array is the search range [lo, hi].`, -1);
    while (lo <= hi) {
        const mid = lo + Math.floor((hi - lo) / 2);
        snapshot(`mid = lo + (hi − lo) / 2 = ${lo} + ${Math.floor((hi - lo) / 2)} = ${mid}. Compare numbers[${mid}] = ${numbers[mid]} with ${target}.`, mid);
        if (numbers[mid] === target) {
            snapshot(`numbers[${mid}] = ${target}: found it at index ${mid}.`, mid, mid);
            frames.answer = mid;
            return frames;
        }
        if (numbers[mid] < target) {
            lo = mid + 1;
            snapshot(`${numbers[mid]} < ${target}, and the array is sorted, so everything left of mid is too small too. Keep the right half: lo = ${lo}.`, -1);
        } else {
            hi = mid - 1;
            snapshot(`${numbers[mid]} > ${target}, so everything right of mid is too big. Keep the left half: hi = ${hi}.`, -1);
        }
    }
    snapshot(`lo > hi: the range is empty, so ${target} is not in the array. Return −1.`, -1);
    frames.answer = -1;
    return frames;
}

// ---------------------------------------------------------------- sorting

function bubbleSort({ numbers = [5, 1, 4, 2, 8] } = {}) {
    const values = [...numbers];
    const frames = [];
    let sortedFrom = values.length; // indexes >= sortedFrom are final
    let comparisons = 0;
    let swaps = 0;
    const snapshot = (caption, stateAt = {}) => frames.push({
        caption,
        rows: [row("numbers", values, (i) => stateAt[i] ?? (i >= sortedFrom ? "done" : ""), {}, "bars")],
        vars: [["comparisons", comparisons], ["swaps", swaps]]
    });

    snapshot(`Start: ${list(values)}. Each pass walks left to right and swaps neighbours that are in the wrong order.`);
    for (let pass = 0; pass < values.length - 1; pass++) {
        let swapped = false;
        for (let j = 0; j + 1 < values.length - pass; j++) {
            comparisons++;
            snapshot(`Pass ${pass + 1}: compare ${values[j]} and ${values[j + 1]}.`, { [j]: "active", [j + 1]: "compare" });
            if (values[j] > values[j + 1]) {
                [values[j], values[j + 1]] = [values[j + 1], values[j]];
                swaps++;
                swapped = true;
                snapshot(`${values[j + 1]} > ${values[j]}, so swap them.`, { [j]: "swap", [j + 1]: "swap" });
            }
        }
        sortedFrom = values.length - pass - 1;
        snapshot(`End of pass ${pass + 1}: the largest remaining value, ${values[sortedFrom]}, has bubbled to index ${sortedFrom} and is final.`);
        if (!swapped) {
            sortedFrom = 0;
            snapshot("No swaps in this pass, so the array is already sorted: stop early.");
            break;
        }
    }
    sortedFrom = 0;
    snapshot(`Sorted: ${list(values)} after ${comparisons} comparisons and ${swaps} swaps.`);
    frames.answer = values;
    return frames;
}

// ---------------------------------------------------------------- two pointers

function containerWithMostWater({ height = [1, 8, 6, 2, 5, 4, 8, 3, 7] } = {}) {
    const frames = [];
    let left = 0;
    let right = height.length - 1;
    let best = 0;
    let bestPair = [-1, -1];
    const snapshot = (caption) => frames.push({
        caption,
        rows: [row("height", height, (i) => {
            if (i === left || i === right) return "active";
            if (i === bestPair[0] || i === bestPair[1]) return "found";
            if (i < left || i > right) return "dim";
            return "";
        }, marksOf({ L: left, R: right }), "bars")],
        vars: [["width", right - left], ["area", (right - left) * Math.min(height[left], height[right])], ["best", best]]
    });

    snapshot("Start with the widest container: the first and the last line.");
    while (left < right) {
        const area = (right - left) * Math.min(height[left], height[right]);
        if (area > best) {
            best = area;
            bestPair = [left, right];
        }
        const shorter = height[left] <= height[right] ? "L" : "R";
        snapshot(`area = (${right} − ${left}) × min(${height[left]}, ${height[right]}) = ${area}. best = ${best}. Move the shorter line (${shorter}): keeping it can only give narrower, no taller containers.`);
        if (height[left] <= height[right]) {
            left++;
        } else {
            right--;
        }
    }
    snapshot(`The pointers met. The largest area is ${best}, between indexes ${bestPair[0]} and ${bestPair[1]}.`);
    frames.answer = best;
    return frames;
}

function validPalindrome({ s = "Taco cat!" } = {}) {
    const chars = [...s]; // code points, not UTF-16 chars
    const frames = [];
    const isAlnum = (c) => /[\p{L}\p{N}]/u.test(c);
    let left = 0;
    let right = chars.length - 1;
    const matched = new Set();
    const snapshot = (caption, bad = -1) => frames.push({
        caption,
        rows: [row("s", chars.map((c) => (c === " " ? "␣" : c)), (i) => {
            if (i === bad) return "bad";
            if (matched.has(i)) return "done";
            if (!isAlnum(chars[i])) return "dim";
            if (i === left || i === right) return "active";
            return "";
        }, marksOf({ L: left, R: right }))],
        vars: [["left", left], ["right", right]]
    });

    snapshot(`"${s}": compare from both ends, skipping anything that is not a letter or digit, ignoring case.`);
    while (left < right) {
        while (left < right && !isAlnum(chars[left])) left++;
        while (left < right && !isAlnum(chars[right])) right--;
        if (left >= right) break;
        const a = chars[left].toLowerCase();
        const b = chars[right].toLowerCase();
        if (a !== b) {
            snapshot(`'${chars[left]}' ≠ '${chars[right]}': not a palindrome.`, left);
            frames.answer = false;
            return frames;
        }
        snapshot(`'${chars[left]}' and '${chars[right]}' match (case ignored). Move both pointers inwards.`);
        matched.add(left).add(right);
        left++;
        right--;
    }
    snapshot("The pointers met without a mismatch: it is a palindrome.");
    frames.answer = true;
    return frames;
}

function reverseLinkedList({ values = [1, 2, 3, 4, 5] } = {}) {
    // Laid out as [∅][link][n0][link][n1]...[n_last][link][∅]. Link cell k
    // sits between position k-1 and position k (k = 0: the left ∅). It shows
    // "→" while node k-1 still points right, "←" as soon as node k has been
    // re-pointed left (node 0 to the left ∅, i.e. null), blank in between.
    const n = values.length;
    const next = values.map((_, i) => (i + 1 < n ? i + 1 : null)); // node index or null
    const reversed = new Set(); // nodes whose next already points left
    const frames = [];
    let prev = null;
    let curr = 0;
    const cells = () => {
        const out = [cell("∅", "empty")];
        for (let k = 0; k <= n; k++) {
            const leftNode = k - 1;
            let arrow = " ";
            if (leftNode >= 0 && !reversed.has(leftNode) && next[leftNode] === k) arrow = "→";
            if (k < n && reversed.has(k)) arrow = "←";
            out.push(cell(arrow, arrow === "←" ? "done" : "empty"));
            if (k < n) {
                out.push(cell(values[k], reversed.has(k) ? "done" : k === curr ? "active" : ""));
            }
        }
        out.push(cell("∅", "empty"));
        return out;
    };
    const pointerMarks = (pointers) => {
        const marks = {};
        for (const [name, node] of Object.entries(pointers)) {
            const index = node === null ? (name === "prev" ? 0 : 2 * n + 2) : 2 + 2 * node;
            marks[index] = marks[index] ? `${marks[index]} ${name}` : name;
        }
        return marks;
    };
    const snapshot = (caption, nextNode) => frames.push({
        caption,
        rows: [{ label: "list", kind: "cells", cells: cells(), marks: pointerMarks({ prev, curr: curr < n ? curr : null, ...(nextNode !== undefined ? { next: nextNode } : {}) }) }],
        vars: [["prev", prev === null ? "null" : values[prev]], ["curr", curr < n ? values[curr] : "null"]]
    });

    snapshot("prev = null, curr = head. Everything left of curr will be reversed, everything from curr on is untouched.");
    while (curr < n) {
        const nextNode = next[curr];
        snapshot(`Save next = curr.next (${nextNode === null ? "null" : values[nextNode]}) before the link is overwritten.`, nextNode);
        next[curr] = prev;
        reversed.add(curr);
        snapshot(`curr.next = prev: node ${values[curr]} now points ${prev === null ? "to null" : `back to ${values[prev]}`}.`, nextNode);
        prev = curr;
        curr = nextNode === null ? n : nextNode;
        snapshot(`Step forward: prev = ${values[prev]}, curr = ${curr < n ? values[curr] : "null"}.`);
    }
    snapshot(`curr is null, so prev (${values[prev]}) is the new head: ${values.slice().reverse().join(" → ")}.`);
    const order = [];
    for (let node = prev; node !== null; node = next[node]) order.push(values[node]);
    frames.answer = order;
    return frames;
}

// ---------------------------------------------------------------- sliding window

function longestUniqueSubstring({ text = "abcabcbb" } = {}) {
    const chars = [...text];
    const frames = [];
    const lastSeen = new Map();
    let left = 0;
    let best = 0;
    let bestRange = [0, -1];
    const snapshot = (caption, right, bad = -1) => frames.push({
        caption,
        rows: [row("text", chars, (i) => {
            if (i === bad) return "bad";
            if (i === right) return "active";
            if (i >= left && i < right) return "window";
            return "";
        }, marksOf({ left, right })),
        row("last seen", [...lastSeen.entries()].map(([c, i]) => `${c}:${i}`))],
        vars: [["window", right >= left ? right - left + 1 : 0], ["best", best]]
    });

    for (let right = 0; right < chars.length; right++) {
        const c = chars[right];
        if (lastSeen.has(c) && lastSeen.get(c) >= left) {
            const repeat = lastSeen.get(c);
            snapshot(`'${c}' is already in the window (index ${repeat}). Move left past it: left = ${repeat + 1}.`, right, repeat);
            left = repeat + 1;
        }
        lastSeen.set(c, right);
        if (right - left + 1 > best) {
            best = right - left + 1;
            bestRange = [left, right];
        }
        snapshot(`Window [${left}, ${right}] = "${chars.slice(left, right + 1).join("")}" has no repeats. Length ${right - left + 1}, best ${best}.`, right);
    }
    frames.push({
        caption: `Done: the longest substring without repeats is "${chars.slice(bestRange[0], bestRange[1] + 1).join("")}", length ${best}.`,
        rows: [row("text", chars, (i) => (i >= bestRange[0] && i <= bestRange[1] ? "found" : ""))],
        vars: [["best", best]]
    });
    frames.answer = best;
    return frames;
}

// ---------------------------------------------------------------- dynamic programming

function maximumSubarray({ numbers = [-2, 1, -3, 4, -1, 2, 1, -5, 4] } = {}) {
    const frames = [];
    const endingHere = [];
    let best = -Infinity;
    let bestEnd = -1;
    let start = 0;
    let bestStart = 0;
    const snapshot = (caption, i, final = false) => frames.push({
        caption,
        rows: [
            row("numbers", numbers, (k) => {
                if (final) return k >= bestStart && k <= bestEnd ? "found" : "dim";
                if (k === i) return "active";
                if (k >= start && k < i) return "window";
                return "";
            }, i >= 0 && !final ? marksOf({ i }) : {}),
            row("best ending here", numbers.map((_, k) => (k < endingHere.length ? endingHere[k] : "")),
                (k) => (k === i ? "active" : k >= endingHere.length ? "empty" : ""))
        ],
        vars: [["current", endingHere.length ? endingHere[endingHere.length - 1] : "–"], ["best", best === -Infinity ? "–" : best]]
    });

    numbers.forEach((x, i) => {
        if (i === 0 || endingHere[i - 1] + x < x) {
            if (i > 0) {
                snapshot(`${endingHere[i - 1]} + ${x} = ${endingHere[i - 1] + x} < ${x}: the run so far only hurts, so start a new run at ${x}.`, i);
            }
            endingHere.push(x);
            start = i;
        } else {
            endingHere.push(endingHere[i - 1] + x);
        }
        if (endingHere[i] > best) {
            best = endingHere[i];
            bestEnd = i;
            bestStart = start;
        }
        snapshot(`best ending at ${i} = max(${x}, ${i === 0 ? "–" : `${endingHere[i - 1]} + ${x}`}) = ${endingHere[i]}. Overall best = ${best}.`, i);
    });
    snapshot(`The best subarray is ${list(numbers.slice(bestStart, bestEnd + 1))} with sum ${best}.`, -1, true);
    frames.answer = best;
    return frames;
}

// ---------------------------------------------------------------- hashing

function twoSum({ numbers = [3, 5, -4, 8, 11, 1, -1, 6], target = 10 } = {}) {
    const frames = [];
    const seen = new Map();
    const snapshot = (caption, i, pair = []) => frames.push({
        caption,
        rows: [
            row("numbers", numbers, (k) => (pair.includes(k) ? "found" : k === i ? "active" : k < i ? "dim" : ""), i >= 0 ? marksOf({ i }) : {}),
            row("seen (value:index)", [...seen.entries()].map(([v, k]) => `${v}:${k}`),
                (k) => (pair.length && [...seen.values()][k] === pair[0] ? "found" : ""))
        ],
        vars: [["target", target], ["need", i >= 0 && i < numbers.length ? target - numbers[i] : "–"]]
    });

    for (let i = 0; i < numbers.length; i++) {
        const need = target - numbers[i];
        if (seen.has(need)) {
            const j = seen.get(need);
            snapshot(`need = ${target} − ${numbers[i]} = ${need}, and ${need} was seen at index ${j}. Answer: [${j}, ${i}].`, i, [j, i]);
            frames.answer = [j, i];
            return frames;
        }
        snapshot(`need = ${target} − ${numbers[i]} = ${need}. Not seen yet, so remember ${numbers[i]} at index ${i}.`, i);
        seen.set(numbers[i], i);
    }
    frames.answer = null;
    return frames;
}

// ---------------------------------------------------------------- stack

function validParentheses({ s = "{[()()]}" } = {}) {
    const chars = [...s];
    const frames = [];
    const stack = [];
    const partner = { ")": "(", "]": "[", "}": "{" };
    const snapshot = (caption, i, bad = false) => frames.push({
        caption,
        rows: [
            row("s", chars, (k) => (k === i ? (bad ? "bad" : "active") : k < i ? "dim" : ""), i >= 0 && i < chars.length ? marksOf({ i }) : {}),
            row("stack (top →)", stack.length ? stack : ["empty"], (k) => (!stack.length ? "empty" : k === stack.length - 1 ? "window" : ""))
        ],
        vars: [["depth", stack.length]]
    });

    snapshot(`"${s}": push every opening bracket; every closing bracket must match the top of the stack.`, -1);
    for (let i = 0; i < chars.length; i++) {
        const c = chars[i];
        if ("([{".includes(c)) {
            stack.push(c);
            snapshot(`'${c}' opens: push it.`, i);
        } else if (stack.length && stack[stack.length - 1] === partner[c]) {
            stack.pop();
            snapshot(`'${c}' closes the '${partner[c]}' on top: pop it.`, i);
        } else {
            snapshot(stack.length
                ? `'${c}' does not match the top '${stack[stack.length - 1]}': invalid.`
                : `'${c}' closes, but the stack is empty: invalid.`, i, true);
            frames.answer = false;
            return frames;
        }
    }
    const valid = stack.length === 0;
    snapshot(valid ? "End of string and the stack is empty: every bracket was closed in order. Valid."
        : `End of string, but ${stack.length} bracket(s) never closed: invalid.`, chars.length, !valid);
    frames.answer = valid;
    return frames;
}

// ---------------------------------------------------------------- heap

function kthLargest({ numbers = [3, 2, 1, 5, 6, 4], k = 2 } = {}) {
    const frames = [];
    const heap = []; // binary min-heap, heap[0] is the smallest
    const up = (i) => {
        while (i > 0) {
            const parent = (i - 1) >> 1;
            if (heap[parent] <= heap[i]) break;
            [heap[parent], heap[i]] = [heap[i], heap[parent]];
            i = parent;
        }
    };
    const down = (i) => {
        for (;;) {
            const l = 2 * i + 1;
            const r = l + 1;
            let smallest = i;
            if (l < heap.length && heap[l] < heap[smallest]) smallest = l;
            if (r < heap.length && heap[r] < heap[smallest]) smallest = r;
            if (smallest === i) return;
            [heap[smallest], heap[i]] = [heap[i], heap[smallest]];
            i = smallest;
        }
    };
    const snapshot = (caption, i, heapState = () => "") => frames.push({
        caption,
        rows: [
            row("numbers", numbers, (x) => (x === i ? "active" : x < i ? "dim" : ""), i >= 0 && i < numbers.length ? marksOf({ i }) : {}),
            row(`min-heap (size ≤ ${k})`, heap.length ? heap : ["empty"], (x) => (!heap.length ? "empty" : heapState(x)), heap.length ? { 0: "top" } : {})
        ],
        vars: [["k", k], ["heap size", heap.length]]
    });

    snapshot(`Keep the ${k} largest values seen so far in a min-heap. Its top is the smallest of them: the ${k}th largest so far.`, -1);
    numbers.forEach((x, i) => {
        heap.push(x);
        up(heap.length - 1);
        snapshot(`Add ${x}. The heap moves the smallest value to the top.`, i);
        if (heap.length > k) {
            const removed = heap[0];
            snapshot(`The heap has ${heap.length} > ${k} values: the top, ${removed}, cannot be among the ${k} largest. Remove it.`, i, (x2) => (x2 === 0 ? "bad" : ""));
            heap[0] = heap[heap.length - 1];
            heap.pop();
            down(0);
        }
    });
    snapshot(`All values seen. The top of the heap, ${heap[0]}, is the ${k}th largest.`, numbers.length, (x) => (x === 0 ? "found" : ""));
    frames.answer = heap[0];
    return frames;
}

// ---------------------------------------------------------------- backtracking

function subsets({ nums = [1, 2, 3] } = {}) {
    const frames = [];
    let result = [[]];
    const show = (s) => `[${s.join(",")}]`;
    const snapshot = (caption, i, fresh = 0) => frames.push({
        caption,
        rows: [
            row("nums", nums, (k) => (k === i ? "active" : k < i ? "done" : ""), i >= 0 && i < nums.length ? marksOf({ i }) : {}),
            row("subsets", result.map(show), (k) => (k >= result.length - fresh ? "found" : ""))
        ],
        vars: [["count", result.length], ["2^i", 2 ** Math.max(0, Math.min(i, nums.length))]]
    });

    snapshot("Start with one subset: the empty one. Each new number doubles the list.", -1);
    nums.forEach((x, i) => {
        const added = result.map((s) => [...s, x]);
        result = [...result, ...added];
        snapshot(`Take every subset so far and add ${x} to a copy of it: ${added.map(show).join(" ")}. ${result.length / 2} → ${result.length} subsets.`, i, added.length);
    });
    snapshot(`Done: ${result.length} = 2^${nums.length} subsets, from [] to ${show(nums)}.`, nums.length);
    frames.answer = result;
    return frames;
}

// ---------------------------------------------------------------- trees

function binaryTreeMaxDepth({ tree = [3, 9, 20, null, null, 15, 7] } = {}) {
    // Level-order array → node ids; drawn as one row per level, 2^level slots.
    const levels = [];
    for (let level = 0, start = 0; start < tree.length; level++, start += 2 ** (level - 1)) {
        levels.push(tree.slice(start, start + 2 ** level));
    }
    const at = (level, pos) => (levels[level] ? levels[level][pos] : undefined);
    const depthOf = {};
    const frames = [];
    const stack = [];
    const snapshot = (caption, current) => frames.push({
        caption,
        rows: levels.map((values, level) => ({
            label: `depth ${level + 1}`,
            kind: "cells",
            cells: Array.from({ length: 2 ** level }, (_, pos) => {
                const v = values[pos];
                const key = `${level}:${pos}`;
                if (v === null || v === undefined) return cell("·", "empty");
                if (key === current) return cell(v, "active");
                if (key in depthOf) return cell(v, "done");
                if (stack.includes(key)) return cell(v, "window");
                return cell(v, "");
            }),
            marks: Object.fromEntries(Array.from({ length: 2 ** level }, (_, pos) => [pos, `${level}:${pos}` in depthOf ? `d=${depthOf[`${level}:${pos}`]}` : ""]).filter(([, m]) => m))
        })),
        vars: [["call stack", stack.length]]
    });

    const visit = (level, pos) => {
        const v = at(level, pos);
        if (v === null || v === undefined) return 0;
        const key = `${level}:${pos}`;
        stack.push(key);
        snapshot(`Visit ${v}: first find the depth of its left and right subtrees.`, key);
        const left = visit(level + 1, 2 * pos);
        const right = visit(level + 1, 2 * pos + 1);
        depthOf[key] = 1 + Math.max(left, right);
        stack.pop();
        snapshot(`depth(${v}) = 1 + max(${left}, ${right}) = ${depthOf[key]}.${left === 0 && right === 0 ? " A leaf: both children are null (depth 0)." : ""}`, key);
        return depthOf[key];
    };
    const answer = visit(0, 0);
    snapshot(`The root's depth is the answer: ${answer}.`, null);
    frames.answer = answer;
    return frames;
}

// ---------------------------------------------------------------- graphs

function numberOfIslands({ grid = ["11000", "11000", "00100", "00011"] } = {}) {
    const cells2d = grid.map((line) => [...line]);
    const rows = cells2d.length;
    const cols = cells2d[0].length;
    const island = cells2d.map((line) => line.map(() => 0)); // island number, 0 = none yet
    const frames = [];
    let count = 0;
    const snapshot = (caption, current = null) => frames.push({
        caption,
        rows: cells2d.map((line, r) => ({
            label: r === 0 ? "grid" : "",
            kind: "cells",
            cells: line.map((c, col) => {
                if (current && current[0] === r && current[1] === col) return cell(island[r][col] || c, "active");
                if (island[r][col]) return cell(island[r][col], `island island-${(island[r][col] - 1) % 4}`);
                return c === "1" ? cell("1", "") : cell("0", "empty");
            }),
            marks: {}
        })),
        vars: [["islands", count]]
    });

    snapshot("Scan the grid row by row. A '1' that belongs to no island yet starts a new one.");
    for (let r = 0; r < rows; r++) {
        for (let c = 0; c < cols; c++) {
            if (cells2d[r][c] !== "1" || island[r][c]) continue;
            count++;
            snapshot(`(${r}, ${c}) is new land: island #${count}. Flood-fill everything connected to it.`, [r, c]);
            const queue = [[r, c]];
            island[r][c] = count;
            while (queue.length) {
                const [y, x] = queue.shift();
                for (const [dy, dx] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {
                    const ny = y + dy;
                    const nx = x + dx;
                    if (ny >= 0 && ny < rows && nx >= 0 && nx < cols && cells2d[ny][nx] === "1" && !island[ny][nx]) {
                        island[ny][nx] = count;
                        queue.push([ny, nx]);
                    }
                }
            }
            snapshot(`Island #${count} fully marked (up, down, left, right only; diagonals don't connect).`);
        }
    }
    snapshot(`Scan finished: ${count} island${count === 1 ? "" : "s"}.`);
    frames.answer = count;
    return frames;
}

// ---------------------------------------------------------------- shared helpers (trees, grids)

/** A row that shows a placeholder cell when there are no values. */
const rowOrEmpty = (label, values, stateOf = () => "", marks = {}, kind = "cells") =>
    (values.length ? row(label, values, stateOf, marks, kind) : row(label, ["empty"], () => "empty"));

/**
 * Rows for a binary tree stored in heap layout: the children of index i are
 * at 2i + 1 and 2i + 2, null for a missing node. One row per level.
 */
const treeRows = (nodes, stateOf = () => "", markOf = () => "") => {
    const rows = [];
    for (let level = 0; 2 ** level - 1 < nodes.length; level++) {
        const start = 2 ** level - 1;
        const cells = [];
        const marks = {};
        for (let pos = 0; pos < 2 ** level; pos++) {
            const v = nodes[start + pos];
            cells.push(v === null || v === undefined ? cell("·", "empty") : cell(v, stateOf(start + pos)));
            const mark = markOf(start + pos);
            if (mark) marks[pos] = mark;
        }
        rows.push({ label: `level ${level}`, kind: "cells", cells, marks });
    }
    return rows;
};

/** One row per grid line; stateOf(r, c) colours a cell. */
const gridRows = (grid, stateOf = () => "", label = "grid", textOf = (v) => v) =>
    grid.map((line, r) => ({
        label: r === 0 ? label : "",
        kind: "cells",
        cells: line.map((v, c) => cell(textOf(v, r, c), stateOf(r, c))),
        marks: {}
    }));

// ---------------------------------------------------------------- arrays

function moveZeroes({ nums = [0, 1, 0, 3, 12] } = {}) {
    const values = [...nums];
    const frames = [];
    let w = 0;
    const snapshot = (caption, i) => frames.push({
        caption,
        rows: [row("nums", values, (k) => (k === i ? "active" : k < w ? "done" : ""), marksOf({ i, w }))],
        vars: [["w (next write)", w]]
    });
    snapshot("i reads every value; w marks where the next non-zero value goes.", -1);
    for (let i = 0; i < values.length; i++) {
        if (values[i] === 0) {
            snapshot(`nums[${i}] is 0: skip it. w stays at ${w}.`, i);
        } else {
            values[w] = values[i];
            w++;
            snapshot(`nums[${i}] = ${values[w - 1]} is not 0: copy it to index ${w - 1}, then w = ${w}.`, i);
        }
    }
    for (let k = w; k < values.length; k++) values[k] = 0;
    w = values.length;
    snapshot(`Every non-zero value is in place, in its original order. Fill the rest with 0: ${list(values)}.`, -1);
    frames.answer = values;
    return frames;
}

function rotateArray({ nums = [1, 2, 3, 4, 5, 6, 7], k = 3 } = {}) {
    const values = [...nums];
    const n = values.length;
    const frames = [];
    const shift = n === 0 ? 0 : k % n;
    let range = [-1, -1];
    const snapshot = (caption, lo = -1, hi = -1) => frames.push({
        caption,
        rows: [row("nums", values, (i) => (i === lo || i === hi ? "swap" : i >= range[0] && i <= range[1] ? "window" : ""), marksOf({ lo, hi }))],
        vars: [["k mod n", shift]]
    });
    snapshot(`Rotate right by ${k}. ${k} mod ${n} = ${shift}, so the last ${shift} values must move to the front.`);
    const steps = [[0, n - 1, "Reverse the whole array"], [0, shift - 1, `Reverse the first ${shift}`], [shift, n - 1, `Reverse the last ${n - shift}`]];
    for (const [from, to, what] of steps) {
        range = [from, to];
        snapshot(`${what} (indexes ${from}..${to}).`);
        for (let lo = from, hi = to; lo < hi; lo++, hi--) {
            [values[lo], values[hi]] = [values[hi], values[lo]];
            snapshot(`Swap indexes ${lo} and ${hi}.`, lo, hi);
        }
    }
    range = [-1, -1];
    snapshot(`Done: ${list(values)}.`);
    frames.answer = values;
    return frames;
}

function productExceptSelf({ nums = [1, 2, 3, 4] } = {}) {
    const n = nums.length;
    const answer = new Array(n).fill("?");
    const frames = [];
    const snapshot = (caption, i, vars) => frames.push({
        caption,
        rows: [
            row("nums", nums, (k) => (k === i ? "active" : "")),
            row("answer", answer, (k) => (k === i ? "found" : answer[k] === "?" ? "empty" : ""), marksOf({ i }))
        ],
        vars
    });
    let left = 1;
    snapshot("Pass 1, left to right: store the product of everything left of i.", -1, [["left", left]]);
    for (let i = 0; i < n; i++) {
        answer[i] = left;
        snapshot(`answer[${i}] = product of the values left of ${i} = ${left}. Then left = ${left} × ${nums[i]} = ${left * nums[i]}.`, i, [["left", left]]);
        left *= nums[i];
    }
    let right = 1;
    snapshot("Pass 2, right to left: multiply in the product of everything right of i.", -1, [["right", right]]);
    for (let i = n - 1; i >= 0; i--) {
        const before = answer[i];
        answer[i] = before * right;
        snapshot(`answer[${i}] = ${before} × ${right} = ${answer[i]}. Then right = ${right} × ${nums[i]} = ${right * nums[i]}.`, i, [["right", right]]);
        right *= nums[i];
    }
    snapshot(`Done without dividing: ${list(answer)}.`, -1, []);
    frames.answer = answer;
    return frames;
}

// ---------------------------------------------------------------- strings

function reverseWords({ s = "  the sky is blue " } = {}) {
    const chars = [...s];
    const words = [];
    const frames = [];
    let i = chars.length - 1;
    const snapshot = (caption, from = -1, to = -1) => frames.push({
        caption,
        rows: [
            row("s", chars.map((c) => (c === " " ? "␣" : c)), (k) => (k >= from && k <= to ? "active" : k > i ? "dim" : ""), marksOf({ i })),
            rowOrEmpty("result", words)
        ],
        vars: [["words", words.length]]
    });
    snapshot("Scan from the end. Skip spaces; a non-space character is the end of a word.");
    while (i >= 0) {
        while (i >= 0 && chars[i] === " ") i--;
        if (i < 0) break;
        const end = i;
        while (i >= 0 && chars[i] !== " ") i--;
        words.push(chars.slice(i + 1, end + 1).join(""));
        snapshot(`Found "${words[words.length - 1]}" at ${i + 1}..${end}. Append it${words.length > 1 ? " after a single space" : ""}.`, i + 1, end);
    }
    const answer = words.join(" ");
    snapshot(`Only spaces are left. Result: "${answer}".`);
    frames.answer = answer;
    return frames;
}

function validAnagram({ s = "anagram", t = "nagaram" } = {}) {
    const frames = [];
    const counts = new Map();
    const letters = [...new Set([...s, ...t])].sort((a, b) => a.localeCompare(b));
    letters.forEach((c) => counts.set(c, 0));
    const snapshot = (caption, si = -1, ti = -1, bad = null) => frames.push({
        caption,
        rows: [
            row("s", [...s], (k) => (k === si ? "active" : k < si || si === -2 ? "dim" : "")),
            row("t", [...t], (k) => (k === ti ? "active" : k < ti || ti === -2 ? "dim" : "")),
            row("count", letters.map((c) => `${c}:${counts.get(c)}`), (k) => (letters[k] === bad ? "bad" : counts.get(letters[k]) === 0 ? "done" : "window"))
        ],
        vars: [["|s|", s.length], ["|t|", t.length]]
    });
    if (s.length !== t.length) {
        snapshot(`The lengths differ (${s.length} and ${t.length}), so they can't be anagrams.`);
        frames.answer = false;
        return frames;
    }
    snapshot("Same length. Count +1 for every letter of s.");
    [...s].forEach((c, k) => {
        counts.set(c, counts.get(c) + 1);
        snapshot(`s[${k}] = '${c}': count of ${c} is now ${counts.get(c)}.`, k);
    });
    [...t].forEach((c, k) => {
        counts.set(c, counts.get(c) - 1);
        snapshot(`t[${k}] = '${c}': count of ${c} goes down to ${counts.get(c)}.`, -2, k);
    });
    const bad = letters.find((c) => counts.get(c) !== 0) ?? null;
    snapshot(bad === null ? "Every count is back to 0: t uses exactly the letters of s. Anagram!" : `The count of ${bad} is ${counts.get(bad)}, not 0: not an anagram.`, -2, -2, bad);
    frames.answer = bad === null;
    return frames;
}

function longestCommonPrefix({ words = ["flower", "flow", "flight"] } = {}) {
    const frames = [];
    let prefix = "";
    const snapshot = (caption, col, bad = -1) => frames.push({
        caption,
        rows: [
            ...words.map((w, r) => row(`word ${r}`, [...w], (k) => (k < prefix.length ? "found" : k === col ? (r === bad ? "bad" : "active") : ""))),
            rowOrEmpty("prefix", [...prefix], () => "found")
        ],
        vars: [["column", col < 0 ? "–" : col]]
    });
    if (words.length === 0) {
        frames.push({ caption: "No words, so the prefix is empty.", rows: [row("prefix", ["empty"], () => "empty")], vars: [] });
        frames.push({ caption: "Result: \"\".", rows: [row("prefix", ["empty"], () => "empty")], vars: [] });
        frames.answer = "";
        return frames;
    }
    snapshot("Compare the words column by column, using the first word as the reference.", -1);
    const first = words[0];
    for (let i = 0; i < first.length; i++) {
        const c = first[i];
        const bad = words.findIndex((w) => i >= w.length || w[i] !== c);
        if (bad >= 0) {
            snapshot(`Column ${i}: word ${bad} ${i >= words[bad].length ? "has no character here" : `has '${words[bad][i]}', not '${c}'`}. Stop.`, i, bad);
            snapshot(`The longest common prefix is "${prefix}".`, -1);
            frames.answer = prefix;
            return frames;
        }
        snapshot(`Column ${i}: every word has '${c}'.`, i);
        prefix += c;
    }
    snapshot(`The whole first word is shared: "${prefix}".`, -1);
    frames.answer = prefix;
    return frames;
}

// ---------------------------------------------------------------- hashing

function containsDuplicate({ nums = [3, 1, 4, 1, 5] } = {}) {
    const frames = [];
    const seen = new Set();
    const snapshot = (caption, i, dup = false) => frames.push({
        caption,
        rows: [
            row("nums", nums, (k) => (k === i ? (dup ? "found" : "active") : k < i ? "dim" : ""), marksOf({ i })),
            rowOrEmpty("seen", [...seen], (k) => (dup && [...seen][k] === nums[i] ? "found" : ""))
        ],
        vars: [["set size", seen.size]]
    });
    snapshot("Walk through nums, remembering every value in a hash set.", -1);
    for (let i = 0; i < nums.length; i++) {
        if (seen.has(nums[i])) {
            snapshot(`${nums[i]} is already in the set: a duplicate. Return true.`, i, true);
            frames.answer = true;
            return frames;
        }
        seen.add(nums[i]);
        snapshot(`${nums[i]} is new: add it to the set.`, i);
    }
    snapshot("Every value was new: no duplicates. Return false.", nums.length);
    frames.answer = false;
    return frames;
}

function groupAnagrams({ words = ["eat", "tea", "tan", "ate", "nat", "bat"] } = {}) {
    const frames = [];
    const groups = new Map();
    const snapshot = (caption, i, key = null) => frames.push({
        caption,
        rows: [
            row("words", words, (k) => (k === i ? "active" : k < i ? "dim" : "")),
            ...(groups.size ? [...groups].map(([g, members]) => row(`key ${g}`, members, () => (g === key ? "found" : ""))) : [row("groups", ["empty"], () => "empty")])
        ],
        vars: [["groups", groups.size]]
    });
    snapshot("Sort each word's letters to get its key; anagrams share a key.", -1);
    words.forEach((w, i) => {
        const key = [...w].sort((a, b) => a.localeCompare(b)).join("");
        const isNew = !groups.has(key);
        if (isNew) groups.set(key, []);
        groups.get(key).push(w);
        snapshot(`"${w}" sorted is "${key}". ${isNew ? "New key: start a group." : "That key exists: join its group."}`, i, key);
    });
    const answer = [...groups.values()];
    snapshot(`${answer.length} group${answer.length === 1 ? "" : "s"}, one per key.`, words.length);
    frames.answer = answer;
    return frames;
}

function longestConsecutiveSequence({ nums = [100, 4, 200, 1, 3, 2] } = {}) {
    const frames = [];
    const set = new Set(nums);
    const values = [...set];
    let best = 0;
    let run = [];
    const snapshot = (caption, i) => frames.push({
        caption,
        rows: [
            row("set", values, (k) => (run.includes(values[k]) ? "found" : k === i ? "active" : "")),
            rowOrEmpty("run", run, () => "window")
        ],
        vars: [["best", best]]
    });
    snapshot("Put every value in a set. Only count from values whose predecessor is missing.", -1);
    values.forEach((v, i) => {
        run = [];
        if (set.has(v - 1)) {
            snapshot(`${v - 1} is in the set, so ${v} is not the start of a run. Skip it.`, i);
            return;
        }
        run = [v];
        while (set.has(run[run.length - 1] + 1)) run.push(run[run.length - 1] + 1);
        best = Math.max(best, run.length);
        snapshot(`${v - 1} is missing, so ${v} starts a run: ${run.join(", ")} (length ${run.length}).`, i);
    });
    run = [];
    snapshot(`The longest run has length ${best}.`, -1);
    frames.answer = best;
    return frames;
}

// ---------------------------------------------------------------- stacks

function evaluateRpn({ tokens = ["2", "1", "+", "3", "*"] } = {}) {
    const frames = [];
    const stack = [];
    const snapshot = (caption, i) => frames.push({
        caption,
        rows: [
            row("tokens", tokens, (k) => (k === i ? "active" : k < i ? "dim" : ""), marksOf({ i })),
            rowOrEmpty("stack (top →)", stack, (k) => (k === stack.length - 1 ? "window" : ""))
        ],
        vars: [["stack size", stack.length]]
    });
    snapshot("Numbers go on the stack; an operator combines the top two values.", -1);
    tokens.forEach((t, i) => {
        if (["+", "-", "*", "/"].includes(t)) {
            const right = stack.pop();
            const left = stack.pop();
            const value = t === "+" ? left + right : t === "-" ? left - right : t === "*" ? left * right : Math.trunc(left / right);
            stack.push(value);
            snapshot(`'${t}': pop ${right} (right) and ${left} (left), push ${left} ${t} ${right} = ${value}.`, i);
        } else {
            stack.push(Number(t));
            snapshot(`${t} is a number: push it.`, i);
        }
    });
    snapshot(`One value is left on the stack: ${stack[0]}.`, tokens.length);
    frames.answer = stack[0];
    return frames;
}

function dailyTemperatures({ temperatures = [73, 74, 75, 71, 69, 72, 76, 73] } = {}) {
    const frames = [];
    const answer = temperatures.map(() => "?");
    const waiting = [];
    const snapshot = (caption, day, popped = -1) => frames.push({
        caption,
        rows: [
            row("temp", temperatures, (k) => (k === day ? "active" : k === popped ? "found" : waiting.includes(k) ? "window" : ""), marksOf({ day }), "bars"),
            row("wait", answer, (k) => (answer[k] === "?" ? "empty" : k === popped ? "found" : "")),
            rowOrEmpty("stack (days)", waiting, (k) => (k === waiting.length - 1 ? "window" : ""))
        ],
        vars: [["waiting", waiting.length]]
    });
    snapshot("The stack holds days still waiting for a warmer day, coldest on top.", -1);
    temperatures.forEach((t, day) => {
        while (waiting.length && temperatures[waiting[waiting.length - 1]] < t) {
            const earlier = waiting.pop();
            const waited = day - earlier;
            answer[earlier] = waited;
            const unit = waited === 1 ? "day" : "days";
            snapshot(`${t} > ${temperatures[earlier]}: day ${earlier} waited ${day} − ${earlier} = ${waited} ${unit}. Pop it.`, day, earlier);
        }
        waiting.push(day);
        snapshot(`Day ${day} (${t}) starts waiting: push it.`, day);
    });
    waiting.forEach((d) => { answer[d] = 0; });
    snapshot(`Days still on the stack never get a warmer day: 0. Result ${list(answer)}.`, -1);
    frames.answer = answer;
    return frames;
}

function decodeString({ s = "3[a2[c]]" } = {}) {
    const frames = [];
    const stack = [];
    let current = "";
    let k = 0;
    const snapshot = (caption, i) => frames.push({
        caption,
        rows: [
            row("s", [...s], (j) => (j === i ? "active" : j < i ? "dim" : ""), marksOf({ i })),
            rowOrEmpty("stack", stack.map(([count, text]) => `${count}×"${text}"`), (j) => (j === stack.length - 1 ? "window" : "")),
            row("current", [`"${current}"`])
        ],
        vars: [["k", k]]
    });
    snapshot("Digits build the count k; '[' saves the outer text and k; ']' repeats the inner text.", -1);
    [...s].forEach((c, i) => {
        if (c >= "0" && c <= "9") {
            k = k * 10 + Number(c);
            snapshot(`Digit ${c}: k = ${k}.`, i);
        } else if (c === "[") {
            stack.push([k, current]);
            const saved = current;
            const count = k;
            current = "";
            k = 0;
            snapshot(`'[': save the outer text "${saved}" with count ${count}, and start a new, empty inner text.`, i);
        } else if (c === "]") {
            const [count, outer] = stack.pop();
            const inner = current;
            current = outer + inner.repeat(count);
            snapshot(`']': repeat "${inner}" ${count} times and append it to "${outer}": "${current}".`, i);
        } else {
            current += c;
            snapshot(`Letter '${c}': append it: "${current}".`, i);
        }
    });
    snapshot(`Decoded: "${current}".`, s.length);
    frames.answer = current;
    return frames;
}

// ---------------------------------------------------------------- linked lists

function mergeTwoSortedLists({ first = [1, 2, 4], second = [1, 3, 4] } = {}) {
    const frames = [];
    let i = 0;
    let j = 0;
    const merged = [];
    const snapshot = (caption, pick = "") => frames.push({
        caption,
        rows: [
            rowOrEmpty("first", first, (k) => (k < i ? "dim" : k === i ? (pick === "first" ? "found" : "active") : ""), marksOf({ front: i < first.length ? i : -1 })),
            rowOrEmpty("second", second, (k) => (k < j ? "dim" : k === j ? (pick === "second" ? "found" : "active") : ""), marksOf({ front: j < second.length ? j : -1 })),
            rowOrEmpty("merged", merged, (k) => (k === merged.length - 1 && pick ? "found" : "done"))
        ],
        vars: [["merged", merged.length]]
    });
    snapshot("Both lists are sorted, so the smallest remaining value is at one of the two fronts.");
    while (i < first.length && j < second.length) {
        if (first[i] <= second[j]) {
            merged.push(first[i]);
            snapshot(`${first[i]} ≤ ${second[j]}: link the front of the first list onto the result.`, "first");
            i++;
        } else {
            merged.push(second[j]);
            snapshot(`${second[j]} < ${first[i]}: link the front of the second list onto the result.`, "second");
            j++;
        }
    }
    const rest = i < first.length ? first.slice(i) : second.slice(j);
    i = first.length;
    j = second.length;
    merged.push(...rest);
    snapshot(rest.length ? `One list is empty; attach the rest of the other (${rest.join(", ")}) as it is.` : "Both lists are used up.");
    frames.answer = merged;
    return frames;
}

function middleOfLinkedList({ values = [1, 2, 3, 4, 5] } = {}) {
    const frames = [];
    let slow = 0;
    let fast = 0;
    const snapshot = (caption, done = false) => frames.push({
        caption,
        rows: [row("list", values.map((v, k) => (k < values.length - 1 ? `${v} →` : `${v}`)), (k) => (k === slow ? (done ? "found" : "active") : k === fast ? "compare" : k < slow ? "dim" : ""), marksOf({ slow, fast: fast < values.length ? fast : -1 }))],
        vars: [["slow", slow], ["fast", fast < values.length ? fast : "null"]]
    });
    snapshot("Both pointers start at the head. Slow moves 1 node per step, fast moves 2.");
    while (fast < values.length && fast + 1 < values.length) {
        slow += 1;
        fast += 2;
        snapshot(`Step: slow → node ${slow}, fast → ${fast < values.length ? `node ${fast}` : "past the end"}.`);
    }
    snapshot(`Fast can't take another full step, so slow is in the middle: ${values[slow]}.`, true);
    frames.answer = values[slow];
    return frames;
}

function removeNthFromEnd({ values = [1, 2, 3, 4, 5], n = 2 } = {}) {
    const frames = [];
    const nodes = ["D", ...values];
    let fast = 0;
    let slow = 0;
    let removed = -1;
    const snapshot = (caption) => frames.push({
        caption,
        rows: [row("list", nodes, (k) => (k === removed ? "bad" : k === 0 ? "dim" : k === slow ? "active" : k === fast ? "compare" : ""), marksOf({ slow, fast }))],
        vars: [["gap", fast - slow], ["n", n]]
    });
    snapshot("D is a dummy node before the head, so removing the head needs no special case.");
    for (let k = 0; k < n; k++) fast++;
    snapshot(`Move fast ${n} node${n === 1 ? "" : "s"} ahead: the gap is now ${n}.`);
    while (fast < nodes.length - 1) {
        fast++;
        slow++;
        snapshot("Move both one node. The gap stays the same.");
    }
    removed = slow + 1;
    snapshot(`Fast is on the last node, so slow is just before the ${n}${n === 1 ? "st" : n === 2 ? "nd" : n === 3 ? "rd" : "th"} node from the end (${nodes[removed]}). Re-link slow.next past it.`);
    const answer = values.filter((_, k) => k !== removed - 1);
    nodes.splice(removed, 1);
    removed = -1;
    snapshot(`Result: ${answer.length ? answer.join(" → ") : "empty list"} (dummy.next is the head).`);
    frames.answer = answer;
    return frames;
}

// ---------------------------------------------------------------- trees

/** Heap-layout array → linked TreeNode-like objects (null for missing). */
const buildTree = (nodes, i = 0) => (i < nodes.length && nodes[i] !== null && nodes[i] !== undefined
    ? { val: nodes[i], left: buildTree(nodes, 2 * i + 1), right: buildTree(nodes, 2 * i + 2) }
    : null);

/** Linked tree → heap-layout array of the given size. */
const layoutTree = (root, size) => {
    const out = new Array(size).fill(null);
    const place = (node, i) => {
        if (!node || i >= size) return;
        out[i] = node.val;
        place(node.left, 2 * i + 1);
        place(node.right, 2 * i + 2);
    };
    place(root, 0);
    return out;
};

/** Level order without trailing nulls, like the Java harness's levels(). */
const levelOrderOf = (root) => {
    const out = [];
    const queue = [root];
    if (!root) return out;
    for (let k = 0; k < queue.length; k++) {
        const node = queue[k];
        out.push(node ? node.val : null);
        if (node) queue.push(node.left, node.right);
    }
    while (out.length && out[out.length - 1] === null) out.pop();
    return out;
};

function invertBinaryTree({ tree = [4, 2, 7, 1, 3, 6, 9] } = {}) {
    const frames = [];
    const root = buildTree(tree);
    let current = null;
    const done = new Set();
    const snapshot = (caption) => {
        const nodes = layoutTree(root, tree.length);
        const where = new Map();
        const index = (node, i) => {
            if (!node || i >= tree.length) return;
            where.set(i, node);
            index(node.left, 2 * i + 1);
            index(node.right, 2 * i + 2);
        };
        index(root, 0);
        frames.push({
            caption,
            rows: treeRows(nodes, (i) => (where.get(i) === current ? "active" : done.has(where.get(i)) ? "done" : "")),
            vars: [["mirrored", done.size]]
        });
    };
    snapshot("Mirror the tree: at every node, swap the left and right subtrees.");
    const invert = (node) => {
        if (!node) return;
        current = node;
        [node.left, node.right] = [node.right, node.left];
        snapshot(`At ${node.val}: swap its children (${node.right ? node.right.val : "none"} and ${node.left ? node.left.val : "none"}).`);
        invert(node.left);
        invert(node.right);
        done.add(node);
    };
    invert(root);
    current = null;
    snapshot("Every node's children are swapped: the tree is mirrored.");
    frames.answer = levelOrderOf(root);
    return frames;
}

function levelOrderTraversal({ tree = [3, 9, 20, null, null, 15, 7] } = {}) {
    const frames = [];
    const has = (i) => i < tree.length && tree[i] !== null && tree[i] !== undefined;
    const levels = [];
    let queue = has(0) ? [0] : [];
    const visited = new Set();
    let current = new Set();
    const snapshot = (caption) => frames.push({
        caption,
        rows: [
            ...treeRows(tree, (i) => (current.has(i) ? "active" : visited.has(i) ? "done" : queue.includes(i) ? "window" : "")),
            rowOrEmpty("queue", queue.map((i) => tree[i]), () => "window"),
            rowOrEmpty("result", levels.map((l) => list(l)), (k) => (k === levels.length - 1 ? "found" : ""))
        ],
        vars: [["levels", levels.length]]
    });
    snapshot("Start with the root in the queue.");
    while (queue.length) {
        const size = queue.length;
        const level = [];
        const next = [];
        current = new Set(queue);
        for (const i of queue) {
            level.push(tree[i]);
            if (has(2 * i + 1)) next.push(2 * i + 1);
            if (has(2 * i + 2)) next.push(2 * i + 2);
        }
        levels.push(level);
        queue.forEach((i) => visited.add(i));
        snapshot(`The queue holds ${size} node${size === 1 ? "" : "s"}: one level. Take them out (${level.join(", ")}) and queue their children.`);
        queue = next;
        current = new Set();
    }
    snapshot(`The queue is empty: ${levels.length} level${levels.length === 1 ? "" : "s"}.`);
    frames.answer = levels;
    return frames;
}

function validateBst({ tree = [5, 3, 8, 1, 4, 6, 9] } = {}) {
    const frames = [];
    const has = (i) => i < tree.length && tree[i] !== null && tree[i] !== undefined;
    const order = [];
    const visited = new Set();
    let current = -1;
    let bad = false;
    const snapshot = (caption) => frames.push({
        caption,
        rows: [
            ...treeRows(tree, (i) => (i === current ? (bad ? "bad" : "active") : visited.has(i) ? "done" : "")),
            rowOrEmpty("in-order", order, (k) => (bad && k === order.length - 1 ? "bad" : "found"))
        ],
        vars: [["previous", order.length > (bad ? 1 : 0) ? order[order.length - (bad ? 2 : 1)] : "none"]]
    });
    snapshot("Walk the tree in order: left subtree, node, right subtree. The values must keep rising.");
    const stack = [];
    let node = has(0) ? 0 : -1;
    while (node >= 0 || stack.length) {
        while (node >= 0) {
            stack.push(node);
            node = has(2 * node + 1) ? 2 * node + 1 : -1;
        }
        node = stack.pop();
        current = node;
        const previous = order.length ? order[order.length - 1] : null;
        order.push(tree[node]);
        if (previous !== null && tree[node] <= previous) {
            bad = true;
            snapshot(`${tree[node]} comes after ${previous} but is not larger: not a binary search tree.`);
            frames.answer = false;
            return frames;
        }
        visited.add(node);
        snapshot(previous === null ? `The leftmost node, ${tree[node]}, comes first.` : `${tree[node]} > ${previous}: still increasing.`);
        node = has(2 * node + 2) ? 2 * node + 2 : -1;
    }
    current = -1;
    snapshot("The in-order values are strictly increasing: it is a valid binary search tree.");
    frames.answer = true;
    return frames;
}

// ---------------------------------------------------------------- graphs

function floodFill({ image = [[1, 1, 1], [1, 1, 0], [1, 0, 1]], row: startRow = 1, col: startCol = 1, color = 2 } = {}) {
    const frames = [];
    const grid = image.map((line) => [...line]);
    const original = grid[startRow][startCol];
    let current = null;
    const painted = new Set();
    const snapshot = (caption) => frames.push({
        caption,
        rows: gridRows(grid, (r, c) => (current && current[0] === r && current[1] === c ? "active" : painted.has(`${r},${c}`) ? "found" : grid[r][c] === original ? "" : "empty"), "image"),
        vars: [["painted", painted.size], ["stack", stack.length]]
    });
    const stack = [];
    snapshot(`Repaint the region of colour ${original} around (${startRow}, ${startCol}) with ${color}.`);
    if (original === color) {
        snapshot("The new colour equals the old one: nothing to do.");
        frames.answer = grid;
        return frames;
    }
    stack.push([startRow, startCol]);
    while (stack.length) {
        const [r, c] = stack.pop();
        if (r < 0 || r >= grid.length || c < 0 || c >= grid[r].length || grid[r][c] !== original) continue;
        grid[r][c] = color;
        painted.add(`${r},${c}`);
        current = [r, c];
        stack.push([r + 1, c], [r - 1, c], [r, c + 1], [r, c - 1]);
        snapshot(`Paint (${r}, ${c}) and push its four neighbours. Neighbours that are off the grid or a different colour are skipped when popped.`);
    }
    current = null;
    snapshot(`The stack is empty: ${painted.size} pixel${painted.size === 1 ? "" : "s"} repainted. Diagonal pixels are not connected.`);
    frames.answer = grid;
    return frames;
}

function courseSchedule({ numCourses = 4, prerequisites = [[1, 0], [2, 0], [3, 1], [3, 2]] } = {}) {
    const frames = [];
    const next = Array.from({ length: numCourses }, () => []);
    const inDegree = new Array(numCourses).fill(0);
    prerequisites.forEach(([a, b]) => {
        next[b].push(a);
        inDegree[a]++;
    });
    const courses = Array.from({ length: numCourses }, (_, k) => k);
    const ready = courses.filter((k) => inDegree[k] === 0);
    const taken = [];
    let current = -1;
    const snapshot = (caption) => frames.push({
        caption,
        rows: [
            row("course", courses, (k) => (k === current ? "active" : taken.includes(k) ? "done" : ready.includes(k) ? "window" : ""),
                Object.fromEntries(courses.map((k) => [k, `in ${inDegree[k]}`]))),
            rowOrEmpty("ready", ready, () => "window"),
            rowOrEmpty("taken", taken, () => "done")
        ],
        vars: [["taken", `${taken.length} / ${numCourses}`]]
    });
    snapshot(`"in" counts each course's unfinished prerequisites. Courses with 0 are ready: ${ready.length ? ready.join(", ") : "none"}.`);
    while (ready.length) {
        current = ready.shift();
        taken.push(current);
        const unlocked = [];
        for (const after of next[current]) {
            inDegree[after]--;
            if (inDegree[after] === 0) {
                ready.push(after);
                unlocked.push(after);
            }
        }
        snapshot(`Take course ${current}.${next[current].length ? ` Courses ${next[current].join(", ")} each have one prerequisite fewer.` : ""}${unlocked.length ? ` Now ready: ${unlocked.join(", ")}.` : ""}`);
    }
    current = -1;
    const ok = taken.length === numCourses;
    snapshot(ok ? "Every course was taken: no cycle, so you can finish." : `Stuck with ${numCourses - taken.length} course${numCourses - taken.length === 1 ? "" : "s"} left; they wait on each other in a cycle.`);
    frames.answer = ok;
    return frames;
}

function shortestPathInGrid({ grid = [[0, 0, 0], [1, 1, 0], [0, 0, 0]] } = {}) {
    const frames = [];
    const rows = grid.length;
    const cols = grid[0].length;
    const dist = grid.map((line) => line.map(() => -1));
    let frontier = [];
    const snapshot = (caption) => frames.push({
        caption,
        rows: gridRows(grid, (r, c) => (grid[r][c] === 1 ? "bad" : frontier.some(([fr, fc]) => fr === r && fc === c) ? "active" : dist[r][c] >= 0 ? "done" : "empty"),
            "grid", (v, r, c) => (v === 1 ? "#" : dist[r][c] >= 0 ? dist[r][c] : "·")),
        vars: [["distance", frontier.length ? dist[frontier[0][0]][frontier[0][1]] : "–"]]
    });
    if (grid[0][0] === 1 || grid[rows - 1][cols - 1] === 1) {
        snapshot("The start or the target is a wall.");
        snapshot("No path: return -1.");
        frames.answer = -1;
        return frames;
    }
    dist[0][0] = 0;
    frontier = [[0, 0]];
    snapshot("Breadth-first search from the top-left. # is a wall; numbers are distances.");
    while (frontier.length) {
        const next = [];
        for (const [r, c] of frontier) {
            for (const [dr, dc] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {
                const nr = r + dr;
                const nc = c + dc;
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] === 0 && dist[nr][nc] === -1) {
                    dist[nr][nc] = dist[r][c] + 1;
                    next.push([nr, nc]);
                }
            }
        }
        frontier = next;
        if (frontier.length) snapshot(`Every open cell next to the last ring gets distance ${dist[frontier[0][0]][frontier[0][1]]}.`);
    }
    const answer = dist[rows - 1][cols - 1];
    snapshot(answer >= 0 ? `The target was first reached at distance ${answer}: that is the shortest path.` : "The search ran out of cells without reaching the target: -1.");
    frames.answer = answer;
    return frames;
}

// ---------------------------------------------------------------- heaps

function lastStoneWeight({ stones = [2, 7, 4, 1, 8, 1] } = {}) {
    const frames = [];
    let heap = [...stones].sort((a, b) => b - a);
    const snapshot = (caption, picked = 0) => frames.push({
        caption,
        rows: [rowOrEmpty("heap (max first)", heap, (k) => (k < picked ? "active" : ""), {}, heap.length ? "bars" : "cells")],
        vars: [["stones", heap.length]]
    });
    snapshot("A max-heap keeps the heaviest stone on top.");
    while (heap.length > 1) {
        const y = heap[0];
        const x = heap[1];
        snapshot(`Take the two heaviest: ${y} and ${x}.`, 2);
        heap = heap.slice(2);
        if (y !== x) heap.push(y - x);
        heap.sort((a, b) => b - a);
        snapshot(y === x ? `${y} = ${x}: both are destroyed.` : `${y} − ${x} = ${y - x} goes back into the heap.`);
    }
    const answer = heap.length ? heap[0] : 0;
    snapshot(heap.length ? `One stone is left: ${answer}.` : "No stones are left: 0.");
    frames.answer = answer;
    return frames;
}

function topKFrequent({ nums = [1, 1, 1, 2, 2, 3], k = 2 } = {}) {
    const frames = [];
    const counts = new Map();
    let heap = [];
    const snapshot = (caption, i = -1, kept = null) => frames.push({
        caption,
        rows: [
            row("nums", nums, (j) => (j === i ? "active" : j < i || i === -2 ? "dim" : "")),
            rowOrEmpty("counts", [...counts].map(([v, c]) => `${v}×${c}`), (j) => (kept && kept.includes([...counts.keys()][j]) ? "found" : "")),
            rowOrEmpty(`heap (≤ ${k})`, heap.map((v) => `${v}×${counts.get(v)}`), (j) => (j === 0 ? "window" : ""))
        ],
        vars: [["k", k]]
    });
    snapshot("First count how often each value appears.");
    nums.forEach((v, i) => {
        counts.set(v, (counts.get(v) || 0) + 1);
        snapshot(`${v} has been seen ${counts.get(v)} time${counts.get(v) === 1 ? "" : "s"}.`, i);
    });
    for (const v of counts.keys()) {
        heap.push(v);
        heap.sort((a, b) => counts.get(a) - counts.get(b));
        if (heap.length > k) {
            const dropped = heap.shift();
            snapshot(`Add ${v}. The heap holds more than ${k}, so drop the least frequent: ${dropped}.`, -2);
        } else {
            snapshot(`Add ${v} to the min-heap (least frequent on the left).`, -2);
        }
    }
    const answer = [...heap].sort((a, b) => a - b);
    snapshot(`The ${k} values left in the heap are the answer: ${list(answer)}.`, -2, answer);
    frames.answer = answer;
    return frames;
}

function mergeKSortedArrays({ arrays = [[1, 4, 5], [1, 3, 4], [2, 6]] } = {}) {
    const frames = [];
    const index = arrays.map(() => 0);
    const result = [];
    let heap = arrays.map((a, r) => (a.length ? [a[0], r] : null)).filter(Boolean);
    let picked = -1;
    const snapshot = (caption) => frames.push({
        caption,
        rows: [
            ...arrays.map((a, r) => rowOrEmpty(`row ${r}`, a, (j) => (j < index[r] ? "dim" : j === index[r] ? (r === picked ? "found" : "active") : ""))),
            rowOrEmpty("heap", heap.map(([v, r]) => `${v} (row ${r})`), (j) => (j === 0 ? "window" : "")),
            rowOrEmpty("result", result, () => "done")
        ],
        vars: [["result", result.length]]
    });
    const order = () => heap.sort((a, b) => a[0] - b[0] || a[1] - b[1]);
    order();
    snapshot("The heap holds the front value of every row; the smallest is on top.");
    while (heap.length) {
        const [value, r] = heap.shift();
        picked = r;
        result.push(value);
        snapshot(`Take the smallest, ${value} from row ${r}, and write it to the result.`);
        index[r]++;
        if (index[r] < arrays[r].length) {
            heap.push([arrays[r][index[r]], r]);
            order();
        }
        picked = -1;
    }
    snapshot(`Every row is used up: ${list(result)}.`);
    frames.answer = result;
    return frames;
}

// ---------------------------------------------------------------- sorting (more)

function insertionSort({ numbers = [5, 2, 4, 6, 1, 3] } = {}) {
    const values = [...numbers];
    const frames = [];
    let sortedUpTo = 0;
    let shifts = 0;
    const snapshot = (caption, stateAt = {}) => frames.push({
        caption,
        rows: [row("numbers", values, (i) => stateAt[i] ?? (i <= sortedUpTo ? "done" : ""), {}, "bars")],
        vars: [["sorted part", values.length ? `0..${sortedUpTo}` : "–"], ["shifts", shifts]]
    });
    snapshot("The first value alone is a sorted part. Insert each next value into it.");
    for (let i = 1; i < values.length; i++) {
        const value = values[i];
        let j = i - 1;
        snapshot(`Take ${value}. Shift every larger value in the sorted part one place right.`, { [i]: "active" });
        while (j >= 0 && values[j] > value) {
            values[j + 1] = values[j];
            values[j] = value;
            shifts++;
            snapshot(`${values[j + 1]} > ${value}: shift it right.`, { [j]: "active", [j + 1]: "swap" });
            j--;
        }
        values[j + 1] = value;
        sortedUpTo = i;
        snapshot(`${value} fits at index ${j + 1}. The sorted part is now 0..${i}.`, { [j + 1]: "found" });
    }
    sortedUpTo = values.length - 1;
    snapshot(`Sorted: ${list(values)} with ${shifts} shifts, one per inversion.`);
    frames.answer = values;
    return frames;
}

function mergeSort({ numbers = [38, 27, 43, 3, 9, 82, 10] } = {}) {
    let values = [...numbers];
    const frames = [];
    let width = 1;
    const snapshot = (caption, lo = -1, hi = -1, doneUpTo = -1) => frames.push({
        caption,
        rows: [row("numbers", values, (i) => (i >= lo && i < hi ? "active" : i < doneUpTo ? "done" : ""), {}, "bars")],
        vars: [["run length", width]]
    });
    snapshot("Every single value is a sorted run of length 1. Merge neighbouring runs, doubling their length each round.");
    for (width = 1; width < values.length; width *= 2) {
        const next = [];
        for (let lo = 0; lo < values.length; lo += 2 * width) {
            const left = values.slice(lo, lo + width);
            const right = values.slice(lo + width, lo + 2 * width);
            const merged = [];
            let i = 0;
            let j = 0;
            while (i < left.length && j < right.length) merged.push(left[i] <= right[j] ? left[i++] : right[j++]);
            merged.push(...left.slice(i), ...right.slice(j));
            next.push(...merged);
            values = [...next, ...values.slice(next.length)];
            if (right.length) snapshot(`Merge ${list(left)} and ${list(right)} into ${list(merged)}.`, lo, lo + merged.length);
        }
        values = next;
        snapshot(`Round done: runs of length ${Math.min(2 * width, values.length)} are sorted.`);
    }
    snapshot(`Sorted: ${list(values)}.`, -1, -1, values.length);
    frames.answer = values;
    return frames;
}

function sortColors({ colors = [2, 0, 2, 1, 1, 0] } = {}) {
    const values = [...colors];
    const frames = [];
    let low = 0;
    let mid = 0;
    let high = values.length - 1;
    const snapshot = (caption, swapped = []) => frames.push({
        caption,
        rows: [row("colors", values, (i) => (swapped.includes(i) ? "swap" : i === mid && mid <= high ? "active" : i < low ? "done" : i > high ? "done" : i < mid ? "window" : ""), marksOf({ low, mid, high }))],
        vars: [["0s", low], ["1s", mid - low], ["unknown", Math.max(0, high - mid + 1)], ["2s", values.length - 1 - high]]
    });
    snapshot("Regions: [0, low) are 0s, [low, mid) are 1s, [mid, high] unknown, after high are 2s.");
    while (mid <= high) {
        if (values[mid] === 0) {
            [values[low], values[mid]] = [values[mid], values[low]];
            snapshot(`colors[${mid}] is 0: swap it with index ${low}, then move low and mid on.`, [low, mid]);
            low++;
            mid++;
        } else if (values[mid] === 1) {
            snapshot(`colors[${mid}] is 1: it is already in the 1s region. Move mid on.`);
            mid++;
        } else {
            [values[mid], values[high]] = [values[high], values[mid]];
            snapshot(`colors[${mid}] is 2: swap it with index ${high} and shrink high. Don't move mid: the value that came back is unknown.`, [mid, high]);
            high--;
        }
    }
    snapshot(`The unknown region is empty: ${list(values)}.`);
    frames.answer = values;
    return frames;
}

// ---------------------------------------------------------------- searching (more)

function searchInsertPosition({ nums = [1, 3, 5, 6], target = 2 } = {}) {
    const frames = [];
    let lo = 0;
    let hi = nums.length;
    const snapshot = (caption, mid = -1, found = -1) => frames.push({
        caption,
        rows: [rowOrEmpty("nums", nums, (i) => (i === found ? "found" : i < lo || i >= hi ? "dim" : i === mid ? "active" : "window"), marksOf({ lo, mid, hi: hi < nums.length ? hi : -1 }))],
        vars: [["target", target], ["lo", lo], ["hi", hi]]
    });
    snapshot(`Find the first index whose value is ≥ ${target}. The answer is somewhere in [lo, hi] = [0, ${hi}].`);
    while (lo < hi) {
        const mid = lo + Math.floor((hi - lo) / 2);
        if (nums[mid] < target) {
            snapshot(`nums[${mid}] = ${nums[mid]} < ${target}: the answer is to the right. lo = ${mid + 1}.`, mid);
            lo = mid + 1;
        } else {
            snapshot(`nums[${mid}] = ${nums[mid]} ≥ ${target}: mid could be the answer. hi = ${mid}.`, mid);
            hi = mid;
        }
    }
    snapshot(lo < nums.length && nums[lo] === target ? `lo = hi = ${lo}: ${target} is at index ${lo}.` : `lo = hi = ${lo}: insert ${target} at index ${lo}.`, -1, lo);
    frames.answer = lo;
    return frames;
}

function firstAndLastPosition({ nums = [5, 7, 7, 8, 8, 10], target = 8 } = {}) {
    const frames = [];
    const result = [-1, -1];
    let lo = 0;
    let hi = nums.length - 1;
    const snapshot = (caption, mid = -1) => frames.push({
        caption,
        rows: [rowOrEmpty("nums", nums, (i) => (i === result[0] || i === result[1] ? "found" : i < lo || i > hi ? "dim" : i === mid ? "active" : "window"), marksOf({ lo, mid, hi }))],
        vars: [["first", result[0]], ["last", result[1]]]
    });
    for (let pass = 0; pass < 2; pass++) {
        lo = 0;
        hi = nums.length - 1;
        snapshot(pass === 0 ? `Search 1: find the first ${target}. On a match, record it and keep looking left.` : `Search 2: find the last ${target}. On a match, record it and keep looking right.`);
        while (lo <= hi) {
            const mid = lo + Math.floor((hi - lo) / 2);
            if (nums[mid] < target) {
                snapshot(`${nums[mid]} < ${target}: go right.`, mid);
                lo = mid + 1;
            } else if (nums[mid] > target) {
                snapshot(`${nums[mid]} > ${target}: go left.`, mid);
                hi = mid - 1;
            } else {
                result[pass] = mid;
                snapshot(`Match at ${mid}. Record it, then keep going ${pass === 0 ? "left" : "right"} in case there is another.`, mid);
                if (pass === 0) hi = mid - 1;
                else lo = mid + 1;
            }
        }
    }
    lo = 0;
    hi = nums.length - 1;
    snapshot(result[0] === -1 ? `${target} isn't there: [-1, -1].` : `First at ${result[0]}, last at ${result[1]}.`);
    frames.answer = result;
    return frames;
}

function integerSquareRoot({ x = 8 } = {}) {
    const frames = [];
    const candidates = Array.from({ length: x + 1 }, (_, k) => k);
    let lo = 0;
    let hi = x;
    let answer = 0;
    const snapshot = (caption, mid = -1, final = false) => frames.push({
        caption,
        rows: [row("r", candidates, (k) => (final && k === answer ? "found" : k === mid ? "active" : k < lo || k > hi ? "dim" : "window"), marksOf({ lo, mid, hi }))],
        vars: [["x", x], ["best so far", answer]]
    });
    snapshot(`Find the largest r with r × r ≤ ${x}. Every r from 0 to ${x} is a candidate.`);
    while (lo <= hi) {
        const mid = Math.floor((lo + hi) / 2);
        if (mid * mid <= x) {
            answer = mid;
            snapshot(`${mid} × ${mid} = ${mid * mid} ≤ ${x}: ${mid} works. Try larger: lo = ${mid + 1}.`, mid);
            lo = mid + 1;
        } else {
            snapshot(`${mid} × ${mid} = ${mid * mid} > ${x}: too big. hi = ${mid - 1}.`, mid);
            hi = mid - 1;
        }
    }
    snapshot(`The range is empty. ⌊√${x}⌋ = ${answer}.`, -1, true);
    frames.answer = answer;
    return frames;
}

// ---------------------------------------------------------------- two pointers (more)

function twoSumSorted({ numbers = [1, 3, 4, 6, 8, 11], target = 10 } = {}) {
    const frames = [];
    let left = 0;
    let right = numbers.length - 1;
    const snapshot = (caption, found = false) => frames.push({
        caption,
        rows: [row("numbers", numbers, (i) => (found && (i === left || i === right) ? "found" : i === left || i === right ? "active" : i < left || i > right ? "dim" : ""), marksOf({ left, right }))],
        vars: [["target", target], ["sum", numbers[left] + numbers[right]]]
    });
    snapshot("Start with one pointer at each end of the sorted array.");
    while (left < right) {
        const sum = numbers[left] + numbers[right];
        if (sum === target) {
            snapshot(`${numbers[left]} + ${numbers[right]} = ${target}. Found [${left}, ${right}].`, true);
            frames.answer = [left, right];
            return frames;
        }
        if (sum < target) {
            snapshot(`${numbers[left]} + ${numbers[right]} = ${sum} < ${target}: too small. ${numbers[left]} can't pair with anything, so move left right.`);
            left++;
        } else {
            snapshot(`${numbers[left]} + ${numbers[right]} = ${sum} > ${target}: too big. ${numbers[right]} can't pair with anything, so move right left.`);
            right--;
        }
    }
    snapshot("The pointers met: no pair.");
    frames.answer = [-1, -1];
    return frames;
}

function removeDuplicatesSorted({ nums = [0, 0, 1, 1, 1, 2, 2, 3, 3, 4] } = {}) {
    const values = [...nums];
    const frames = [];
    let k = values.length ? 1 : 0;
    const snapshot = (caption, i = -1, wrote = false) => frames.push({
        caption,
        rows: [rowOrEmpty("nums", values, (j) => (j === k - 1 && wrote ? "found" : j < k ? "done" : j === i ? "active" : j < i ? "dim" : ""), marksOf({ k: k < values.length ? k : -1, i }))],
        vars: [["k", k]]
    });
    snapshot("The first value is always kept. k is where the next new value goes; i reads ahead.");
    for (let i = 1; i < values.length; i++) {
        if (values[i] !== values[k - 1]) {
            values[k] = values[i];
            k++;
            snapshot(`${values[i]} differs from the last kept value: write it at index ${k - 1}. k = ${k}.`, i, true);
        } else {
            snapshot(`${values[i]} equals the last kept value: skip it.`, i);
        }
    }
    snapshot(`k = ${k}: the first ${k} positions hold ${list(values.slice(0, k))}.`);
    frames.answer = k;
    return frames;
}

function threeSum({ nums = [-1, 0, 1, 2, -1, -4] } = {}) {
    const sorted = [...nums].sort((a, b) => a - b);
    const frames = [];
    const found = [];
    let fixed = -1;
    let left = -1;
    let right = -1;
    const snapshot = (caption, hit = false) => frames.push({
        caption,
        rows: [
            row("sorted", sorted, (i) => (i === fixed ? "compare" : (i === left || i === right) ? (hit ? "found" : "active") : i < fixed ? "dim" : ""), marksOf({ i: fixed, l: left, r: right })),
            rowOrEmpty("triplets", found.map((t) => list(t)), () => "found")
        ],
        vars: [["need", fixed >= 0 ? -sorted[fixed] : "–"]]
    });
    snapshot(`Sort first: ${list(sorted)}. Then fix one value and look for a pair after it.`);
    for (fixed = 0; fixed < sorted.length - 2; fixed++) {
        left = -1;
        right = -1;
        if (fixed > 0 && sorted[fixed] === sorted[fixed - 1]) {
            snapshot(`${sorted[fixed]} is the same as the previous fixed value: skip it, or its triplets would repeat.`);
            continue;
        }
        left = fixed + 1;
        right = sorted.length - 1;
        snapshot(`Fix ${sorted[fixed]}. Look for two values after it that sum to ${-sorted[fixed]}.`);
        while (left < right) {
            const sum = sorted[fixed] + sorted[left] + sorted[right];
            if (sum === 0) {
                found.push([sorted[fixed], sorted[left], sorted[right]]);
                snapshot(`${sorted[fixed]} + ${sorted[left]} + ${sorted[right]} = 0: a triplet.`, true);
                left++;
                right--;
                while (left < right && sorted[left] === sorted[left - 1]) left++;
            } else if (sum < 0) {
                snapshot(`Sum ${sum} < 0: move l right for a bigger value.`);
                left++;
            } else {
                snapshot(`Sum ${sum} > 0: move r left for a smaller value.`);
                right--;
            }
        }
    }
    fixed = -1;
    left = -1;
    right = -1;
    snapshot(`${found.length} unique triplet${found.length === 1 ? "" : "s"}.`);
    frames.answer = found;
    return frames;
}

// ---------------------------------------------------------------- sliding window (more)

function maxSumSubarray({ nums = [2, 1, 5, 1, 3, 2], k = 3 } = {}) {
    const frames = [];
    let sum = 0;
    let best = -Infinity;
    let bestAt = -1;
    let start = 0;
    const snapshot = (caption, final = false) => frames.push({
        caption,
        rows: [row("nums", nums, (i) => (final && i >= bestAt && i < bestAt + k ? "found" : i >= start && i < start + k ? "window" : ""), marksOf({ start }))],
        vars: [["window sum", sum], ["best", best === -Infinity ? "–" : best]]
    });
    for (let i = 0; i < k; i++) sum += nums[i];
    best = sum;
    bestAt = 0;
    snapshot(`The first window, indexes 0..${k - 1}, sums to ${sum}.`);
    for (let i = k; i < nums.length; i++) {
        const leaving = nums[i - k];
        sum += nums[i] - leaving;
        start = i - k + 1;
        const better = sum > best;
        if (better) {
            best = sum;
            bestAt = start;
        }
        snapshot(`Slide right: + ${nums[i]} − ${leaving} = ${sum}.${better ? " A new best." : ""}`);
    }
    snapshot(`The best window sums to ${best}.`, true);
    frames.answer = best;
    return frames;
}

function minimumSizeSubarraySum({ target = 7, nums = [2, 3, 1, 2, 4, 3] } = {}) {
    const frames = [];
    let left = 0;
    let right = -1;
    let sum = 0;
    let best = Infinity;
    let bestRange = [-1, -1];
    const snapshot = (caption, final = false) => frames.push({
        caption,
        rows: [rowOrEmpty("nums", nums, (i) => (final ? (i >= bestRange[0] && i <= bestRange[1] ? "found" : "") : i >= left && i <= right ? "window" : i < left ? "dim" : ""), marksOf({ left: right >= 0 ? left : -1, right }))],
        vars: [["sum", sum], ["target", target], ["best", best === Infinity ? "–" : best]]
    });
    snapshot(`Find the shortest window with sum ≥ ${target}.`);
    for (right = 0; right < nums.length; right++) {
        sum += nums[right];
        snapshot(`Grow right to include ${nums[right]}: sum = ${sum}.`);
        while (sum >= target) {
            if (right - left + 1 < best) {
                best = right - left + 1;
                bestRange = [left, right];
            }
            sum -= nums[left];
            left++;
            snapshot(`The window was long enough (length ${right - left + 2}). Shrink from the left: sum = ${sum}.`);
        }
    }
    right = nums.length - 1;
    const answer = best === Infinity ? 0 : best;
    snapshot(answer ? `The shortest window has length ${answer}.` : "No window reaches the target: 0.", answer > 0);
    frames.answer = answer;
    return frames;
}

function longestRepeatingReplacement({ s = "AABABBA", k = 1 } = {}) {
    const frames = [];
    const chars = [...s];
    const counts = {};
    let left = 0;
    let right = -1;
    let maxCount = 0;
    let best = 0;
    const snapshot = (caption, shrink = false) => frames.push({
        caption,
        rows: [rowOrEmpty("s", chars, (i) => (i >= left && i <= right ? (shrink && i === left - 1 ? "bad" : "window") : i < left ? "dim" : ""), marksOf({ left: right >= 0 ? left : -1, right }))],
        vars: [["window", right - left + 1], ["maxCount", maxCount], ["changes needed", right - left + 1 - maxCount], ["best", best]]
    });
    snapshot(`A window needs (length − count of its most common letter) changes. Allow at most ${k}.`);
    for (right = 0; right < chars.length; right++) {
        counts[chars[right]] = (counts[chars[right]] || 0) + 1;
        maxCount = Math.max(maxCount, counts[chars[right]]);
        if (right - left + 1 - maxCount > k) {
            counts[chars[left]]--;
            left++;
            snapshot(`Adding '${chars[right]}' would need ${right - left + 2 - maxCount} changes, more than ${k}: move left in.`);
        } else {
            best = Math.max(best, right - left + 1);
            snapshot(`Add '${chars[right]}': ${right - left + 1 - maxCount} change${right - left + 1 - maxCount === 1 ? "" : "s"} needed, fine. Best = ${best}.`);
        }
    }
    right = chars.length - 1;
    snapshot(`The longest run you can make is ${best}.`);
    frames.answer = best;
    return frames;
}

// ---------------------------------------------------------------- backtracking (more)

function permutations({ nums = [1, 2, 3] } = {}) {
    const frames = [];
    const used = nums.map(() => false);
    const path = [];
    const found = [];
    const snapshot = (caption, hit = false) => frames.push({
        caption,
        rows: [
            row("nums", nums, (i) => (used[i] ? "dim" : "")),
            rowOrEmpty("path", path, () => (hit ? "found" : "window")),
            rowOrEmpty("found", found.map((p) => p.join("")), (i) => (hit && i === found.length - 1 ? "found" : ""))
        ],
        vars: [["found", found.length]]
    });
    snapshot("Fill the positions one at a time with any value not used yet.");
    const go = () => {
        if (path.length === nums.length) {
            found.push([...path]);
            snapshot(`Every position is filled: ${list(path)} is permutation #${found.length}.`, true);
            return;
        }
        for (let i = 0; i < nums.length; i++) {
            if (used[i]) continue;
            used[i] = true;
            path.push(nums[i]);
            snapshot(`Position ${path.length - 1}: choose ${nums[i]}.`);
            go();
            path.pop();
            used[i] = false;
        }
        if (path.length) snapshot(`Every choice after ${list(path)} is done: undo the last choice.`);
    };
    go();
    snapshot(`All ${found.length} orderings found (${nums.length}! = ${found.length}).`);
    frames.answer = found;
    return frames;
}

function generateParentheses({ n = 3 } = {}) {
    const frames = [];
    const found = [];
    let current = "";
    let open = 0;
    let close = 0;
    const snapshot = (caption, hit = false) => frames.push({
        caption,
        rows: [
            rowOrEmpty("building", [...current], () => (hit ? "found" : "window")),
            rowOrEmpty("found", found, (i) => (hit && i === found.length - 1 ? "found" : ""))
        ],
        vars: [["open", open], ["close", close], ["n", n]]
    });
    snapshot(`Add '(' while fewer than ${n} are open; add ')' while it has an unmatched '(' before it.`);
    const go = () => {
        if (current.length === 2 * n) {
            found.push(current);
            snapshot(`"${current}" is complete and balanced.`, true);
            return;
        }
        if (open < n) {
            current += "(";
            open++;
            snapshot(`Add '(' (${open} of ${n} used).`);
            go();
            current = current.slice(0, -1);
            open--;
        }
        if (close < open) {
            current += ")";
            close++;
            snapshot(`Add ')' to close a bracket (${close} closed).`);
            go();
            current = current.slice(0, -1);
            close--;
        }
    };
    go();
    snapshot(`${found.length} balanced strings, the Catalan number C${n}.`);
    frames.answer = found;
    return frames;
}

function combinationSum({ candidates = [2, 3, 6, 7], target = 7 } = {}) {
    const frames = [];
    const path = [];
    const found = [];
    let sum = 0;
    const snapshot = (caption, state = "window", from = -1) => frames.push({
        caption,
        rows: [
            row("candidates", candidates, (i) => (i < from ? "dim" : "")),
            rowOrEmpty("path", path, () => state),
            rowOrEmpty("found", found.map((p) => list(p)), (i) => (state === "found" && i === found.length - 1 ? "found" : ""))
        ],
        vars: [["sum", sum], ["target", target]]
    });
    snapshot("Pick candidates in order: after picking candidate i, only pick i or later, so no combination is found twice.");
    const go = (start) => {
        if (sum === target) {
            found.push([...path]);
            snapshot(`${path.join(" + ")} = ${target}: a combination.`, "found", start);
            return;
        }
        for (let i = start; i < candidates.length; i++) {
            path.push(candidates[i]);
            sum += candidates[i];
            if (sum > target) {
                snapshot(`${path.join(" + ")} = ${sum} > ${target}: too much, give up on this branch.`, "bad", i);
            } else {
                snapshot(`Pick ${candidates[i]}: sum = ${sum}.`, "window", i);
                go(i);
            }
            path.pop();
            sum -= candidates[i];
        }
    };
    go(0);
    snapshot(`${found.length} combination${found.length === 1 ? "" : "s"} found.`);
    frames.answer = found;
    return frames;
}

// ---------------------------------------------------------------- dynamic programming (more)

function climbingStairs({ n = 6 } = {}) {
    const frames = [];
    const ways = new Array(n + 1).fill("?");
    const snapshot = (caption, i = -1) => frames.push({
        caption,
        rows: [row("ways", ways, (k) => (k === i ? "found" : k === i - 1 || k === i - 2 ? "compare" : ways[k] === "?" ? "empty" : "done"),
            Object.fromEntries(ways.map((_, k) => [k, `step ${k}`])))],
        vars: [["n", n]]
    });
    ways[0] = 1;
    if (n >= 1) ways[1] = 1;
    snapshot("There is 1 way to stand at the bottom (step 0) and 1 way to reach step 1.");
    for (let i = 2; i <= n; i++) {
        ways[i] = ways[i - 1] + ways[i - 2];
        snapshot(`Step ${i} is reached from step ${i - 1} or step ${i - 2}: ${ways[i - 1]} + ${ways[i - 2]} = ${ways[i]}.`, i);
    }
    snapshot(`${ways[n]} ways to climb ${n} steps.`, n);
    frames.answer = ways[n];
    return frames;
}

function houseRobber({ houses = [2, 7, 9, 3, 1] } = {}) {
    const frames = [];
    const best = houses.map(() => "?");
    const snapshot = (caption, i = -1) => frames.push({
        caption,
        rows: [
            row("houses", houses, (k) => (k === i ? "active" : "")),
            row("best", best, (k) => (k === i ? "found" : best[k] === "?" ? "empty" : "done"))
        ],
        vars: []
    });
    snapshot("best[i] is the most money from houses 0..i without robbing neighbours.");
    houses.forEach((money, i) => {
        const skip = i >= 1 ? best[i - 1] : 0;
        const take = (i >= 2 ? best[i - 2] : 0) + money;
        best[i] = Math.max(skip, take);
        snapshot(`House ${i}: skip it (${skip}) or rob it (${money} + ${take - money} = ${take}). best = ${best[i]}.`, i);
    });
    const answer = houses.length ? best[houses.length - 1] : 0;
    snapshot(`The most you can rob is ${answer}.`);
    frames.answer = answer;
    return frames;
}

function coinChange({ coins = [1, 3, 4], amount = 6 } = {}) {
    const frames = [];
    const dp = new Array(amount + 1).fill(Infinity);
    dp[0] = 0;
    const show = () => dp.map((v) => (v === Infinity ? "∞" : v));
    const snapshot = (caption, a = -1, from = []) => frames.push({
        caption,
        rows: [row("fewest", show(), (k) => (k === a ? "found" : from.includes(k) ? "compare" : dp[k] === Infinity ? "empty" : "done"),
            Object.fromEntries(dp.map((_, k) => [k, `${k}`])))],
        vars: [["coins", list(coins)]]
    });
    snapshot("fewest[a] is the fewest coins that make a; fewest[0] = 0.");
    for (let a = 1; a <= amount; a++) {
        const options = coins.filter((c) => c <= a && dp[a - c] !== Infinity);
        for (const c of options) dp[a] = Math.min(dp[a], dp[a - c] + 1);
        snapshot(options.length
            ? `Amount ${a}: try ${options.map((c) => `${c} (1 + ${dp[a - c]})`).join(", ")}. Best: ${dp[a]}.`
            : `Amount ${a}: no coin fits, so it can't be made yet.`, a, options.map((c) => a - c));
    }
    const answer = dp[amount] === Infinity ? -1 : dp[amount];
    snapshot(answer >= 0 ? `${amount} needs ${answer} coins.` : `${amount} can't be made: -1.`, amount);
    frames.answer = answer;
    return frames;
}

// ---------------------------------------------------------------- greedy

function bestTimeToBuySellStock({ prices = [7, 1, 5, 3, 6, 4] } = {}) {
    const frames = [];
    let lowestAt = -1;
    let best = 0;
    let bestPair = [-1, -1];
    const snapshot = (caption, day = -1, final = false) => frames.push({
        caption,
        rows: [rowOrEmpty("price", prices, (k) => (final ? (k === bestPair[0] || k === bestPair[1] ? "found" : "") : k === day ? "active" : k === lowestAt ? "compare" : ""), marksOf({ low: lowestAt, today: day }), prices.length ? "bars" : "cells")],
        vars: [["lowest so far", lowestAt >= 0 ? prices[lowestAt] : "–"], ["best profit", best]]
    });
    snapshot("Walk through the days, remembering the lowest price so far.");
    prices.forEach((price, day) => {
        if (lowestAt < 0 || price < prices[lowestAt]) {
            lowestAt = day;
            snapshot(`Day ${day}: ${price} is the lowest price so far. Buying here is the best option for later days.`, day);
        } else {
            const profit = price - prices[lowestAt];
            const better = profit > best;
            if (better) {
                best = profit;
                bestPair = [lowestAt, day];
            }
            snapshot(`Day ${day}: selling at ${price} after buying at ${prices[lowestAt]} earns ${profit}.${better ? " A new best." : ""}`, day);
        }
    });
    snapshot(best > 0 ? `Best: buy on day ${bestPair[0]}, sell on day ${bestPair[1]}, profit ${best}.` : "No day beats an earlier price: profit 0.", -1, true);
    frames.answer = best;
    return frames;
}

function jumpGame({ nums = [2, 3, 1, 1, 4] } = {}) {
    const frames = [];
    let farthest = 0;
    const snapshot = (caption, i = -1, stuck = false) => frames.push({
        caption,
        rows: [row("nums", nums, (k) => (k === i ? (stuck ? "bad" : "active") : k <= farthest ? "window" : ""), marksOf({ i, reach: Math.min(farthest, nums.length - 1) }))],
        vars: [["farthest", farthest]]
    });
    snapshot("Track the farthest index any jumps could reach. Everything up to it is reachable.");
    for (let i = 0; i < nums.length; i++) {
        if (i > farthest) {
            snapshot(`Index ${i} is past the farthest reachable index (${farthest}): stuck. Return false.`, i, true);
            frames.answer = false;
            return frames;
        }
        const before = farthest;
        farthest = Math.max(farthest, i + nums[i]);
        snapshot(`From ${i} you can jump up to ${i} + ${nums[i]} = ${i + nums[i]}.${farthest > before ? ` The frontier moves to ${farthest}.` : ""}`, i);
        if (farthest >= nums.length - 1) {
            snapshot(`The frontier reaches the last index (${nums.length - 1}): return true.`, i);
            frames.answer = true;
            return frames;
        }
    }
    frames.answer = true;
    return frames;
}

function nonOverlappingIntervals({ intervals = [[1, 2], [2, 3], [3, 4], [1, 3]] } = {}) {
    const frames = [];
    const sorted = [...intervals].sort((a, b) => a[1] - b[1]);
    const verdict = sorted.map(() => "");
    let lastEnd = -Infinity;
    const snapshot = (caption, i = -1) => frames.push({
        caption,
        rows: [rowOrEmpty("by end", sorted.map(([a, b]) => `[${a},${b}]`), (k) => (k === i && verdict[k] === "" ? "active" : verdict[k] === "keep" ? "found" : verdict[k] === "drop" ? "bad" : ""))],
        vars: [["last kept end", lastEnd === -Infinity ? "–" : lastEnd], ["removed", verdict.filter((v) => v === "drop").length]]
    });
    snapshot("Sort by end. Keep every interval that starts at or after the last kept end.");
    sorted.forEach(([start, end], i) => {
        if (start >= lastEnd) {
            verdict[i] = "keep";
            const was = lastEnd;
            lastEnd = end;
            snapshot(`[${start},${end}] starts at ${start}${was === -Infinity ? "" : ` ≥ ${was}`}: keep it. The last kept end is now ${end}.`, i);
        } else {
            verdict[i] = "drop";
            snapshot(`[${start},${end}] starts at ${start} < ${lastEnd}: it overlaps, remove it.`, i);
        }
    });
    const removed = verdict.filter((v) => v === "drop").length;
    snapshot(`Remove ${removed} interval${removed === 1 ? "" : "s"}.`);
    frames.answer = removed;
    return frames;
}

/** Tracer per problem slug. */
export const TRACERS = {
    "binary-search": binarySearch,
    "bubble-sort": bubbleSort,
    "container-with-most-water": containerWithMostWater,
    "valid-palindrome": validPalindrome,
    "reverse-linked-list": reverseLinkedList,
    "longest-unique-substring": longestUniqueSubstring,
    "maximum-subarray": maximumSubarray,
    "two-sum": twoSum,
    "valid-parentheses": validParentheses,
    "kth-largest-element": kthLargest,
    "subsets": subsets,
    "binary-tree-max-depth": binaryTreeMaxDepth,
    "number-of-islands": numberOfIslands,
    "move-zeroes": moveZeroes,
    "rotate-array": rotateArray,
    "product-except-self": productExceptSelf,
    "reverse-words": reverseWords,
    "valid-anagram": validAnagram,
    "longest-common-prefix": longestCommonPrefix,
    "contains-duplicate": containsDuplicate,
    "group-anagrams": groupAnagrams,
    "longest-consecutive-sequence": longestConsecutiveSequence,
    "evaluate-rpn": evaluateRpn,
    "daily-temperatures": dailyTemperatures,
    "decode-string": decodeString,
    "merge-two-sorted-lists": mergeTwoSortedLists,
    "middle-of-linked-list": middleOfLinkedList,
    "remove-nth-from-end": removeNthFromEnd,
    "invert-binary-tree": invertBinaryTree,
    "level-order-traversal": levelOrderTraversal,
    "validate-bst": validateBst,
    "flood-fill": floodFill,
    "course-schedule": courseSchedule,
    "shortest-path-in-grid": shortestPathInGrid,
    "last-stone-weight": lastStoneWeight,
    "top-k-frequent": topKFrequent,
    "merge-k-sorted-arrays": mergeKSortedArrays,
    "insertion-sort": insertionSort,
    "merge-sort": mergeSort,
    "sort-colors": sortColors,
    "search-insert-position": searchInsertPosition,
    "first-and-last-position": firstAndLastPosition,
    "integer-square-root": integerSquareRoot,
    "two-sum-sorted": twoSumSorted,
    "remove-duplicates-sorted": removeDuplicatesSorted,
    "three-sum": threeSum,
    "max-sum-subarray": maxSumSubarray,
    "minimum-size-subarray-sum": minimumSizeSubarraySum,
    "longest-repeating-replacement": longestRepeatingReplacement,
    "permutations": permutations,
    "generate-parentheses": generateParentheses,
    "combination-sum": combinationSum,
    "climbing-stairs": climbingStairs,
    "house-robber": houseRobber,
    "coin-change": coinChange,
    "best-time-to-buy-sell-stock": bestTimeToBuySellStock,
    "jump-game": jumpGame,
    "non-overlapping-intervals": nonOverlappingIntervals
};
