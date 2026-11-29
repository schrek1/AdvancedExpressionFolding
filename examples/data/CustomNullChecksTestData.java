package data;

import java.util.Objects;

import com.google.common.base.Preconditions;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;

public class CustomNullChecksTestData {

    private final Catalog catalog = new Catalog();

    public String find(String sku, String warehouse) {
        var item = Checks.requireNotNull(catalog.lookup(sku));
        var shelf = Checks.requireNotNull(catalog.lookup(warehouse), "Unknown warehouse");
        var copy = Checks.requireNotNull(sku);
        return item + shelf + copy;
    }

    public void bodyShapes(String sku) {
        Checks.requireNotNull(sku);
        StateChecks.checkNotNull(catalog.lookup(sku));
        ThrowingChecks.requireNotNull(sku);
        ThrowingChecks.requireNotNull(catalog.lookup(sku), "Unknown sku");
        DirectChecks.requireNonNull(sku);
        DelegatingChecks.requireNotNull(sku);
        DelegatingChecks.requireNotNull(sku, "Missing sku");
    }

    public void guava(String sku) {
        Preconditions.checkNotNull(sku);
        Preconditions.checkNotNull(catalog.lookup(sku));
        Preconditions.checkNotNull(sku, "sku is required");
    }

    public String expressions(String sku, String fallback) {
        return Checks.requireNotNull(sku == null ? fallback : sku);
    }

    public void notFolded(String sku) {
        LoggingChecks.requireNotNull(sku);
        DefaultingChecks.requireNotNull(sku);
        NullableChecks.requireNotNull(sku);
        new InstanceChecks().requireNotNull(sku);
        Checks.requireNotNull(sku, () -> "sku");
    }

    static class Catalog {
        String lookup(String key) {
            return key;
        }
    }

    static final class Checks {
        static <T> T requireNotNull(T value) {
            return requireNotNull(value, "Value mustn't be null");
        }

        static <T> T requireNotNull(T value, String message) {
            checkArgument(value != null, message);
            return Objects.requireNonNull(value);
        }

        static <T> T requireNotNull(T value, java.util.function.Supplier<String> message) {
            return value;
        }
    }

    static final class StateChecks {
        static <T> T checkNotNull(T value) {
            checkState(value != null, "Not ready");
            return value;
        }
    }

    static final class ThrowingChecks {
        static <T> T requireNotNull(T value) {
            if (value == null) {
                throw new NullPointerException();
            }
            return value;
        }

        static <T> T requireNotNull(T value, String message) {
            if (value == null) throw new IllegalStateException(message);
            return value;
        }
    }

    static final class DirectChecks {
        static <T> T requireNonNull(T value) {
            return Preconditions.checkNotNull(value);
        }
    }

    static final class DelegatingChecks {
        static <T> T requireNotNull(T value) {
            return requireNotNull(value, "Missing value");
        }

        static <T> T requireNotNull(T value, String message) {
            return DirectChecks.requireNonNull(value);
        }
    }

    static final class LoggingChecks {
        static <T> T requireNotNull(T value) {
            if (value == null) {
                System.out.println("missing");
            }
            return value;
        }
    }

    static final class DefaultingChecks {
        static String requireNotNull(String value) {
            return value == null ? "" : value;
        }
    }

    static final class NullableChecks {
        static <T> T requireNotNull(T value) {
            checkArgument(value == null, "Must be null");
            return value;
        }
    }

    static final class InstanceChecks {
        <T> T requireNotNull(T value) {
            return Objects.requireNonNull(value);
        }
    }
}
