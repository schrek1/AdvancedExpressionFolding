package data;

import java.util.Objects;
import java.time.Clock;

import static java.util.Objects.requireNonNull;

public class ConstructorAssignmentNonNullTestData {

    private final Settings settings;
    private final Clock clock;
    private final String label;

    ConstructorAssignmentNonNullTestData(@NonNull Settings settings, @NonNull Clock clock) {
        this.settings = settings;
        this.clock = clock;
        this.label = "policy";
    }

    ConstructorAssignmentNonNullTestData(@NonNull Settings settings, @NonNull Clock clock, @NonNull String label) {
        this.clock = clock;
        this.settings = settings;
        this.label = label;
    }

    ConstructorAssignmentNonNullTestData(Settings settings, String label) {
        System.out.println("creating");
        this.settings = settings!!;
        this.clock = Clock.systemUTC();
        this.label = label;
    }

    ConstructorAssignmentNonNullTestData(Settings settings, Clock clock, Settings other) {
        this.settings = settings.copy()!!;
        this.clock = clock!!;
        this.label = clock!!.toString();
    }

    ConstructorAssignmentNonNullTestData(@NonNull Settings settings) {
        this.settings = settings;
        this.label = requireNotNull(settings) { "again" }.name();
        this.clock = Clock.systemUTC();
    }

    void notAConstructor(Settings settings) {
        Settings kept = settings!!;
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
