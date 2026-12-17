package atalass.client;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Одна клавиша в разделе «Бинды». Код 0 = не назначена. */
final class Bind {
    final String id;
    final String label;
    final IntSupplier get;
    final IntConsumer set;
    /** Если не null, клиент сам следит за клавишей и вызывает действие. */
    final Runnable action;
    boolean held;

    Bind(String id, String label, IntSupplier get, IntConsumer set, Runnable action) {
        this.id = id;
        this.label = label;
        this.get = get;
        this.set = set;
        this.action = action;
    }
}
