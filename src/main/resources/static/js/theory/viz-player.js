/*
 * Step-through animation player for the Theory tab.
 *
 * Every <div class="viz" data-viz="slug"> in a theory fragment
 * (templates/theory/*.html) becomes a player for the tracer registered under
 * that slug in tracers.js. data-viz-input (JSON) overrides the tracer's
 * default input, e.g. data-viz-input='{"s": "([)]"}'.
 *
 * A player is used rather than a GIF on purpose: learners can pause, step
 * back and replay at their own pace, and guess the next step before
 * revealing it, which studies of algorithm animations found matters more
 * than watching a fixed loop. It never starts playing by itself, so motion
 * only happens on request (and reduced-motion users get no transitions,
 * see theory.css).
 *
 * Controls: restart, back, play/pause, next, a step slider and a speed
 * choice. With the player focused: Left/Right step, Space plays/pauses,
 * Home restarts.
 */
import { TRACERS } from "./tracers.js";

const SPEEDS = { slow: 2200, normal: 1300, fast: 650 }; // milliseconds per step

/** Creates an element with a class and optional text. */
function el(tag, className, text) {
    const element = document.createElement(tag);
    if (className) {
        element.className = className;
    }
    if (text !== undefined) {
        element.textContent = text;
    }
    return element;
}

/** Draws one frame into the stage, caption and variable chips. */
function render(frame, { stage, caption, vars }) {
    stage.replaceChildren();
    for (const row of frame.rows) {
        const line = el("div", `viz-row viz-row-${row.kind || "cells"}`);
        line.append(el("div", "viz-label", row.label || ""));
        const cells = el("div", "viz-cells");
        // Bars are scaled to the row's largest absolute value.
        const max = Math.max(1, ...row.cells.map((c) => Math.abs(c.value ?? 0)));
        row.cells.forEach((data, index) => {
            const slot = el("div", "viz-slot");
            const box = el("div", "viz-cell", data.text);
            if (data.state) {
                box.dataset.state = data.state;
            }
            if (row.kind === "bars" && data.value !== undefined) {
                // A plain number 0-100; theory.css turns it into pixels.
                box.style.setProperty("--bar", String(Math.round((Math.abs(data.value) / max) * 100)));
            }
            slot.append(box, el("div", "viz-mark", row.marks?.[index] ?? ""));
            cells.append(slot);
        });
        line.append(cells);
        stage.append(line);
    }
    caption.textContent = frame.caption;
    vars.replaceChildren(...(frame.vars || []).map(([name, value]) => {
        const chip = el("span", "viz-var");
        chip.append(el("span", "viz-var-name", name), el("span", "viz-var-value", String(value)));
        return chip;
    }));
}

/** Turns one .viz element into a player. */
function mount(host) {
    const tracer = TRACERS[host.dataset.viz];
    if (!tracer) {
        host.textContent = `No animation is registered for "${host.dataset.viz}".`;
        return;
    }
    let input = {};
    try {
        input = host.dataset.vizInput ? JSON.parse(host.dataset.vizInput) : {};
    } catch {
        host.textContent = "This animation's input is not valid JSON.";
        return;
    }
    const frames = tracer(input);

    const stage = el("div", "viz-stage");
    const caption = el("p", "viz-caption");
    caption.setAttribute("aria-live", "polite");
    const vars = el("div", "viz-vars");
    const controls = el("div", "viz-controls");

    const button = (label, title) => {
        const b = el("button", "viz-button", label);
        b.type = "button";
        b.title = title;
        b.setAttribute("aria-label", title);
        return b;
    };
    const restart = button("⏮", "Restart");
    const back = button("◀", "Previous step");
    const play = button("▶", "Play");
    const next = button("▶|", "Next step");
    const slider = el("input", "viz-slider");
    Object.assign(slider, { type: "range", min: 0, max: frames.length - 1, value: 0 });
    slider.setAttribute("aria-label", "Step");
    const counter = el("span", "viz-counter");
    const speed = el("select", "viz-speed");
    speed.setAttribute("aria-label", "Speed");
    for (const name of Object.keys(SPEEDS)) {
        const option = el("option", "", name);
        option.value = name;
        option.selected = name === "normal";
        speed.append(option);
    }
    controls.append(restart, back, play, next, slider, counter, speed);

    host.replaceChildren(stage, caption, vars, controls);
    host.tabIndex = 0;
    host.setAttribute("role", "group");
    host.setAttribute("aria-label", host.dataset.vizTitle || "Step-by-step animation");

    let step = 0;
    let timer = null;

    const show = (index) => {
        step = Math.max(0, Math.min(frames.length - 1, index));
        render(frames[step], { stage, caption, vars });
        slider.value = String(step);
        counter.textContent = `${step + 1} / ${frames.length}`;
        back.disabled = step === 0;
        next.disabled = step === frames.length - 1;
        if (step === frames.length - 1) {
            pause();
        }
    };
    const pause = () => {
        clearInterval(timer);
        timer = null;
        play.textContent = "▶";
        play.title = "Play";
        play.setAttribute("aria-label", "Play");
    };
    const start = () => {
        if (step === frames.length - 1) {
            show(0); // play again from the start once it has finished
        }
        play.textContent = "⏸";
        play.title = "Pause";
        play.setAttribute("aria-label", "Pause");
        timer = setInterval(() => show(step + 1), SPEEDS[speed.value]);
    };
    const toggle = () => (timer ? pause() : start());

    restart.addEventListener("click", () => { pause(); show(0); });
    back.addEventListener("click", () => { pause(); show(step - 1); });
    next.addEventListener("click", () => { pause(); show(step + 1); });
    play.addEventListener("click", toggle);
    slider.addEventListener("input", () => { pause(); show(Number(slider.value)); });
    speed.addEventListener("change", () => {
        if (timer) {
            pause();
            start();
        }
    });
    host.addEventListener("keydown", (event) => {
        if (event.target.closest("select, input")) {
            return; // the slider and the speed list handle their own keys
        }
        const actions = {
            ArrowRight: () => { pause(); show(step + 1); },
            ArrowLeft: () => { pause(); show(step - 1); },
            Home: () => { pause(); show(0); },
            " ": toggle
        };
        if (actions[event.key]) {
            event.preventDefault();
            actions[event.key]();
        }
    });

    show(0);
}

document.querySelectorAll(".viz[data-viz]").forEach(mount);
