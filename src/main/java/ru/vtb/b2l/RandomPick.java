package ru.vtb.b2l;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

final class RandomPick {

    private RandomPick() {
    }

    static <T> T getRandomFromList(List<T> list) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("Не удалось получить случайный элемент: список пуст");
        }
        return list.get(ThreadLocalRandom.current().nextInt(list.size()));
    }
}
