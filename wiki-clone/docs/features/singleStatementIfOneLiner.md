# If with One Short Statement on One Line (State field: singleStatementIfOneLiner)

### If with one short statement on one line
Shows an `if` without `else` whose braces hold one short statement (a call, an assignment or a `throw` that `kotlinPreconditions` does not take) on one line: `if (!fixed) errors += check(x);`. Only the braces and the line breaks fold. A comment inside, a nested statement, an `else`, or a result longer than the first visual guide (100 columns without one) keeps the block.

#### Example: SingleStatementIfOneLinerTestData

```java
if (!template.fixedReturnUrl) {
    violations.addAll(validator.validate("returnUrl"));
}
```

In the editor, with the option on:
```java
if (!template.fixedReturnUrl) violations.addAll(validator.validate("returnUrl"));
```

These are independent checks: every one can run, so a `when` would be wrong and they stay separate `if`s. An
`IllegalArgumentException` / `IllegalStateException` throw stays with `kotlinPreconditions`; a guard that folds as
`guardReturnWhen`, a null-guard jump or a scope function keeps that fold. The limit is the first visual guide of the
editor (soft margin), 100 columns including the indent when none is set.

Default: On
Controlled by: `singleStatementIfOneLiner`
Related features: `guardIfOneLiner`, `kotlinPreconditions`, `controlFlowSingleStatementCodeBlockCollapse`
