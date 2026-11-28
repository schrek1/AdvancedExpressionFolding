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
        OffsetDateTime createdAt = 2020-07-10T10:29:41Z;
        Instant publishedAt = 2020-07-10T10:29:41.123Z;
        ZonedDateTime scheduledAt = 2020-07-10T10:29:41+02:00[Europe/Prague];
        LocalDateTime startsAt = 2020-07-10T10:29:41;
        LocalDate birthday = 2020-07-10;
        LocalTime opensAt = 10:29:41;
        Duration timeout = 15.minutes;
        Duration sessionLength = 1.hours + 30.minutes;
        Duration halfSecond = 0.5.seconds;
        Duration tick = 10.seconds;
        Duration cacheTtl = 2.days + 3.hours;
        Period retention = 30.days;
        Period contract = 1.years + 6.months;
        Period sprint = 2.weeks;
        Period mixedPeriod = 1.years + 2.months + 3.weeks + 4.days;
        Instant qualified = 2020-07-10T10:29:41Z;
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
        Event event = Event(
            createdAt = 2020-07-10T10:29:41Z,
            timeout = 15.minutes
        )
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
