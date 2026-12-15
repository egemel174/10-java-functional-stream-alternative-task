package org.example;

import java.util.*;

public class Main {

    public static void main(String[] args) {

        Map<String, Set<SearchIndex.Result>> index = new HashMap<>();

        Map<String, String> texts = Map.of(
                "ribes.txt", "Крыжовник распространен на Кавказе.",
                "concrete.txt", "Распространенной ошибкой является добавление воды."
        );

        SearchIndex.add(index, texts);

        index.getOrDefault("распро", Collections.emptySet())
                .forEach(System.out::println);
    }
}