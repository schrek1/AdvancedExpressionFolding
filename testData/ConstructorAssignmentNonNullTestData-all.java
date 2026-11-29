package data;

import <fold text='...' expand='false'>java.util.Objects;
import java.time.Clock;

import static java.util.Objects.requireNonNull;</fold>

public class ConstructorAssignmentNonNullTestData {

    private final Settings settings;
    private final Clock clock;
    private final String label;

    ConstructorAssignmentNonNullTestData<fold text='(@NonNull ' expand='true'>(</fold>Settings settings,<fold text=' @NonNull ' expand='true'> </fold>Clock clock) <fold text='{...}' expand='true'>{
        this.settings = <fold text='' expand='false'>requireNonNull(</fold>settings<fold text='' expand='false'>)</fold>;
        this.clock = <fold text='' expand='false'>Objects.requireNonNull(</fold>clock<fold text='' expand='false'>, "clock")</fold>;
        this.label = "policy";
    }</fold>

    ConstructorAssignmentNonNullTestData<fold text='(@NonNull ' expand='true'>(</fold>Settings settings,<fold text=' @NonNull ' expand='true'> </fold>Clock clock,<fold text=' @NonNull ' expand='true'> </fold>String label) <fold text='{...}' expand='true'>{
<fold text='' expand='false'>        Objects.requireNonNull(settings);
</fold>        this.clock = <fold text='' expand='false'>requireNonNull(</fold>clock<fold text='' expand='false'>)</fold>;
<fold text='' expand='false'>        if (label == null) <fold text='{...}' expand='true'>{
            throw new NullPointerException("label");
        }</fold>
</fold>        this.settings = <fold text='<<' expand='false'>settings</fold>;
        this.label = <fold text='<<' expand='false'>label</fold>;
    }</fold>

    ConstructorAssignmentNonNullTestData(Settings settings, String label) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>System.out.</fold>println("creating");
        this.settings = <fold text='' expand='false'>requireNonNull(</fold>settings<fold text='!!' expand='false'>)</fold>;
        this.clock = Clock.systemUTC();
        this.label = <fold text='<<' expand='false'>label</fold>;
    }</fold>

    ConstructorAssignmentNonNullTestData(Settings settings, Clock clock, Settings other) <fold text='{...}' expand='true'>{
        this.settings = <fold text='' expand='false'>requireNonNull(</fold>settings.copy()<fold text='!!' expand='false'>)</fold>;
        this.clock = <fold text='' expand='false'>requireNonNull(</fold>clock<fold text='!!' expand='false'>)</fold>;
        this.label = <fold text='' expand='false'>requireNonNull(</fold>clock<fold text='!!' expand='false'>)</fold>.toString();
    }</fold>

    ConstructorAssignmentNonNullTestData<fold text='(@NonNull ' expand='true'>(</fold>Settings settings) <fold text='{...}' expand='true'>{
        this.settings = <fold text='' expand='false'>requireNonNull(</fold>settings<fold text='' expand='false'>)</fold>;
        this.label = <fold text='requireNotNull' expand='false'>requireNonNull</fold>(settings<fold text=') { ' expand='false'>, </fold>"again"<fold text=' }' expand='false'>)</fold>.name();
        this.clock = Clock.systemUTC();
    }</fold>

    void notAConstructor(Settings settings) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Settings</fold> kept = <fold text='' expand='false'>requireNonNull(</fold>settings<fold text='!!' expand='false'>)</fold>;
        <fold text='' expand='false'>System.out.</fold>println(kept);
    }</fold>

    static class Settings <fold text='{...}' expand='true'>{
        Settings copy()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>this<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>

        String name()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>"settings"<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>
}
