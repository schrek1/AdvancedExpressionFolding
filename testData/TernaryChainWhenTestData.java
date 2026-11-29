package data;

public class TernaryChainWhenTestData {

    record Device(String name, String platform, int battery) <fold text='{...}' expand='true'>{
    }</fold>

    // two conditions, the chain's value is returned
    String describe(Device device) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>return </fold>device == null<fold text=' ->' expand='false'> ?</fold> "none"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>device.platform() == null<fold text=' ->' expand='false'> ?</fold> device.name()
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>:</fold> device.name() + " on " + device.platform()<fold text='' expand='false'>;</fold>
    }</fold>

    // three conditions with the colons at the end of the line
    String batteryState(Device device) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>return </fold>device.battery() < 5<fold text=' ->' expand='false'> ?</fold> "critical"<fold text='' expand='false'> :</fold>
<fold text='' expand='false'>    </fold>        device.battery() < 20<fold text=' ->' expand='false'> ?</fold> "low"<fold text='' expand='false'> :</fold>
<fold text='' expand='false'>    </fold>        device.battery() < 80<fold text=' ->' expand='false'> ?</fold> "ok"<fold text='' expand='false'> :</fold>
<fold text='' expand='false'>    </fold>        "full"<fold text='' expand='false'>;</fold>
    }</fold>

    // four branches inside an assignment
    void report(Device device) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>String label = </fold>device == null<fold text=' ->' expand='false'> ?</fold> "none"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>device.battery() == 0<fold text=' ->' expand='false'> ?</fold> "off"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>device.battery() == 100<fold text=' ->' expand='false'> ?</fold> "charged"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>"running"<fold text='' expand='false'>;</fold>
        System.out.println(label);
    }</fold>

    // a reassignment
    String grade(int score) <fold text='{...}' expand='true'>{
        String grade;
        <fold text='' expand='false'>grade = </fold>score >= 90<fold text=' ->' expand='false'> ?</fold> "A"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>score >= 50<fold text=' ->' expand='false'> ?</fold> "B"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>"C"<fold text='' expand='false'>;</fold>
        return grade;
    }</fold>

    // one line in the source keeps the if-else chain: a line cannot be broken by a fold
    String oneLine(Device device) <fold text='{...}' expand='true'>{
        return<fold text=' if (' expand='false'> </fold>device == null<fold text=')' expand='false'> ?</fold> "none" <fold text='else' expand='false'>:</fold><fold text=' if (' expand='false'> </fold>device.platform() == null<fold text=')' expand='false'> ?</fold> device.name() <fold text='else' expand='false'>:</fold> "other"<fold text='' expand='false'>;</fold>
    }</fold>

    // an argument keeps the if-else chain: the closing parenthesis would trail the when's brace
    void print(Device device) <fold text='{...}' expand='true'>{
        System.out.println(device == null ? "none"
            :<fold text=' if (' expand='false'> </fold>device.platform() == null<fold text=')' expand='false'> ?</fold> device.name()
            <fold text='else' expand='false'>:</fold> "other");
    }</fold>

    // a single ternary is not a chain
    String single(Device device) <fold text='{...}' expand='true'>{
        return <fold text='' expand='false'>device == null
            ? "none"
            : </fold>device<fold text='?.' expand='false'>.</fold>name()<fold text=' ?: "none"' expand='false'>;</fold>
    }</fold>
}
