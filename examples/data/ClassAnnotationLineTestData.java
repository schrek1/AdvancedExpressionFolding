package data;

import java.util.logging.Logger;

/** Base converter. */
abstract class BaseConverter {
    private static final Logger log = Logger.getLogger("BaseConverter");

    abstract String convert(String value);
}

public class ClassAnnotationLineTestData {

    /** Talks to one endpoint. */
    private static final class Gateway {
        private final String endpoint;

        private Gateway(String endpoint) {
            this.endpoint = endpoint;
        }

        String describe() {
            return "gateway " + endpoint;
        }
    }

    @Deprecated
    public static class Invoice {
        private static final Logger log = Logger.getLogger("Invoice");

        private final String id;
        private final int amount;

        public Invoice(String id, int amount) {
            this.id = id;
            this.amount = amount;
        }

        public String getId() {
            return id;
        }

        public int getAmount() {
            return amount;
        }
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
        private String id;
        private String note;

        public String getId() {
            return id;
        }
    }
}
