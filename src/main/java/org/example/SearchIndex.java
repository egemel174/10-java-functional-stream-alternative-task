package org.example;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.*;

public class SearchIndex {

    public record Result(
            String fileName,
            int startLine,
            int endLine,
            String sentence
    ) {}

    public static Map<String, Set<Result>> add(
            Map<String, Set<Result>> index,
            Map<String, String> texts) {

        return texts.entrySet().stream()
                .flatMap(file -> Pattern.compile("[^.!?]+[.!?]*")
                        .matcher(file.getValue())
                        .results()
                        .filter(match -> !match.group().isBlank())
                        .map(match -> new Result(
                                file.getKey(),
                                (int) file.getValue()
                                        .substring(0, match.start())
                                        .chars().filter(c -> c == '\n').count() + 1,
                                (int) file.getValue()
                                        .substring(0, match.end())
                                        .chars().filter(c -> c == '\n').count() + 1,
                                match.group().strip()
                        )))
                .flatMap(result -> Pattern.compile("[\\p{L}\\p{N}]+")
                        .matcher(result.sentence().toLowerCase(Locale.ROOT))
                        .results()
                        .map(match -> match.group())
                        .flatMap(word -> IntStream.range(0, word.length() - 2)
                                .boxed()
                                .flatMap(start -> IntStream.rangeClosed(
                                                start + 3, word.length())
                                        .mapToObj(end -> word.substring(start, end))))
                        .distinct()
                        .map(key -> Map.entry(key, result)))
                .collect(
                        () -> index,
                        (map, entry) -> map
                                .computeIfAbsent(entry.getKey(),
                                        key -> new HashSet<>())
                                .add(entry.getValue()),
                        (left, right) -> right.forEach((key, results) ->
                                left.computeIfAbsent(key,
                                        k -> new HashSet<>()).addAll(results))
                );
    }
}