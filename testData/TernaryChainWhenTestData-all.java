package data;

public class TernaryChainWhenTestData {

    record Device(String name, String platform, int battery) <fold text='{...}' expand='true'>{
    }</fold>

    // two conditions, the chain's value is returned
    String describe(Device device) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>return </fold>device == null<fold text=' ->' expand='false'> ?</fold> "none"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>device.<fold text='platform' expand='false'>platform()</fold> == null<fold text=' ->' expand='false'> ?</fold> device.<fold text='name' expand='false'>name()</fold>
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>:</fold><fold text=' "${' expand='false'> </fold>device.<fold text='name' expand='false'>name()</fold><fold text='}' expand='false'> + "</fold> on <fold text='${' expand='false'>" + </fold>device.<fold text='platform}"' expand='false'>platform()</fold><fold text='' expand='false'>;</fold>
    }</fold>

    // three conditions with the colons at the end of the line
    String batteryState(Device device) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>return </fold>device.<fold text='battery' expand='false'>battery()</fold> < 5<fold text=' ->' expand='false'> ?</fold> "critical"<fold text='' expand='false'> :</fold>
<fold text='' expand='false'>    </fold>        device.<fold text='battery' expand='false'>battery()</fold> < 20<fold text=' ->' expand='false'> ?</fold> "low"<fold text='' expand='false'> :</fold>
<fold text='' expand='false'>    </fold>        device.<fold text='battery' expand='false'>battery()</fold> < 80<fold text=' ->' expand='false'> ?</fold> "ok"<fold text='' expand='false'> :</fold>
<fold text='' expand='false'>    </fold>        "full"<fold text='' expand='false'>;</fold>
    }</fold>

    // four branches inside an assignment
    void report(Device device) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'><fold text='val' expand='false'>String</fold> label = </fold>device == null<fold text=' ->' expand='false'> ?</fold> "none"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>device.<fold text='battery' expand='false'>battery()</fold> == 0<fold text=' ->' expand='false'> ?</fold> "off"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>device.<fold text='battery' expand='false'>battery()</fold> == 100<fold text=' ->' expand='false'> ?</fold> "charged"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>"running"<fold text='' expand='false'>;</fold>
        <fold text='' expand='false'>System.out.</fold>println(label);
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
    String oneLine(Device device) <fold text='{...}' expand='true'>{<fold text=' ' expand='true'>
        </fold><fold text='' expand='true'>return</fold><fold text='if (' expand='true'> </fold>device == null<fold text=')' expand='false'> ?</fold> "none" <fold text='else' expand='false'>:</fold><fold text=' if (' expand='false'> </fold>device.<fold text='platform' expand='false'>platform()</fold> == null<fold text=')' expand='false'> ?</fold> device.<fold text='name' expand='false'>name()</fold> <fold text='else' expand='false'>:</fold> "other"<fold text='' expand='true'>;</fold><fold text=' ' expand='true'>
    </fold>}</fold>

    // an argument keeps the if-else chain: the closing parenthesis would trail the when's brace
    void print(Device device) <fold text='{...}' expand='true'>{<fold text=' ' expand='true'>
        </fold><fold text='' expand='false'>System.out.</fold>println(device == null ? "none"
            :<fold text=' if (' expand='false'> </fold>device.<fold text='platform' expand='false'>platform()</fold> == null<fold text=')' expand='false'> ?</fold> device.<fold text='name' expand='false'>name()</fold>
            <fold text='else' expand='false'>:</fold> "other")<fold text='' expand='true'>;</fold><fold text=' ' expand='true'>
    </fold>}</fold>

    // a single ternary is not a chain
    String single(Device device) <fold text='{...}' expand='true'>{<fold text=' ' expand='true'>
        </fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='' expand='false'>device == null
            ? "none"
            : </fold>device<fold text='?.' expand='false'>.</fold><fold text='name' expand='false'>name()</fold><fold text=' ?: "none"' expand='true'>;</fold><fold text=' ' expand='true'>
    </fold>}</fold>
}
