package data;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * {@link com.intellij.advancedExpressionFolding.AdvancedExpressionFoldingSettings.IState#getLombokPatternOff()}
 * <p>
 * {@link com.intellij.advancedExpressionFolding.processor.lombok.LombokExt#addLombokSupport(com.intellij.psi.PsiClass)}
 * <p>
 * {@link com.intellij.advancedExpressionFolding.FoldingTest#testLombokPatternOffTestData()}
 */
@SuppressWarnings("ALL")
public class LombokPatternOffNegativeTestData {

    LombokPatternOffNegativeTestData data;
    boolean ok;
    String string;

    public Optional<LombokPatternOffNegativeTestData> asOptional() {
        return Optional.ofNullable(data);
    }

    public class LombokGetters {
        LombokPatternOffNegativeTestData data;
        boolean ok;

        public class LombokGettersPartial {
            LombokPatternOffNegativeTestData data;
            @Getter boolean ok;
        }
    }

    public class LombokSetters {
        LombokPatternOffNegativeTestData data;
        boolean ok;

        public class LombokSettersPartial {
            @Setter LombokPatternOffNegativeTestData data;
            boolean ok;
        }

        public class LombokSettersFinalField {
            @Setter LombokPatternOffNegativeTestData data;
            final boolean ok = true;
        }
    }

    public class ToStringFull {
        LombokPatternOffNegativeTestData data;
        boolean ok;

        public class ToStringPartial {
            @ToString.Include LombokPatternOffNegativeTestData data;
            boolean ok;
        }

        public class ToStringPartial2 {
            @ToString.Include LombokPatternOffNegativeTestData data;
            boolean ok;
            String string;
        }
    }

    public class EqualsAndHashCodeFull {
        LombokPatternOffNegativeTestData data;
        boolean ok;

        public class EqualsAndHashCodePartial {
            @EqualsAndHashCode.Include LombokPatternOffNegativeTestData data;
            boolean ok;
        }

        public class EqualsAndHashCodePartialTwo {
            @EqualsAndHashCode.Include LombokPatternOffNegativeTestData data;
            @EqualsAndHashCode.Include boolean ok;
            String string;
        }
    }

    public class EqualsFull {
        LombokPatternOffNegativeTestData data;
        boolean ok;

        public class EqualsPartial {
            @Equals LombokPatternOffNegativeTestData data;
            boolean ok;
        }

        public class EqualsPartialTwo {
            @Equals LombokPatternOffNegativeTestData data;
            @Equals boolean ok;
            String string;
        }
    }

    public class HashCodeFull {
        LombokPatternOffNegativeTestData data;
        boolean ok;

        public class HashCodePartial {
            @HashCode LombokPatternOffNegativeTestData data;
            boolean ok;
        }

        public class HashCodePartialTwo {
            @HashCode LombokPatternOffNegativeTestData data;
            @HashCode boolean ok;
            String string;
        }
    }

    public class DataFull {
        LombokPatternOffNegativeTestData data;
        boolean ok;

        public class DataWithoutToString {
            LombokPatternOffNegativeTestData data;
            boolean ok;

        }

        public class DataWithPartialGetters {
            @Getter LombokPatternOffNegativeTestData data;
            boolean ok;
        }

        public class DataWithPartialSetters {
            @Setter LombokPatternOffNegativeTestData data;
            boolean ok;
        }
    }

    public class FoldOn {
        public class FoldOnPublic {
            boolean ok;
        }

        class FoldOnClass {
            boolean ok;
        }

        @SuppressWarnings("ALL")
        class FoldOnWithAnnotation {
            boolean ok;
        }
    }

    public class DirtyLombokGetters {
        boolean dirty;
        private boolean dirty2;

        public boolean isDirty() {
            return dirty2;
        }

        public boolean isDirty2() {
            return dirty;
        }

        public class DirtyData {
            boolean dirty;
            @Getter private boolean ok;

            public boolean isDirty() {
                return !dirty;
            }
        }

        public class DirtySingle {
            boolean dirty;
            @Getter boolean ok;

            public boolean isDirty() {
                return dirty2;
            }
        }
    }

    public class DirtyLombokSetters {
        boolean dirty;
        private boolean dirty2;

        public void setDirty(boolean dirty) {
            this.dirty2 = dirty;
        }

        public void setDirty2(boolean dirty2) {
            this.dirty = dirty2;
        }

        public class DirtyData {
            boolean dirty;
            @Setter private boolean ok;

            public void setDirty(boolean dirty) {
                this.dirty = !dirty;
            }
        }

        public class DirtySingle {
            boolean dirty;
            @Setter boolean ok;

            public void setDirty(boolean dirty) {
                this.ok = dirty;
            }
        }
    }

    public class LogAnnotation {
        public class LogJava {
        }

        public class LogJava2 {
        }

        public class LogDiffrentFieldName {
        }

        public class LogCustomNameDeprecated {
        }

        public class TripleLogJava {
        }
    }


    public class Parent {
        public Parent(String child) {
        }
    }

    public class NoArgsConstructorAnnotation {
        public class NoArgsConstructor {
        }
        class NoArgsConstructorPrivate {
        }
        public class NoArgsConstructorSuperBefore {
            public NoArgsConstructorSuperBefore() {
                // comment
                super();
            }
        }
        public class NoArgsConstructorSuperAfter {
            public NoArgsConstructorSuperAfter() {
                super();
                // comment
            }
        }

        public class ProtectedNoArgsConstructorSuperAfter {
            protected ProtectedNoArgsConstructorSuperAfter() {
                // comment
            }
        }
        public class NoArgsConstructorSuper {
            private String field1;
        }
        public class NoArgsConstructorSuperParent extends Parent {
            public NoArgsConstructorSuperParent() {
                super(null);
            }
        }

    }

    public class AllArgsConstructorAnnotation {
        public static class AllArgs {
            private String field1;
            private int field2;
            private boolean field3;
        }
        public static class AllArgsBrokenFieldAssigmentLeft {
            private int field1;
            private int field2;
            private boolean field3;
            public AllArgsBrokenFieldAssigmentLeft(int field1, int field2, boolean field3) {
                this.field1 = field1;
                this.field2 = field1;
                this.field3 = field3;
            }
        }
        public static class AllArgsBrokenFieldAssigmentRight {
            private int field1;
            private int field2;
            private boolean field3;
            public AllArgsBrokenFieldAssigmentRight(int field1, int field2, boolean field3) {
                this.field1 = field1;
                this.field1 = field2;
                this.field3 = field3;
            }
        }

        public static class AllArgsNoArgsConstructorSuperBefore {
            private String field1;
            private int field2;
            private boolean field3;
            public AllArgsNoArgsConstructorSuperBefore(String field1, int field2, boolean field3) {
                // comment
                super();
                this.field1 = field1;
                this.field2 = field2;
                this.field3 = field3;
            }
        }
        public static class AllArgsNoArgsConstructorSuperAfter {
            private String field1;
            private int field2;
            private boolean field3;
            public AllArgsNoArgsConstructorSuperAfter(String field1, int field2, boolean field3) {
                super();
                this.field1 = field1;
                this.field2 = field2;
                this.field3 = field3;
                // comment
            }
        }

        public static class AllArgsSuper {
            private String field1;
            private int field2;
            private boolean field3;
        }

        public static class StaticNameArgs {
            private String field1;
            private int field2;
            private boolean field3;
            public static StaticNameArgs of(String field1, int field2, boolean field3) {
                return new StaticNameArgs(field1, field2, field3);
            }
        }

        public static class ProtectedArgs {
            private String field1;
            private int field2;
            private boolean field3;
        }
    }


    public class RequiredArgsConstructorAnnotation {
        public static class RequiredArgs {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }

        public static class RequiredArgsNoArgsConstructorSuperBefore {
            private final String field1;
            private final int field2;
            private final boolean field3;

            public RequiredArgsNoArgsConstructorSuperBefore(String field1, int field2, boolean field3) {
                // comment
                super();
                this.field1 = field1;
                this.field2 = field2;
                this.field3 = field3;
            }
        }

        public static class RequiredArgsNoArgsConstructorSuperAfter {
            private final String field1;
            private final int field2;
            private final boolean field3;

            public RequiredArgsNoArgsConstructorSuperAfter(String field1, int field2, boolean field3) {
                super();
                this.field1 = field1;
                this.field2 = field2;
                this.field3 = field3;
                // comment
            }
        }

        public static class RequiredArgsSuper {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }

        public static class StaticNameArgs {
            private final String field1;
            private final int field2;
            private final boolean field3;

            public static StaticNameArgs of(String field1, int field2, boolean field3) {
                return new StaticNameArgs(field1, field2, field3);
            }
        }

        public static class ProtectedArgs {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }
    }

    public class ValueAnnotation {
        public static class ValueArgs {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }
        public static class ValueArgsSuper {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }
        public static class ValueWihhoutEqualsAndHashcode {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }
    }
    class SingleField {
        public static class AllArgs {
            private String field1;
        }
        public static class ReqArgs {
            private final String field1;
        }
        public static class Value {
            private final String field1;
        }
        public static class ValueWithoutEqualsAndHashCode {
            private final String field1;
        }
        class Modifers {
            static class AllArgsDefault {
                private String field1;
            }
            static class AllArgsPrivate {
                private String field1;
            }
            static class AllArgsProteced {
                private String field1;
            }
        }
    }

    class FieldLevelData {
        @Data private String name;
        private String ignored;
    }

    class FieldLevelValue {
        @Value private final String name = "1";
        private String ignored;
    }
    class FieldLevelNotFinalNotValue {
        @Getter @EqualsAndHashCode.Include private String name;
        private String ignored;
    }

    @HasBuilder class ClassWithBuilder {
        private String name;
        class ClassWithBuilderBuilder {
            private String name;
            public ClassWithBuilderBuilder name(String name) {
                this.name = name;
                return this;
            }
            public ClassWithBuilder build() {
                return new ClassWithBuilder();
            }
        }
    }

    class Constructors {
        public class FiveConstructors {
            private int field1;
            private String field2;
            private double field3;
            private boolean field4;
            public FiveConstructors(int field1) {
                this.field1 = field1;
            }
            public FiveConstructors(int field1, String field2) {
                this.field1 = field1;
                this.field2 = field2;
            }
            public FiveConstructors(int field1, String field2, double field3) {
                this.field1 = field1;
                this.field2 = field2;
                this.field3 = field3;
            }
        }

        public class FiveConstructorsMod {
            private int field1;
            private String field2;
            private double field3;
            private boolean field4;
            private FiveConstructorsMod(int field1) {
                this.field1 = field1;
            }
            FiveConstructorsMod(int field1, String field2) {
                this.field1 = field1;
                this.field2 = field2;
            }
            protected FiveConstructorsMod(int field1, String field2, double field3) {
                this.field1 = field1;
                this.field2 = field2;
                this.field3 = field3;
            }
        }
    }

}
