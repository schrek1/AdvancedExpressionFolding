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
        Duration timeout = <fold text='' expand='false'>Duration.parse("PT</fold>15<fold text='.minutes' expand='false'>M")</fold>;
        Duration sessionLength = <fold text='' expand='false'>Duration.parse("PT</fold>1<fold text='.hours + ' expand='false'>H</fold>30<fold text='.minutes' expand='false'>M")</fold>;
        Duration halfSecond = <fold text='' expand='false'>Duration.parse("PT</fold>0.5<fold text='.seconds' expand='false'>S")</fold>;
        Duration tick = <fold text='' expand='false'>Duration.parse("PT</fold>10<fold text='.seconds' expand='false'>S")</fold>;
        Duration cacheTtl = <fold text='' expand='false'>Duration.parse("P</fold>2<fold text='.days + ' expand='false'>DT</fold>3<fold text='.hours' expand='false'>H")</fold>;
        Period retention = <fold text='' expand='false'>Period.parse("P</fold>30<fold text='.days' expand='false'>D")</fold>;
        Period contract = <fold text='' expand='false'>Period.parse("P</fold>1<fold text='.years + ' expand='false'>Y</fold>6<fold text='.months' expand='false'>M")</fold>;
        Period sprint = <fold text='' expand='false'>Period.parse("P</fold>2<fold text='.weeks' expand='false'>W")</fold>;
        Instant qualified = <fold text='' expand='false'>java.time.Instant.parse("</fold>2020-07-10T10:29:41Z<fold text='' expand='false'>")</fold>;
    }</fold>

    public void staysUnfolded(String text, DateTimeFormatter formatter) <fold text='{...}' expand='true'>{
        OffsetDateTime fromVariable = OffsetDateTime.parse(text);
        OffsetDateTime fromConcatenation = OffsetDateTime.parse("2020-07-10T" + text);
        OffsetDateTime withFormatter = OffsetDateTime.parse("2020-07-10T10:29:41Z", formatter);
        LocalDate notIso = LocalDate.parse("10 July 2020");
        Duration notDuration = Duration.parse("soon");
        Duration negative = Duration.parse("-PT5M");
        Duration negativeComponent = Duration.parse("PT-5M");
        Duration lowerCase = Duration.parse("pt5m");
        Period negativePeriod = Period.parse("-P1Y");
        Period mixedPeriod = <fold text='' expand='false'>Period.parse("P</fold>1<fold text='.years + ' expand='false'>Y</fold>2<fold text='.months + ' expand='false'>M</fold>3<fold text='.weeks + ' expand='false'>W</fold>4<fold text='.days' expand='false'>D")</fold>;
        Integer other = Integer.parseInt("2020");
    }</fold>

    public void insideBuilder() <fold text='{...}' expand='true'>{
        Event event = Event<fold text='(' expand='false'>.builder()</fold>
            <fold text='' expand='false'>    .</fold>createdAt<fold text=' = ' expand='false'>(</fold><fold text='' expand='false'>OffsetDateTime.parse("</fold>2020-07-10T10:29:41Z<fold text='' expand='false'>")</fold><fold text=',' expand='false'>)</fold>
            <fold text='' expand='false'>    .</fold>timeout<fold text=' = ' expand='false'>(</fold><fold text='' expand='false'>Duration.parse("PT</fold>15<fold text='.minutes' expand='false'>M")</fold><fold text='' expand='false'>)</fold>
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
