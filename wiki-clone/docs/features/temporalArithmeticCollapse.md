# Temporal Arithmetic Collapse (State field: temporalArithmeticCollapse)

### Temporal Arithmetic Collapse
Shows `java.time` plus/minus as `+` and `-` with duration literals, so date arithmetic reads like Kotlin. The receiver is matched by type: any `java.time` class implementing `Temporal` (`Instant`, `OffsetDateTime`, `ZonedDateTime`, `LocalDateTime`, `LocalDate`, `LocalTime`, `OffsetTime`, `Year`, `YearMonth`, the `java.time.chrono` types, ...) or `TemporalAmount` (`Duration`, `Period`). `java.util.Date` and `Calendar` have no plus/minus API and are not touched.

Only the method name, the dots and the parentheses are folded; the receiver and the amount stay real code, and the amount keeps its own fold (`Duration.ofMinutes(15)` shows as `15.minutes`). The unit words are those of the duration literal.

#### Example: TemporalArithmeticTestData

examples/data/TemporalArithmeticTestData.java:
```java
        Instant expiresAt = issuedAt.plus(Duration.ofMinutes(15));
        LocalDate dueDate = invoiceDate.plusDays(30);
        OffsetDateTime cutoff = now.minusMonths(6).minusDays(1);
        Instant deadline = start.plus(timeout);
        LocalDateTime checkedAt = createdAt.plus(hours, ChronoUnit.HOURS);
```

folded/TemporalArithmeticTestData-folded.java:
```java
        Instant expiresAt = issuedAt + 15.minutes;
        LocalDate dueDate = invoiceDate + 30.days;
        OffsetDateTime cutoff = now - 6.months - 1.days;
        Instant deadline = start + timeout;
        LocalDateTime checkedAt = createdAt + hours.hours;
```

It also works inside other folds, where the `+` stays honest: `invoiceDate.plusDays(1).isBefore(invoiceDate)` shows as `invoiceDate + 1.days < invoiceDate` (with `comparingLocalDatesCollapse`), `"due " + invoiceDate.plusDays(30)` as `"due ${invoiceDate + 30.days}"` (with `concatenationExpressionsCollapse`) and `(Object) invoiceDate.plusDays(1)` as `invoiceDate + 1.days` (with `castExpressionsCollapse`). A negative literal turns into the operator: `invoiceDate.plusDays(-1)` shows as `invoiceDate - 1.days`, `minusDays(-1)` as `+ 1.days`. A call wrapped in real parentheses folds: `(invoiceDate.plusDays(1)).isBefore(x)` shows as `(invoiceDate + 1.days) < x`.

A call stays as it is where the folded text would read differently in its place (the inner call of `issuedAt.plus(timeout.plus(grace))` stays, the outer one folds):
```java
        invoiceDate.plusDays(1).atStartOfDay();           // a qualifier: `a + 1.days.atStartOfDay()` would mislead
        invoiceDate.plusDays(1).equals(invoiceDate);
        label + invoiceDate.plusDays(30);                 // a concatenation that is not shown as a template
        invoiceDate.plusDays(days + extra);               // a computed amount
        issuedAt.plus(timeout.plus(grace));               // the inner call is the amount: it stays, the outer one folds
        issuedAt.plus(days, unit);                        // a unit that is not a ChronoUnit constant
```

Default: On
Controlled by: `temporalArithmeticCollapse`
Related features: `durationLiteralCollapse`, `timeParseLiteralCollapse`
