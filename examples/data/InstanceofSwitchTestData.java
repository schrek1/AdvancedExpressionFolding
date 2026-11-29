package data;

public class InstanceofSwitchTestData {

    sealed interface Shape permits Circle, Square, Triangle {
    }

    record Circle(double r) implements Shape {
    }

    record Square(double side) implements Shape {
    }

    record Triangle(double base, double height) implements Shape {
    }

    double area(Shape shape) {
        double area = 0;
        if (shape instanceof Circle c) {
            area = Math.PI * c.r() * c.r();
        } else if (shape instanceof Square s) {
            area = s.side() * s.side();
        }
        return area;
    }

    String describe(Object value) {
        if (value instanceof Integer number) {
            return "number " + number;
        } else if (value instanceof String text) {
            return "text " + text;
        } else if (value instanceof Shape) {
            return "shape";
        } else {
            return "unknown";
        }
    }

    double recordPatterns(Shape shape) {
        if (shape instanceof Circle(double r)) {
            return r * r;
        } else if (shape instanceof Triangle(double base, double height)) {
            return base * height / 2;
        } else {
            return 0;
        }
    }

    String singleCheck(Object value) {
        if (value instanceof String text) {
            return text;
        }
        return "";
    }

    String singleCheckWithElse(Object value) {
        if (value instanceof String text) {
            return text;
        } else {
            return "";
        }
    }

    String differentVariables(Object first, Object second) {
        if (first instanceof String text) {
            return text;
        } else if (second instanceof Integer number) {
            return "number " + number;
        }
        return "";
    }

    String guardedCondition(Object value) {
        if (value instanceof String text && !text.isEmpty()) {
            return text;
        } else if (value instanceof Integer number) {
            return "number " + number;
        }
        return "";
    }

    double guardedCases(Shape shape) {
        if (shape instanceof Circle c && c.r() > 0) {
            return c.r();
        } else if (shape instanceof Square s && s.side() > 0 && s.side() < 100) {
            return s.side();
        } else {
            return 0;
        }
    }

    String guardWithoutBinding(Object value, int limit) {
        if (value instanceof String && limit > 0) {
            return "text";
        } else if (value instanceof Integer number) {
            return "number " + number;
        }
        return "";
    }

    String guardInOrChain(Object value) {
        if (value instanceof String text || value == null) {
            return "text";
        } else if (value instanceof Integer number) {
            return "number " + number;
        }
        return "";
    }

    String guardInParentheses(Object value) {
        if ((value instanceof String text) && !text.isEmpty()) {
            return text;
        } else if (value instanceof Integer number) {
            return "number " + number;
        }
        return "";
    }

    String guardInNestedParentheses(Object value) {
        if (((value instanceof String text)) && text.length() > 3) {
            return text;
        } else if ((value instanceof Integer number)) {
            return "number " + number;
        }
        return "";
    }

    String otherConditionInChain(Object value) {
        if (value instanceof String text) {
            return text;
        } else if (value == null) {
            return "null";
        } else if (value instanceof Integer number) {
            return "number " + number;
        }
        return "";
    }

    String multiStatementBranch(Object value) {
        if (value instanceof String text) {
            String trimmed = text.trim();
            return trimmed;
        } else if (value instanceof Integer number) {
            return "number " + number;
        }
        return "";
    }

    String methodCallSubject() {
        if (load() instanceof String text) {
            return text;
        } else if (load() instanceof Integer number) {
            return "number " + number;
        }
        return "";
    }

    double commentedDefault(Object value) {
        if (value instanceof String text) {
            return Double.parseDouble(text);
        } else if (value instanceof Long number) {
            return number.doubleValue();
        } else {
            // should not happen; log and fail
            // callers validate the value first
            throw new IllegalArgumentException("unexpected " + value);
        }
    }

    String commentedCases(Object value) {
        if (value instanceof String text) {
            // already trimmed by the caller
            return text;
        } else if (value instanceof Integer number) {
            // counts start at zero
            return "number " + number;
        } else if (value instanceof Shape) {
            return "shape";
        }
        return "";
    }

    double toAmount(Object value) {
        if (value instanceof String text) {
            return Double.parseDouble(text);
        } else if (value instanceof Integer number) {
            return number.doubleValue();
        } else if (value instanceof Long number) {
            return number.doubleValue();
        } else {
            // only the types above are expected
            throw new IllegalArgumentException("unexpected type: " + value);
        }
    }

    String fourCases(Object value) {
        if (value instanceof String text) {
            return text;
        } else if (value instanceof Integer number) {
            return "int " + number;
        } else if (value instanceof Long number) {
            return "long " + number;
        } else if (value instanceof Shape) {
            return "shape";
        }
        return "";
    }

    String commentedLastCase(Object value) {
        if (value instanceof String text) {
            return text;
        } else if (value instanceof Integer number) {
            // counts start at zero
            return "number " + number;
        }
        return "";
    }

    String commentInCondition(Object value) {
        if (value /* raw input */ instanceof String text) {
            return text;
        } else if (value instanceof Integer number) {
            return "number " + number;
        }
        return "";
    }

    String commentAfterStatement(Object value) {
        if (value instanceof String text) {
            return text;
            // trailing note
        } else if (value instanceof Integer number) {
            return "number " + number;
        }
        return "";
    }

    String withoutBraces(Object value) {
        if (value instanceof String text)
            return text;
        else if (value instanceof Integer number)
            return "number " + number;
        return "";
    }

    private Object load() {
        return "value";
    }
}
