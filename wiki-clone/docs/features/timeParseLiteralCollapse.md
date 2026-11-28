# Time Parse Literal Collapse (State field: timeParseLiteralCollapse)

### Time Parse Literal Collapse
Shows `X.parse("<ISO text>")` as the bare ISO text, in the style of the LocalDate literal. `X` is `OffsetDateTime`, `Instant`, `ZonedDateTime`, `LocalDateTime`, `LocalDate`, `LocalTime`, `Duration` or `Period`. The text stays real code; only the call around it is folded.

`Duration` and `Period` read as unit words, like the duration literal: `PT15M` as `15.minutes`, `PT1H30M` as `1.hours + 30.minutes`, `PT0.5S` as `0.5.seconds`, `P1Y6M` as `1.years + 6.months`, `P2W` as `2.weeks`. Only the letters are folded, the digits stay real code. A negative or lower-case form (`-PT5M`, `PT-5M`, `pt5m`) stays unfolded. The plain ISO text is shown also when `localDateLiteralPostfixCollapse` is on.

The ISO text between the quotes is not coloured like a string: it takes the editor's number colour, like the digits of a `LocalDate.of` literal. Change it under Settings | Editor | Color Scheme | Advanced Expression Folding | Date/time literal. The quotes keep the string colour, and the colour stays on the text when the fold is expanded.

#### Example: TimeParseLiteralTestData

examples/data/TimeParseLiteralTestData.java:
```java
        OffsetDateTime createdAt = OffsetDateTime.parse("2020-07-10T10:29:41Z");
        LocalDate birthday = LocalDate.parse("2020-07-10");
        Duration timeout = Duration.parse("PT1H30M");
// ...
        Event event = Event.builder()
                .createdAt(OffsetDateTime.parse("2020-07-10T10:29:41Z"))
                .build();
```

folded/TimeParseLiteralTestData-folded.java:
```java
        OffsetDateTime createdAt = 2020-07-10T10:29:41Z;
        LocalDate birthday = 2020-07-10;
        Duration timeout = 1.hours + 30.minutes;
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
