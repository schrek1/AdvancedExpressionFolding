package data;

import <fold text='...' expand='false'>java.util.HashSet;
import java.util.List;
import java.util.Set;</fold>

public class SingleStatementIfOneLinerTestData {

    static class Template <fold text='{...}' expand='true'>{
        boolean fixedReturnUrl;
        boolean fixedNotifyUrl;
    }</fold>

    static class Validator <fold text='{...}' expand='true'>{
        List<String> validate(String field)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='[' expand='false'>List.of(</fold>field<fold text=']' expand='false'>)</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static class InvalidOrderException extends RuntimeException <fold text='{...}' expand='true'>{
        InvalidOrderException(Set<String> violations)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold>super(violations<fold text='' expand='false'>.toString()</fold>)<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    // independent checks, each with one statement
    void validate(Template template, Validator validator) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Set<String></fold> violations = <fold text='[]' expand='false'>new HashSet<>()</fold>;
        if <fold text='' expand='false'>(</fold>!template.fixedReturnUrl<fold text='' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>violations<fold text=' += ' expand='false'>.addAll(</fold>validator.validate("returnUrl")<fold text='' expand='false'>)</fold>;<fold text='' expand='false'>
        }</fold></fold>
        if <fold text='' expand='false'>(</fold>!template.fixedNotifyUrl<fold text='' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>violations<fold text=' += ' expand='false'>.addAll(</fold>validator.validate("notifyUrl")<fold text='' expand='false'>)</fold>;<fold text='' expand='false'>
        }</fold></fold>
        if <fold text='' expand='false'>(</fold><fold text='' expand='false'>!</fold>violations.<fold text='isNotEmpty' expand='false'>isEmpty</fold>()<fold text='' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>throw <fold text='' expand='false'>new </fold>InvalidOrderException(violations);<fold text='' expand='false'>
        }</fold></fold>
    }</fold>

    // assignment and compound assignment
    int total(int[] values, boolean doubled) <fold text='{...}' expand='true'>{
        <fold text='var' expand='false'>int</fold> sum = 0;
        for <fold text='' expand='false'>(</fold><fold text='val' expand='false'>int</fold> value : values<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            if <fold text='' expand='false'>(</fold>value > 0<fold text='' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
                </fold>sum += value;<fold text='' expand='false'>
            }</fold></fold>
        }</fold>
        if <fold text='' expand='false'>(</fold>doubled<fold text='' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>sum<fold text=' *= ' expand='false'> = sum * </fold>2;<fold text='' expand='false'>
        }</fold></fold>
        return sum;
    }</fold>

    // IllegalArgumentException / IllegalStateException stay with kotlinPreconditions
    void precondition<fold text='(@NonNull ' expand='true'>(</fold>String name, boolean ready) <fold text='{...}' expand='true'>{
<fold text='' expand='false'>        if (name == null) <fold text='{...}' expand='true'>{
            throw new IllegalArgumentException("name is required");
        }</fold>
</fold>        <fold text='check' expand='false'>if </fold>(<fold text='' expand='false'>!</fold>ready)<fold text='' expand='false'> <fold text='{...}' expand='true'>{
            throw new IllegalStateException();
        }</fold></fold>
    }</fold>

    // the one-line result would pass the right margin
    void tooLong(List<String> errors, String customerName, String productName, boolean verbose) <fold text='{...}' expand='true'>{
        if <fold text='' expand='false'>(</fold>verbose && errors.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold><fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            errors<fold text=' += ' expand='false'>.add(</fold>"Customer <fold text='$' expand='false'>" + </fold>customerName<fold text='' expand='false'> + "</fold> ordered <fold text='$' expand='false'>" + </fold>productName<fold text='' expand='false'> + "</fold> but nothing was validated"<fold text='' expand='false'>)</fold>;
        }</fold>
    }</fold>

    // a comment inside keeps the block
    void commented(List<String> errors) <fold text='{...}' expand='true'>{<fold text=' ' expand='true'>
        </fold>if <fold text='' expand='false'>(</fold>errors.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold><fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            // nothing to report
            errors<fold text=' += ' expand='false'>.add(</fold>"none"<fold text='' expand='false'>)</fold>;
        }</fold><fold text=' ' expand='true'>
    </fold>}</fold>

    // a nested statement in the body keeps the block
    void nested(List<String> errors, List<String> names) <fold text='{...}' expand='true'>{<fold text=' ' expand='true'>
        </fold>if <fold text='' expand='false'>(</fold><fold text='' expand='false'>!</fold>names.<fold text='isNotEmpty' expand='false'>isEmpty</fold>()<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            names.forEach<fold text='' expand='false'>(name -></fold> <fold text='{...}' expand='true'>{ errors<fold text=' += ' expand='false'>.add(</fold><fold text='it' expand='false'>name</fold><fold text='' expand='false'>)</fold>; }</fold><fold text='' expand='false'>)</fold>;
        }</fold><fold text=' ' expand='true'>
    </fold>}</fold>

    // two statements keep the block
    void two(List<String> errors) <fold text='{...}' expand='true'>{<fold text=' ' expand='true'>
        </fold>if <fold text='' expand='false'>(</fold>errors.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold><fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            errors<fold text=' += ' expand='false'>.add(</fold>"none"<fold text='' expand='false'>)</fold>;
            errors<fold text=' += ' expand='false'>.add(</fold>"really none"<fold text='' expand='false'>)</fold>;
        }</fold><fold text=' ' expand='true'>
    </fold>}</fold>

    // an else keeps the block
    void withElse(List<String> errors) <fold text='{...}' expand='true'>{<fold text=' ' expand='true'>
        </fold>if <fold text='' expand='false'>(</fold>errors.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold><fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            errors<fold text=' += ' expand='false'>.add(</fold>"none"<fold text='' expand='false'>)</fold>;
        }</fold> else <fold text='{...}' expand='true'>{
            errors.clear();
        }</fold><fold text=' ' expand='true'>
    </fold>}</fold>
}
