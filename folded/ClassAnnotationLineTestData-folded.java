package data;

import java.util.logging.Logger;

/** Base converter. */
abstract class BaseConverter {

    abstract String convert(String value);
}

public class ClassAnnotationLineTestData {

    /** Talks to one endpoint. */
    private static final class Gateway {
        private final String endpoint;

        String describe() {
            return "gateway " + endpoint;
        }
    }

    @Deprecated
    public static class Invoice {

        private final String id;
        private final int amount;
    }

    static class Shape {
        private String name;

        static class Builder {
            private String name;

            Builder name(String name) {
                this.name = name;
                return this;
            }
        }
    }

    static class Order {
        @Getter private String id;
        private String note;
    }
}
