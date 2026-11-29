package data;

public class TernaryChainWhenTestData {

    record Device(String name, String platform, int battery) {
    }

    // two conditions, the chain's value is returned
    String describe(Device device) {
        return device == null ? "none"
            : device.platform() == null ? device.name()
            : device.name() + " on " + device.platform();
    }

    // three conditions with the colons at the end of the line
    String batteryState(Device device) {
        return device.battery() < 5 ? "critical" :
            device.battery() < 20 ? "low" :
            device.battery() < 80 ? "ok" :
            "full";
    }

    // four branches inside an assignment
    void report(Device device) {
        String label = device == null ? "none"
            : device.battery() == 0 ? "off"
            : device.battery() == 100 ? "charged"
            : "running";
        System.out.println(label);
    }

    // a reassignment
    String grade(int score) {
        String grade;
        grade = score >= 90 ? "A"
            : score >= 50 ? "B"
            : "C";
        return grade;
    }

    // one line in the source keeps the if-else chain: a line cannot be broken by a fold
    String oneLine(Device device) {
        return device == null ? "none" : device.platform() == null ? device.name() : "other";
    }

    // an argument keeps the if-else chain: the closing parenthesis would trail the when's brace
    void print(Device device) {
        System.out.println(device == null ? "none"
            : device.platform() == null ? device.name()
            : "other");
    }

    // a single ternary is not a chain
    String single(Device device) {
        return device == null
            ? "none"
            : device.name();
    }
}
