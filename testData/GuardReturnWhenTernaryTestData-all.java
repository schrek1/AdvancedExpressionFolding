package data;

import java.time.Instant;

public class GuardReturnWhenTernaryTestData {

    enum Phase <fold text='{...}' expand='true'>{ OFF, PREPARATION, NOTICED, ENFORCED }</fold>

    // brace-less guards and a final ternary
    static Phase of(boolean enabled, Instant rollout, Instant deadline, Instant now) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>if (</fold>!enabled<fold text=' ->' expand='false'>)</fold> return Phase.OFF<fold text='' expand='false'>;</fold>
        <fold text='' expand='false'>if (</fold>now<fold text=' < ' expand='false'>.isBefore(</fold>rollout<fold text='' expand='false'>)</fold> || <fold text='' expand='false'>!</fold>deadline<fold text=' ≤ ' expand='false'>.isAfter(</fold>rollout<fold text='' expand='false'>)</fold><fold text=' ->' expand='false'>)</fold> return Phase.PREPARATION<fold text='' expand='false'>;</fold>
        <fold text='' expand='false'>return </fold>now<fold text=' < ' expand='false'>.isBefore(</fold>deadline<fold text='' expand='false'>)</fold><fold text=' -> return' expand='false'> ?</fold> Phase.NOTICED<fold text='' expand='false'> : Phase.ENFORCED;</fold>
    }</fold>

    // brace and brace-less guards mixed
    String mixed(String name, int size) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>if (</fold>name == null<fold text=' ->' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return "unknown"<fold text='' expand='false'>;
        }</fold></fold>
        <fold text='' expand='false'>if (</fold>size == 0<fold text=' ->' expand='false'>)</fold> return "empty"<fold text='' expand='false'>;</fold>
        return name + size<fold text='' expand='false'>;</fold>
    }</fold>

    // one guard plus a final ternary
    String oneGuard(String name, int size) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>if (</fold>size < 0<fold text=' ->' expand='false'>)</fold> return "invalid"<fold text='' expand='false'>;</fold>
        <fold text='' expand='false'>return </fold>name.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold><fold text=' -> return' expand='false'> ?</fold> "blank"<fold text='' expand='false'> : name;</fold>
    }</fold>

    // the ternary split over lines, colon at the start of the line
    String ternaryOverLines(String name, int size) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>if (</fold>size < 0<fold text=' ->' expand='false'>)</fold> return "invalid"<fold text='' expand='false'>;</fold>
        <fold text='' expand='false'>return </fold>name.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold><fold text=' -> return' expand='false'> ?</fold> "blank"
<fold text='' expand='false'>    </fold>        <fold text='' expand='false'>: </fold>name<fold text='' expand='false'>;</fold>
    }</fold>

    // a ternary alone is not a chain
    String ternaryOnly(String name)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
        </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>name.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold> ? "blank" : name<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
    </fold>}</fold>

    // one guard and a plain return is not a chain
    String oneGuardPlainReturn(String name) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>if (</fold>name<fold text=' ?: ' expand='false'> == null) </fold>return "unknown"<fold text='' expand='false'>;</fold>
        return name;
    }</fold>

    // a nested ternary in the final return stays whole
    String nestedFinalTernary(String name, int size) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>if (</fold>name == null<fold text=' ->' expand='false'>)</fold> return "unknown"<fold text='' expand='false'>;</fold>
        <fold text='' expand='false'>if (</fold>size == 0<fold text=' ->' expand='false'>)</fold> return "empty"<fold text='' expand='false'>;</fold>
        return<fold text=' if (' expand='false'> </fold>size == 1<fold text=')' expand='false'> ?</fold> name <fold text='else' expand='false'>:</fold><fold text=' if (' expand='false'> </fold>size == 2<fold text=')' expand='false'> ?</fold> name + name <fold text='else' expand='false'>:</fold> name + size<fold text='' expand='false'>;</fold>
    }</fold>

    // a comment between the guards breaks the chain
    String commentBetween(int size) <fold text='{...}' expand='true'>{
        if <fold text='' expand='false'>(</fold>size == 0<fold text='' expand='false'>)</fold> return "empty";
        // the common case
        if <fold text='' expand='false'>(</fold>size < 10<fold text='' expand='false'>)</fold> return "small";
        return "large";
    }</fold>

    // a guard with an else is not a link
    String elseBranch(int size) <fold text='{...}' expand='true'>{
        if <fold text='' expand='false'>(</fold>size == 0<fold text='' expand='false'>)</fold> return "empty";
        else if <fold text='' expand='false'>(</fold>size < 10<fold text='' expand='false'>)</fold> return "small";
        return "large";
    }</fold>
}
