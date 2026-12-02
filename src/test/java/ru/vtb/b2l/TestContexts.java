package ru.vtb.b2l;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

final class TestContexts {

    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-03-15T10:20:30Z"), ZoneId.of("Europe/Moscow"));

    static final Map<String, List<String>> TERMINALS = Map.of(
            "fl", List.of("11111111", "22222222"),
            "corp", List.of("33333333"));

    private TestContexts() {
    }

    static GenerationContext context() {
        return new GenerationContext(CLOCK,
                () -> LocalDate.of(2026, 3, 14),
                Bin::genRandAccNumWithOnlyVtbBin,
                () -> "Moscow",
                "VTB Bank",
                () -> "44444444",
                TERMINALS::get);
    }
}
