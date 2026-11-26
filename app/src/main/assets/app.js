"use strict";

const form = document.getElementById("parameters");
const story = document.getElementById("story");
const count = document.getElementById("count");
const error = document.getElementById("error");
const genre = document.getElementById("genre");
const place = document.getElementById("place");
const placeHint = document.getElementById("place-hint");
const places = {
    ADVENTURE: ["Речная переправа", "горный приют"],
    MYSTERY: ["Городской музей", "старый маяк"],
    SCI_FI: ["Оранжерея на станции", "мастерская роботов"],
};

let edited = false;

function updatePlaceHint() {
    const [first, second] = places[genre.value];
    place.placeholder = first;
    placeHint.textContent = `Например, ${first.toLowerCase()} или ${second}.`;
}

function updateCount() {
    const words = story.value.match(/[\p{L}\p{N}]+(?:[-’'][\p{L}\p{N}]+)*/gu) || [];
    count.textContent = story.value.trim() ? `Слов: ${words.length}` : "";
}

genre.addEventListener("change", updatePlaceHint);
story.addEventListener("input", () => {
    edited = true;
    updateCount();
});

async function generate(fields) {
    if (window.Storylab) {
        return JSON.parse(window.Storylab.generate(
            fields.get("name"), fields.get("traits"), fields.get("place"),
            fields.get("genre"), fields.get("length"),
        ));
    }

    if (location.protocol === "file:") {
        return { error: "Запустите Storylab на компьютере и откройте адрес из терминала." };
    }

    const response = await fetch("/generate", { method: "POST", body: new URLSearchParams(fields) });
    const text = await response.text();
    return response.ok ? { story: text } : { error: text };
}

const submit = form.querySelector('button[type="submit"]');
form.addEventListener("submit", async (event) => {
    event.preventDefault();
    error.hidden = true;

    if (edited && story.value.trim() && !window.confirm("Заменить отредактированный текст новой историей?")) {
        return;
    }

    submit.disabled = true;
    story.readOnly = true;
    try {
        const result = await generate(new FormData(form));
        if (result.error) {
            error.textContent = result.error;
            error.hidden = false;
            return;
        }

        story.value = result.story;
        edited = false;
        updateCount();
    } catch {
        error.textContent = "Не удалось создать историю. Проверьте, что Storylab запущен, и повторите попытку.";
        error.hidden = false;
    } finally {
        submit.disabled = false;
        story.readOnly = false;
    }
});
