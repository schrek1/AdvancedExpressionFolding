# Time Parse Literal Collapse (State field: timeParseLiteralCollapse)

### Time Parse Literal Collapse
Shows `X.parse("<ISO text>")` as the bare ISO text, in the style of the LocalDate literal. `X` is `OffsetDateTime`, `Instant`, `ZonedDateTime`, `LocalDateTime`, `LocalDate`, `LocalTime`, `Duration` or `Period`. The text stays real code; only the call around it is folded. The plain ISO text is shown also when `localDateLiteralPostfixCollapse` is on.

#### Example: TimeParseLiteralTestData

examples/data/TimeParseLiteralTestData.java:
```java
        OffsetDateTime createdAt = OffsetDateTime.parse("2020-07-10T10:29:41Z");
        LocalDate birthday = LocalDate.parse("2020-07-10");
        Duration timeout = Duration.parse("PT15M");
// ...
        Event event = Event.builder()
                .createdAt(OffsetDateTime.parse("2020-07-10T10:29:41Z"))
                .build();
```

folded/TimeParseLiteralTestData-folded.java:
```java
        OffsetDateTime createdAt = 2020-07-10T10:29:41Z;
        LocalDate birthday = 2020-07-10;
        Duration timeout = PT15M;
// ...
        Event event = Event(
            createdAt = 2020-07-10T10:29:41Z
        )
```

Only a one-argument call with a string literal that java.time parses folds. These stay as they are:
```java
        OffsetDateTime.parse(text);
        OffsetDateTime.parse("2020-07-10T" + text);
        OffsetDateTime.parse("2020-07-10T10:29:41Z", formatter);
        LocalDate.parse("10 July 2020");
```

Default: On
Controlled by: `timeParseLiteralCollapse`
Related features: `localDateLiteralCollapse`, `durationLiteralCollapse`
