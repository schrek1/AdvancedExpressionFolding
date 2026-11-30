package data;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.*;
import java.util.logging.Logger;

/**
 * {@link com.intellij.advancedExpressionFolding.AdvancedExpressionFoldingSettings.IState#getLombok()}
 * <p>
 * {@link com.intellij.advancedExpressionFolding.processor.lombok.LombokExt#addLombokSupport(com.intellij.psi.PsiClass)}
 * <p>
 * {@link com.intellij.advancedExpressionFolding.FoldingTest#testLombokTestData()}
 */
@SuppressWarnings("ALL")
@HasBuilder(ClassWithBuilder) @Getter @Setter @Serial public class LombokTestData {

    LombokTestData data;
    boolean ok;
    String string;

    public Optional<LombokTestData> asOptional() {
        return Optional.ofNullable(data);
    }

    @Getter public class LombokGetters {
        LombokTestData data;
        boolean ok;

        public class LombokGettersPartial {
            LombokTestData data;
            @Getter boolean ok;
        }
    }

    @Getter @Setter public class LombokSetters {
        LombokTestData data;
        boolean ok;

        public class LombokSettersPartial {
            @Setter LombokTestData data;
            boolean ok;
        }

        public class LombokSettersFinalField {
            @Setter LombokTestData data;
            final boolean ok = true;
        }
    }

    @ToString public class ToStringFull {
        LombokTestData data;
        boolean ok;

        public class ToStringPartial {
            @ToString.Include LombokTestData data;
            boolean ok;
        }

        public class ToStringPartial2 {
            @ToString.Include LombokTestData data;
            boolean ok;
            String string;
        }
    }

    @EqualsAndHashCode public class EqualsAndHashCodeFull {
        LombokTestData data;
        boolean ok;

        public class EqualsAndHashCodePartial {
            @EqualsAndHashCode.Include LombokTestData data;
            boolean ok;
        }

        public class EqualsAndHashCodePartialTwo {
            @EqualsAndHashCode.Include LombokTestData data;
            @EqualsAndHashCode.Include boolean ok;
            String string;
        }
    }

    @Equals public class EqualsFull {
        LombokTestData data;
        boolean ok;

        public class EqualsPartial {
            @Equals LombokTestData data;
            boolean ok;
        }

        public class EqualsPartialTwo {
            @Equals LombokTestData data;
            @Equals boolean ok;
            String string;
        }
    }

    @HashCode public class HashCodeFull {
        LombokTestData data;
        boolean ok;

        public class HashCodePartial {
            @HashCode LombokTestData data;
            boolean ok;
        }

        public class HashCodePartialTwo {
            @HashCode LombokTestData data;
            @HashCode boolean ok;
            String string;
        }
    }

    @Data public class DataFull {
        LombokTestData data;
        boolean ok;

        @Data public class DataWithoutToString {
            LombokTestData data;
            boolean ok;

        }

        @Setter @ToString @EqualsAndHashCode public class DataWithPartialGetters {
            @Getter LombokTestData data;
            boolean ok;
        }

        @Getter @ToString @EqualsAndHashCode public class DataWithPartialSetters {
            @Setter LombokTestData data;
            boolean ok;
        }
    }

    public class FoldOn {
        @Getter public class FoldOnPublic {
            boolean ok;
        }

        @Getter class FoldOnClass {
            boolean ok;
        }

        @SuppressWarnings("ALL")
        @Getter class FoldOnWithAnnotation {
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

        @EqualsAndHashCode public class DirtyData {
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

    public class SupportedDirtyLombokGetters {
        @Getter(wrapper = Collections::unmodifiableList) private List<String> wrapper;
        private List<String> wrapperWrongRef;
        private List<String> wrapperDeeplyHiddenRef;

        @Getter(wrapper = this::localWrap) private List<String> localMethodWrappedList;
        @Getter(wrapper = this::localWrap) private List<String> thisLocalMethodWrappedList;
        @Getter(lazy = true) private List<String> lazyLoadedList;
        @Getter(lazy = true) private List<String> oneLineLazyLoadedList;
        @Getter(wrapper = ArrayList::new) private List<String> defensiveCopyList;

