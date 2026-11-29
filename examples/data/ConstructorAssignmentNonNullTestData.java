package data;

import java.util.Objects;
import java.time.Clock;

import static java.util.Objects.requireNonNull;

public class ConstructorAssignmentNonNullTestData {

    private final Settings settings;
    private final Clock clock;
    private final String label;

    ConstructorAssignmentNonNullTestData(Settings settings, Clock clock) {
        this.settings = requireNonNull(settings);
        this.clock = Objects.requireNonNull(clock, "clock");
        this.label = "policy";
    }

    ConstructorAssignmentNonNullTestData(Settings settings, Clock clock, String label) {
        Objects.requireNonNull(settings);
        this.clock = requireNonNull(clock);
        if (label == null) {
            throw new NullPointerException("label");
        }
        this.settings = settings;
        this.label = label;
    }

    ConstructorAssignmentNonNullTestData(Settings settings, String label) {
        System.out.println("creating");
        this.settings = requireNonNull(settings);
        this.clock = Clock.systemUTC();
        this.label = label;
    }

    ConstructorAssignmentNonNullTestData(Settings settings, Clock clock, Settings other) {
        this.settings = requireNonNull(settings.copy());
        this.clock = requireNonNull(clock);
        this.label = requireNonNull(clock).toString();
    }

    ConstructorAssignmentNonNullTestData(Settings settings) {
        this.settings = requireNonNull(settings);
        this.label = requireNonNull(settings, "again").name();
        this.clock = Clock.systemUTC();
    }

    void notAConstructor(Settings settings) {
        Settings kept = requireNonNull(settings);
        System.out.println(kept);
    }

    static class Settings {
        Settings copy() {
            return this;
        }

        String name() {
            return "settings";
        }
    }
}
