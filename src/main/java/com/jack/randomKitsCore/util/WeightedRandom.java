package com.jack.randomKitsCore.util;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.ToDoubleFunction;

public final class WeightedRandom {

    private WeightedRandom() {}

    /**
     * Picks one item from the list using weighted random selection.
     * Each item's probability = its weight / sum of all weights.
     */
    public static <T> T pick(List<T> items, ToDoubleFunction<T> weightFn) {
        if (items.isEmpty()) throw new IllegalArgumentException("Cannot pick from empty list");
        if (items.size() == 1) return items.getFirst();

        double total = 0;
        for (T item : items) total += weightFn.applyAsDouble(item);

        double roll = ThreadLocalRandom.current().nextDouble(total);
        double accumulated = 0;
        for (T item : items) {
            accumulated += weightFn.applyAsDouble(item);
            if (roll < accumulated) return item;
        }
        return items.getLast();
    }
}
