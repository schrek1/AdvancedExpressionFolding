package data;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.Period;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class TimeParseLiteralTestData {
    public void literals() {
        OffsetDateTime createdAt = OffsetDateTime.parse("2020-07-10T10:29:41Z");
        Instant publishedAt = Instant.parse("2020-07-10T10:29:41.123Z");
        ZonedDateTime scheduledAt = ZonedDateTime.parse("2020-07-10T10:29:41+02:00[Europe/Prague]");
        LocalDateTime startsAt = LocalDateTime.parse("2020-07-10T10:29:41");
        LocalDate birthday = LocalDate.parse("2020-07-10");
        LocalTime opensAt = LocalTime.parse("10:29:41");
        Duration timeout = Duration.parse("PT15M");
        Duration sessionLength = Duration.parse("PT1H30M");
        Duration halfSecond = Duration.parse("PT0.5S");
        Duration tick = Duration.parse("PT10S");
        Duration cacheTtl = Duration.parse("P2DT3H");
        Period retention = Period.parse("P30D");
        Period contract = Period.parse("P1Y6M");
        Period sprint = Period.parse("P2W");
        Period mixedPeriod = Period.parse("P1Y2M3W4D");
        Instant qualified = java.time.Instant.parse("2020-07-10T10:29:41Z");
    }

    public void staysUnfolded(String text, DateTimeFormatter formatter) {
        OffsetDateTime fromVariable = OffsetDateTime.parse(text);
        OffsetDateTime fromConcatenation = OffsetDateTime.parse("2020-07-10T" + text);
        OffsetDateTime withFormatter = OffsetDateTime.parse("2020-07-10T10:29:41Z", formatter);
        LocalDate notIso = LocalDate.parse("10 July 2020");
        Duration notDuration = Duration.parse("soon");
        Duration negative = Duration.parse("-PT5M");
        Duration negativeComponent = Duration.parse("PT-5M");
        Duration lowerCase = Duration.parse("pt5m");
        Period negativePeriod = Period.parse("-P1Y");
        Integer other = Integer.parseInt("2020");
    }

    public void insideBuilder() {
        Event event = Event.builder()
                .createdAt(OffsetDateTime.parse("2020-07-10T10:29:41Z"))
                .timeout(Duration.parse("PT15M"))
                .build();
    }

    static class Event {
        private final OffsetDateTime createdAt;
        private final Duration timeout;

        Event(OffsetDateTime createdAt, Duration timeout) {
            this.createdAt = createdAt;
            this.timeout = timeout;
        }

        public static EventBuilder builder() {
            return new EventBuilder();
        }

        static class EventBuilder {
            private OffsetDateTime createdAt;
            private Duration timeout;

            public EventBuilder createdAt(OffsetDateTime createdAt) {
                this.createdAt = createdAt;
                return this;
            }

            public EventBuilder timeout(Duration timeout) {
                this.timeout = timeout;
                return this;
            }

            public Event build() {
                return new Event(createdAt, timeout);
            }
        }
    }
}