        public List<String> getWrapperDeeplyHiddenRef() {
            if (wrapper != null) {
                try {
                    return wrapperDeeplyHiddenRef;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            return null;
        }

        public List<String> getWrapperWrongRef() {
            return Collections.unmodifiableList(wrapper);
        }

        private List<String> localWrap(List<String> list) {
            return null;
        }
    }

    public class DirtyLombokSetters {
        boolean dirty;
        private boolean dirty2;
        @Setter boolean withoutThis;

        public void setDirty(boolean dirty) {
            this.dirty2 = dirty;
        }

        public void setDirty2(boolean dirty2) {
            this.dirty = dirty2;
        }

        @Getter @EqualsAndHashCode public class DirtyData {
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
        @Log public class LogJava {
        }

        @Log public class LogJava2 {
        }

        @Log(name = logger) public class LogDiffrentFieldName {
        }

        @Log(name = xlogger) public class LogCustomNameDeprecated {
        }

        @Log @Log(name = log2) @Log(name = log3) public class TripleLogJava {
        }
    }


    public class Parent {
        public Parent(String child) {
        }
    }

    public class NoArgsConstructorAnnotation {
        @NoArgsConstructor public class NoArgsConstructor {
        }
        @NoArgsConstructor(private) class NoArgsConstructorPrivate {
        }
        public class NoArgsConstructorCommentBeforeSuper {
            public NoArgsConstructorCommentBeforeSuper() {
                // comment
                super();
            }
        }
        public class NoArgsConstructorCommentAfterSuper {
            public NoArgsConstructorCommentAfterSuper() {
                super();
                // comment
            }
        }
        public class ProtectedNoArgsConstructorComment {
            protected ProtectedNoArgsConstructorComment() {
                // comment
            }
        }
        // comment hidden as it is common and adds no meaningful value
        public class PrivateNoArgsConstructorComment {
            private PrivateNoArgsConstructorComment() {
                // comment
            }
        }
        @NoArgsConstructor public class NoArgsConstructorSuper {
            private String field1;
        }
        public class NoArgsConstructorSuperParent extends Parent {
            public NoArgsConstructorSuperParent() {
                super(null);
            }
        }

    }

    public class AllArgsConstructorAnnotation {
        @AllArgsConstructor public static class AllArgs {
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

        @AllArgsConstructor public static class AllArgsSuper {
            private String field1;
            private int field2;
            private boolean field3;
        }

        @AllArgsConstructor(private) public static class StaticNameArgs {
            private String field1;
            private int field2;
            private boolean field3;
            public static StaticNameArgs of(String field1, int field2, boolean field3) {
                return new StaticNameArgs(field1, field2, field3);
            }
        }

        @AllArgsConstructor(protected) public static class ProtectedArgs {
            private String field1;
            private int field2;
            private boolean field3;
        }
    }


    public class RequiredArgsConstructorAnnotation {
        @RequiredArgsConstructor public static class RequiredArgs {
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

        @RequiredArgsConstructor public static class RequiredArgsSuper {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }

        @RequiredArgsConstructor(private) public static class StaticNameArgs {
            private final String field1;
            private final int field2;
            private final boolean field3;

            public static StaticNameArgs of(String field1, int field2, boolean field3) {
                return new StaticNameArgs(field1, field2, field3);
            }
        }

        @RequiredArgsConstructor(protected) public static class ProtectedArgs {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }
    }

    public class ValueAnnotation {
        @Value public static class ValueArgs {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }
        @Value public static class ValueArgsSuper {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }
        @RequiredArgsConstructor @Getter public static class ValueWihhoutEqualsAndHashcode {
            private final String field1;
            private final int field2;
            private final boolean field3;
        }
    }
    class SingleField {
        @AllArgsConstructor public static class AllArgs {
            private String field1;
        }
        @RequiredArgsConstructor public static class ReqArgs {
            private final String field1;
        }
        @Value public static class Value {
            private final String field1;
        }
        @RequiredArgsConstructor @Getter public static class ValueWithoutEqualsAndHashCode {
            private final String field1;
        }
        class Modifers {
            @AllArgsConstructor(package) static class AllArgsDefault {
                private String field1;
            }
            @AllArgsConstructor(private) static class AllArgsPrivate {
                private String field1;
            }
            @AllArgsConstructor(protected) static class AllArgsProteced {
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
        @NoArgsConstructor @AllArgsConstructor public class FiveConstructors {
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

        @NoArgsConstructor @AllArgsConstructor public class FiveConstructorsMod {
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

        @RequiredArgsConstructor(package) class SingleConstructor {
            private final int field1;
            private int field2;
        }

        @RequiredArgsConstructor(private) private class SingleDoubleConstructor {
            private final int field1;
            private final int field2;
            private int field3;
        }

        @RequiredArgsConstructor public class SingleConstructorNoMod {
            private final int field1;
            private int field2;
        }

        @RequiredArgsConstructor(private) private final class SingleConstructorPrivateFinal {
            private final int field1;
            private int field2;
        }

        @RequiredArgsConstructor public class SingleDoubleConstructorNoMod {
            private final int field1;
            private final int field2;
            private int field3;
        }

        public class ReorderedFinalFieldsConstructor {
            private final int field2;
            private final int field1;
            private int field3;

            public ReorderedFinalFieldsConstructor(int field1, int field2) {
                this.field1 = field1;
                this.field2 = field2;
            }
        }

        public class NonFinalFieldConstructor {
            private final int field1 = 7;
            private int field2;
            public NonFinalFieldConstructor(int field2) {
                this.field2 = field2;
            }
        }

        public class ReorderedAllArgsConstructor {
            private String field1;
            private int field2;

            public ReorderedAllArgsConstructor(int field2, String field1) {
                this.field1 = field1;
                this.field2 = field2;
            }
        }

        public class ReorderedAllFinalConstructor {
            private final String field1;
            private final int field2;

            public ReorderedAllFinalConstructor(int field2, String field1) {
                this.field1 = field1;
                this.field2 = field2;
            }
        }

    }

    @HasBuilder(FirstBuilder) @HasBuilder(SecondBuilder) @HasBuilder class Builders {

        class FirstBuilder {

        }

        class SecondBuilder {

        }

        class BuildersBuilder {

        }

    }

}
