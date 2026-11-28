package data;

import <fold text='...' expand='false'>java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.Period;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;</fold>

public class TimeParseLiteralTestData {
    public void literals() <fold text='{...}' expand='true'>{
        OffsetDateTime createdAt = <fold text='' expand='false'>OffsetDateTime.parse("</fold>2020-07-10T10:29:41Z<fold text='' expand='false'>")</fold>;
        Instant publishedAt = <fold text='' expand='false'>Instant.parse("</fold>2020-07-10T10:29:41.123Z<fold text='' expand='false'>")</fold>;
        ZonedDateTime scheduledAt = <fold text='' expand='false'>ZonedDateTime.parse("</fold>2020-07-10T10:29:41+02:00[Europe/Prague]<fold text='' expand='false'>")</fold>;
        LocalDateTime startsAt = <fold text='' expand='false'>LocalDateTime.parse("</fold>2020-07-10T10:29:41<fold text='' expand='false'>")</fold>;
        LocalDate birthday = <fold text='' expand='false'>LocalDate.parse("</fold>2020-07-10<fold text='' expand='false'>")</fold>;
        LocalTime opensAt = <fold text='' expand='false'>LocalTime.parse("</fold>10:29:41<fold text='' expand='false'>")</fold>;
        Duration timeout = <fold text='' expand='false'>Duration.parse("</fold>PT15M<fold text='' expand='false'>")</fold>;
        Period retention = <fold text='' expand='false'>Period.parse("</fold>P30D<fold text='' expand='false'>")</fold>;
        Instant qualified = <fold text='' expand='false'>java.time.Instant.parse("</fold>2020-07-10T10:29:41Z<fold text='' expand='false'>")</fold>;
    }</fold>

    public void staysUnfolded(String text, DateTimeFormatter formatter) <fold text='{...}' expand='true'>{
        OffsetDateTime fromVariable = OffsetDateTime.parse(text);
        OffsetDateTime fromConcatenation = OffsetDateTime.parse("2020-07-10T" + text);
        OffsetDateTime withFormatter = OffsetDateTime.parse("2020-07-10T10:29:41Z", formatter);
        LocalDate notIso = LocalDate.parse("10 July 2020");
        Duration notDuration = Duration.parse("soon");
        Integer other = Integer.parseInt("2020");
    }</fold>

    public void insideBuilder() <fold text='{...}' expand='true'>{
        Event event = Event<fold text='(' expand='false'>.builder()</fold>
            <fold text='' expand='false'>    .</fold>createdAt<fold text=' = ' expand='false'>(</fold><fold text='' expand='false'>OffsetDateTime.parse("</fold>2020-07-10T10:29:41Z<fold text='' expand='false'>")</fold><fold text=',' expand='false'>)</fold>
            <fold text='' expand='false'>    .</fold>timeout<fold text=' = ' expand='false'>(</fold><fold text='' expand='false'>Duration.parse("</fold>PT15M<fold text='' expand='false'>")</fold><fold text='' expand='false'>)</fold>
        <fold text='' expand='false'>        .build(</fold>)<fold text='' expand='false'>;</fold>
    }</fold>

    static class Event <fold text='{...}' expand='true'>{
        private final OffsetDateTime createdAt;
        private final Duration timeout;

        Event(OffsetDateTime createdAt, Duration timeout) <fold text='{...}' expand='true'>{
            this.createdAt = createdAt;
            this.timeout = timeout;
        }</fold>

        public static EventBuilder builder()<fold text=' { ' expand='false'> {
            </fold>return new EventBuilder();<fold text=' }' expand='false'>
        }</fold>

        static class EventBuilder <fold text='{...}' expand='true'>{
            private OffsetDateTime createdAt;
            private Duration timeout;

            public EventBuilder createdAt(OffsetDateTime createdAt) <fold text='{...}' expand='true'>{
                this.createdAt = createdAt;
                return this;
            }</fold>

            public EventBuilder timeout(Duration timeout) <fold text='{...}' expand='true'>{
                this.timeout = timeout;
                return this;
            }</fold>

            public Event build()<fold text=' { ' expand='false'> {
                </fold>return new Event(createdAt, timeout);<fold text=' }' expand='false'>
            }</fold>
        }</fold>
    }</fold>
}
