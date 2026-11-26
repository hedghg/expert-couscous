package ru.storylab;

import static ru.storylab.StoryGenerator.Genre;
import static ru.storylab.StoryGenerator.Length;

public final class StoryGeneratorCheck {
    public static void main(String[] args) {
        StoryGenerator generator = new StoryGenerator();
        String[][] places = {
            {"Река", "Горный", "Река у старого дома тёти Анны", "Приют у самой вершины горы Снег"},
            {"Музей", "Маяк", "Музей возле дома тёти Анны Гор", "Маяк у самой кромки берега моря"},
            {"Теплица", "Склад", "Теплица у дома тёти Анны Гор", "Склад на месте старого дома Анны"}
        };
        int checked = 0;
        for (Genre genre : Genre.values()) {
            for (String place : places[genre.ordinal()]) {
                for (Length length : Length.values()) {
                    for (String traits : new String[]{"Храбрая", "Общительная", "Наблюдательная",
                            "очень смелая добрая и упорная в трудных ситуациях",
                            "добрая и общительная в любой новой непривычной компании",
                            "вдумчивая и наблюдательная в любой новой непривычной ситуации"}) {
                        String name = place.split(" ").length == 1 ? "Лина" : "Лина де Ла Вега";
                        String first = generator.generate(name, traits, place, genre, length);
                        String second = generator.generate(name, traits, place, genre, length);
                        require(!first.equals(second), "Repeated ending for " + genre + " / " + place);
                        for (String story : new String[]{first, second}) {
                            assertFormat(story, length);
                            require(story.contains(name) && story.contains(traits) && story.contains(place),
                                    "A parameter disappeared from " + genre + " / " + place);
                            require(!story.matches("(?s).*%[a-z]+%.*"), "Unresolved template placeholder");
                            checked++;
                        }
                    }
                }
            }
            String first = generator.generate("Лина", "Наблюдательная", "Ветрово", genre, Length.STANDARD);
            String second = generator.generate("Лина", "Наблюдательная", "Ветрово", genre, Length.STANDARD);
            require(!first.equals(second), "Repeated plot for " + genre);
        }

        String quick = generator.generate("Лина", "Смелая", "Старый маяк", Genre.MYSTERY, Length.STANDARD);
        String careful = generator.generate("Лина", "Осторожная", "Старый маяк", Genre.MYSTERY, Length.STANDARD);
        require(quick.contains("открыть окно") && careful.contains("следить за нитью из комнаты"),
                "Character traits did not influence the decision");
        String museum = generator.generate("Лина", "Смелая", "Городской музей", Genre.MYSTERY, Length.STANDARD);
        require(quick.contains("поплавок") && museum.contains("витрин"), "Location did not influence the plot");

        String literal = generator.generate("Ада %place% $1", "Смелая", "Горный приют", Genre.ADVENTURE, Length.SHORT);
        require(literal.contains("Ада %place% $1"), "User input was interpreted as a template");
        try {
            generator.generate("  ", "Смелая", "Горный приют", Genre.ADVENTURE, Length.SHORT);
            throw new AssertionError("Blank character name was accepted");
        } catch (IllegalArgumentException expected) {
            require(expected.getMessage().contains("Имя"), "Error should identify the failed field");
        }
        System.out.println("Storylab: checked " + checked + " stories and generator behavior.");
    }

    private static void assertFormat(String story, Length length) {
        int words = StoryGenerator.wordCount(story);
        int paragraphs = story.split("\n\n").length;
        boolean correct = switch (length) {
            case SHORT -> 50 <= words && words <= 80 && 1 <= paragraphs && paragraphs <= 2;
            case STANDARD -> 100 <= words && words <= 200 && 3 <= paragraphs && paragraphs <= 4;
            case LONG -> 250 <= words && words <= 400 && 5 <= paragraphs && paragraphs <= 8;
        };
        require(correct, length + " generated " + words + " words and " + paragraphs + " paragraphs:\n" + story);
    }

    private static void require(boolean success, String message) {
        if (!success) {
            throw new AssertionError(message);
        }
    }
}
