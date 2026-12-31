// Navbar menus are <details> elements (they work without this script).
// This adds the behaviour people expect from menus: only one open at a time,
// and closing on an outside click or the Escape key. The mobile hamburger
// toggle (.navbar-toggle) is also a <details>, so it gets the outside-click/
// Escape behaviour too, but stays out of the "only one open at a time" group
// since the Data Structures/Algorithms menus live inside it on mobile.
//
// It also drives the problem palette (<dialog id="palette"> in
// fragments/navbar.html): Ctrl+K, Cmd+K, "/" or the search button opens it,
// typing filters the server-rendered links, the arrow keys move the
// selection, Enter opens it. See setUpPalette() below.
(() => {
    "use strict";

    const menus = [...document.querySelectorAll("details.nav-menu")];
    const allDetails = [...document.querySelectorAll(".navbar details")];

    const closeAll = (except) => {
        menus.forEach((menu) => {
            if (menu !== except) {
                menu.open = false;
            }
        });
    };

    menus.forEach((menu) => {
        menu.addEventListener("toggle", () => {
            if (menu.open) {
                closeAll(menu);
            }
        });
    });

    document.addEventListener("click", (event) => {
        if (!event.target.closest("details.nav-menu")) {
            closeAll(null);
        }
        if (!event.target.closest(".navbar")) {
            allDetails.forEach((details) => {
                details.open = false;
            });
        }
    });

    document.addEventListener("keydown", (event) => {
        // The palette is a modal <dialog>: it closes itself on Escape.
        if (event.key === "Escape" && !document.getElementById("palette")?.open) {
            const open = allDetails.find((details) => details.open);
            if (open) {
                open.open = false;
                open.querySelector("summary").focus();
            }
        }
    });

    setUpPalette();

    // Problem palette. Matching is by words: every word typed must start a
    // word of the entry's data-search text ("bin se" finds Binary Search),
    // so it stays predictable without a fuzzy-search library.
    function setUpPalette() {
        const dialog = document.getElementById("palette");
        const openButton = document.getElementById("paletteOpen");
        const input = document.getElementById("paletteInput");
        const empty = document.getElementById("paletteEmpty");
        if (!dialog || !openButton || !input) {
            return;
        }
        const items = [...dialog.querySelectorAll(".palette-item")];
        const words = (text) => text.toLowerCase().split(/[^a-z0-9]+/).filter(Boolean);
        const index = items.map((item) => words(item.dataset.search || item.textContent));
        let visible = items;
        let selected = 0;

        const select = (position) => {
            if (visible.length === 0) {
                return;
            }
            selected = (position + visible.length) % visible.length;
            visible.forEach((item, i) => item.setAttribute("aria-selected", String(i === selected)));
            visible[selected].scrollIntoView({ block: "nearest" });
            input.setAttribute("aria-activedescendant", visible[selected].id);
        };

        const filter = () => {
            const query = words(input.value);
            visible = items.filter((item, i) => query.every(
                (typed) => index[i].some((word) => word.startsWith(typed))));
            items.forEach((item) => {
                item.parentElement.hidden = !visible.includes(item);
                item.setAttribute("aria-selected", "false");
            });
            empty.hidden = visible.length > 0;
            select(0);
        };

        const open = () => {
            if (dialog.open) {
                return;
            }
            input.value = "";
            filter();
            dialog.showModal();
            input.focus();
        };

        // aria-activedescendant needs ids on the options.
        items.forEach((item, i) => { item.id = `palette-option-${i}`; });

        openButton.addEventListener("click", open);
        input.addEventListener("input", filter);
        input.addEventListener("keydown", (event) => {
            if (event.key === "ArrowDown") {
                event.preventDefault();
                select(selected + 1);
            } else if (event.key === "ArrowUp") {
                event.preventDefault();
                select(selected - 1);
            } else if (event.key === "Enter" && visible[selected]) {
                event.preventDefault();
                visible[selected].click();
            }
        });
        // A click on the dimmed backdrop (the dialog itself, outside the box) closes it.
        dialog.addEventListener("click", (event) => {
            if (event.target === dialog) {
                dialog.close();
            }
        });
        dialog.addEventListener("close", () => openButton.focus());

        document.addEventListener("keydown", (event) => {
            const typing = event.target.closest("input, textarea, [contenteditable], .monaco-editor");
            // Ctrl+K is left alone inside the code editor: Monaco uses it to
            // start chords such as Ctrl+K Ctrl+C (comment out).
            const inEditor = event.target.closest(".monaco-editor");
            const shortcut = (event.ctrlKey || event.metaKey) && event.key.toLowerCase() === "k";
            if ((shortcut && !inEditor) || (event.key === "/" && !typing)) {
                event.preventDefault();
                open();
            }
        });
    }
})();
