package data;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SingleStatementIfOneLinerTestData {

    static class Template {
        boolean fixedReturnUrl;
        boolean fixedNotifyUrl;
    }

    static class Validator {
        List<String> validate(String field) {
            return List.of(field);
        }
    }

    static class InvalidOrderException extends RuntimeException {
        InvalidOrderException(Set<String> violations) {
            super(violations.toString());
        }
    }

    // independent checks, each with one statement
    void validate(Template template, Validator validator) {
        Set<String> violations = new HashSet<>();
        if (!template.fixedReturnUrl) {
            violations.addAll(validator.validate("returnUrl"));
        }
        if (!template.fixedNotifyUrl) {
            violations.addAll(validator.validate("notifyUrl"));
        }
        if (!violations.isEmpty()) {
            throw new InvalidOrderException(violations);
        }
    }

    // assignment and compound assignment
    int total(int[] values, boolean doubled) {
        int sum = 0;
        for (int value : values) {
            if (value > 0) {
                sum += value;
            }
        }
        if (doubled) {
            sum = sum * 2;
        }
        return sum;
    }

    // IllegalArgumentException / IllegalStateException stay with kotlinPreconditions
    void precondition(String name, boolean ready) {
        if (name == null) {
            throw new IllegalArgumentException("name is required");
        }
        if (!ready) {
            throw new IllegalStateException();
        }
    }

    // the one-line result would pass the right margin
    void tooLong(List<String> errors, String customerName, String productName, boolean verbose) {
        if (verbose && errors.isEmpty()) {
            errors.add("Customer " + customerName + " ordered " + productName + " but nothing was validated");
        }
    }

    // a comment inside keeps the block
    void commented(List<String> errors) {
        if (errors.isEmpty()) {
            // nothing to report
            errors.add("none");
        }
    }

    // a nested statement in the body keeps the block
    void nested(List<String> errors, List<String> names) {
        if (!names.isEmpty()) {
            names.forEach(name -> { errors.add(name); });
        }
    }

    // two statements keep the block
    void two(List<String> errors) {
        if (errors.isEmpty()) {
            errors.add("none");
            errors.add("really none");
        }
    }

    // an else keeps the block
    void withElse(List<String> errors) {
        if (errors.isEmpty()) {
            errors.add("none");
        } else {
            errors.clear();
        }
    }
}
