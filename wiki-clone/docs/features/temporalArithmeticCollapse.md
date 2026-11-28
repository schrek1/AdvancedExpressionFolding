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

A call stays as it is where the folded text would read differently in its place (the inner call of `issuedAt.plus(timeout.plus(grace))` stays, the outer one folds):
```java
        invoiceDate.plusDays(1).isBefore(invoiceDate);   // a qualifier: `a + 1.days.isBefore(...)` would mislead
        "due " + invoiceDate.plusDays(30);                // an operand of a string concatenation
        invoiceDate.plusDays(-1);                         // a negative or computed amount
        invoiceDate.plusDays(days + extra);
        issuedAt.plus(timeout.plus(grace));               // the inner call is the amount: it stays, the outer one folds
        issuedAt.plus(days, unit);                        // a unit that is not a ChronoUnit constant
```
A call wrapped in real parentheses folds: `(invoiceDate.plusDays(1)).isBefore(x)` shows as `(invoiceDate + 1.days).isBefore(x)`.

Default: On
Controlled by: `temporalArithmeticCollapse`
Related features: `durationLiteralCollapse`, `timeParseLiteralCollapse`
