package data;

import java.time.Instant;

public class GuardReturnWhenTernaryTestData {

    enum Phase { OFF, PREPARATION, NOTICED, ENFORCED }

    // brace-less guards and a final ternary
    static Phase of(boolean enabled, Instant rollout, Instant deadline, Instant now) {
        if (!enabled) return Phase.OFF;
        if (now.isBefore(rollout) || !deadline.isAfter(rollout)) return Phase.PREPARATION;
        return now.isBefore(deadline) ? Phase.NOTICED : Phase.ENFORCED;
    }

    // brace and brace-less guards mixed
    String mixed(String name, int size) {
        if (name == null) {
            return "unknown";
        }
        if (size == 0) return "empty";
        return name + size;
    }

    // one guard plus a final ternary
    String oneGuard(String name, int size) {
        if (size < 0) return "invalid";
        return name.isEmpty() ? "blank" : name;
    }

    // the ternary split over lines, colon at the start of the line
    String ternaryOverLines(String name, int size) {
        if (size < 0) return "invalid";
        return name.isEmpty() ? "blank"
            : name;
    }

    // a ternary alone is not a chain
    String ternaryOnly(String name) {
        return name.isEmpty() ? "blank" : name;
    }

    // one guard and a plain return is not a chain
    String oneGuardPlainReturn(String name) {
        if (name == null) return "unknown";
        return name;
    }

    // a nested ternary in the final return stays whole
    String nestedFinalTernary(String name, int size) {
        if (name == null) return "unknown";
        if (size == 0) return "empty";
        return size == 1 ? name : size == 2 ? name + name : name + size;
    }

    // a comment between the guards breaks the chain
    String commentBetween(int size) {
        if (size == 0) return "empty";
        // the common case
        if (size < 10) return "small";
        return "large";
    }

    // a guard with an else is not a link
    String elseBranch(int size) {
        if (size == 0) return "empty";
        else if (size < 10) return "small";
        return "large";
    }
}
