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
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>List.of(field)<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static class InvalidOrderException extends RuntimeException <fold text='{...}' expand='true'>{
        InvalidOrderException(Set<String> violations)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold>super(violations<fold text='' expand='false'>.toString()</fold>)<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    // independent checks, each with one statement
    void validate(Template template, Validator validator) <fold text='{...}' expand='true'>{
        Set<String> violations = new HashSet<>();
        if (!template.fixedReturnUrl) <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>violations.addAll(validator.validate("returnUrl"));<fold text='' expand='false'>
        }</fold></fold>
        if (!template.fixedNotifyUrl) <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>violations.addAll(validator.validate("notifyUrl"));<fold text='' expand='false'>
        }</fold></fold>
        if (!violations.isEmpty()) <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>throw new InvalidOrderException(violations);<fold text='' expand='false'>
        }</fold></fold>
    }</fold>

    // assignment and compound assignment
    int total(int[] values, boolean doubled) <fold text='{...}' expand='true'>{
        int sum = 0;
        for (int value : values) <fold text='{...}' expand='true'>{
            if (value > 0) <fold text='' expand='false'><fold text='{...}' expand='true'>{
                </fold>sum += value;<fold text='' expand='false'>
            }</fold></fold>
        }</fold>
        if (doubled) <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>sum<fold text=' *= ' expand='false'> = sum * </fold>2;<fold text='' expand='false'>
        }</fold></fold>
        return sum;
    }</fold>

    // IllegalArgumentException / IllegalStateException stay with kotlinPreconditions
    void precondition(String name, boolean ready) <fold text='{...}' expand='true'>{
        <fold text='require' expand='false'>if </fold>(name <fold text='!=' expand='false'>==</fold> null) <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalArgumentException(</fold>"name is required"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='check' expand='false'>if </fold>(<fold text='' expand='false'>!</fold>ready)<fold text='' expand='false'> <fold text='{...}' expand='true'>{
            throw new IllegalStateException();
        }</fold></fold>
    }</fold>

    // the one-line result would pass the right margin
    void tooLong(List<String> errors, String customerName, String productName, boolean verbose) <fold text='{...}' expand='true'>{
        if (verbose && errors.isEmpty()) <fold text='{...}' expand='true'>{
            errors.add("Customer " + customerName + " ordered " + productName + " but nothing was validated");
        }</fold>
    }</fold>

    // a comment inside keeps the block
    void commented(List<String> errors) <fold text='{...}' expand='true'>{
        if (errors.isEmpty()) <fold text='{...}' expand='true'>{
            // nothing to report
            errors.add("none");
        }</fold>
    }</fold>

    // a nested statement in the body keeps the block
    void nested(List<String> errors, List<String> names) <fold text='{...}' expand='true'>{
        if (!names.isEmpty()) <fold text='{...}' expand='true'>{
            names.forEach(name -> <fold text='{...}' expand='true'>{ errors.add(name); }</fold>);
        }</fold>
    }</fold>

    // two statements keep the block
    void two(List<String> errors) <fold text='{...}' expand='true'>{
        if (errors.isEmpty()) <fold text='{...}' expand='true'>{
            errors.add("none");
            errors.add("really none");
        }</fold>
    }</fold>

    // an else keeps the block
    void withElse(List<String> errors) <fold text='{...}' expand='true'>{
        if (errors.isEmpty()) <fold text='{...}' expand='true'>{
            errors.add("none");
        }</fold> else <fold text='{...}' expand='true'>{
            errors.clear();
        }</fold>
    }</fold>
}
