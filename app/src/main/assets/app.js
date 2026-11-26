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

form.addEventListener("submit", (event) => {
    event.preventDefault();
    error.hidden = true;

    if (!window.Storylab) {
        error.textContent = "Для генерации откройте эту страницу в приложении Storylab для Android.";
        error.hidden = false;
        return;
    }

    if (edited && story.value.trim() && !window.confirm("Заменить отредактированный текст новой историей?")) {
        return;
    }

    const fields = new FormData(form);
    const result = JSON.parse(window.Storylab.generate(
        fields.get("name"), fields.get("traits"), fields.get("place"),
        fields.get("genre"), fields.get("length"),
    ));
    if (result.error) {
        error.textContent = result.error;
        error.hidden = false;
        return;
    }

    story.value = result.story;
    edited = false;
    updateCount();
});
