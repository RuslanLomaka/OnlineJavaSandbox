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
    "number-of-islands": numberOfIslands
};
