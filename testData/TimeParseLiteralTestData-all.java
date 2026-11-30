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
        <fold text='val' expand='false'>OffsetDateTime</fold> createdAt = <fold text='' expand='false'>OffsetDateTime.parse("</fold>2020-07-10T10:29:41Z<fold text='' expand='false'>")</fold>;
        <fold text='val' expand='false'>Instant</fold> publishedAt = <fold text='' expand='false'>Instant.parse("</fold>2020-07-10T10:29:41.123Z<fold text='' expand='false'>")</fold>;
        <fold text='val' expand='false'>ZonedDateTime</fold> scheduledAt = <fold text='' expand='false'>ZonedDateTime.parse("</fold>2020-07-10T10:29:41+02:00[Europe/Prague]<fold text='' expand='false'>")</fold>;
        <fold text='val' expand='false'>LocalDateTime</fold> startsAt = <fold text='' expand='false'>LocalDateTime.parse("</fold>2020-07-10T10:29:41<fold text='' expand='false'>")</fold>;
        <fold text='val' expand='false'>LocalDate</fold> birthday = <fold text='' expand='false'>LocalDate.parse("</fold>2020-07-10<fold text='' expand='false'>")</fold>;
        <fold text='val' expand='false'>LocalTime</fold> opensAt = <fold text='' expand='false'>LocalTime.parse("</fold>10:29:41<fold text='' expand='false'>")</fold>;
        <fold text='val' expand='false'>Duration</fold> timeout = <fold text='' expand='false'>Duration.parse("PT</fold>15<fold text='.minutes' expand='false'>M")</fold>;
        <fold text='val' expand='false'>Duration</fold> sessionLength = <fold text='' expand='false'>Duration.parse("PT</fold>1<fold text='.hours + ' expand='false'>H</fold>30<fold text='.minutes' expand='false'>M")</fold>;
        <fold text='val' expand='false'>Duration</fold> halfSecond = <fold text='' expand='false'>Duration.parse("PT</fold>0.5<fold text='.seconds' expand='false'>S")</fold>;
        <fold text='val' expand='false'>Duration</fold> tick = <fold text='' expand='false'>Duration.parse("PT</fold>10<fold text='.seconds' expand='false'>S")</fold>;
        <fold text='val' expand='false'>Duration</fold> cacheTtl = <fold text='' expand='false'>Duration.parse("P</fold>2<fold text='.days + ' expand='false'>DT</fold>3<fold text='.hours' expand='false'>H")</fold>;
        <fold text='val' expand='false'>Period</fold> retention = <fold text='' expand='false'>Period.parse("P</fold>30<fold text='.days' expand='false'>D")</fold>;
        <fold text='val' expand='false'>Period</fold> contract = <fold text='' expand='false'>Period.parse("P</fold>1<fold text='.years + ' expand='false'>Y</fold>6<fold text='.months' expand='false'>M")</fold>;
        <fold text='val' expand='false'>Period</fold> sprint = <fold text='' expand='false'>Period.parse("P</fold>2<fold text='.weeks' expand='false'>W")</fold>;
        <fold text='val' expand='false'>Period</fold> mixedPeriod = <fold text='' expand='false'>Period.parse("P</fold>1<fold text='.years + ' expand='false'>Y</fold>2<fold text='.months + ' expand='false'>M</fold>3<fold text='.weeks + ' expand='false'>W</fold>4<fold text='.days' expand='false'>D")</fold>;
        <fold text='val' expand='false'>Instant</fold> qualified = <fold text='' expand='false'>java.time.Instant.parse("</fold>2020-07-10T10:29:41Z<fold text='' expand='false'>")</fold>;
    }</fold>

    public void staysUnfolded(String text, DateTimeFormatter formatter) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>OffsetDateTime</fold> fromVariable = OffsetDateTime.parse(text);
        <fold text='val' expand='false'>OffsetDateTime</fold> fromConcatenation = OffsetDateTime.parse("2020-07-10T<fold text='$' expand='false'>" + </fold>text<fold text='")' expand='false'>)</fold>;
        <fold text='val' expand='false'>OffsetDateTime</fold> withFormatter = OffsetDateTime.parse("2020-07-10T10:29:41Z", formatter);
        <fold text='val' expand='false'>LocalDate</fold> notIso = LocalDate.parse("10 July 2020");
        <fold text='val' expand='false'>Duration</fold> notDuration = Duration.parse("soon");
        <fold text='val' expand='false'>Duration</fold> negative = Duration.parse("-PT5M");
        <fold text='val' expand='false'>Duration</fold> negativeComponent = Duration.parse("PT-5M");
        <fold text='val' expand='false'>Duration</fold> lowerCase = Duration.parse("pt5m");
        <fold text='val' expand='false'>Period</fold> negativePeriod = Period.parse("-P1Y");
        <fold text='val' expand='false'>Integer</fold> other = <fold text='' expand='false'>Integer.parseInt(</fold>"2020"<fold text='.toInt()' expand='false'>)</fold>;
    }</fold>

    public void insideBuilder() <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Event</fold> event = Event<fold text='(' expand='false'>.builder()</fold>
            <fold text='' expand='false'>    .</fold>createdAt<fold text=' = ' expand='false'>(</fold><fold text='' expand='false'>OffsetDateTime.parse("</fold>2020-07-10T10:29:41Z<fold text='' expand='false'>")</fold><fold text=',' expand='false'>)</fold>
            <fold text='' expand='false'>    .</fold>timeout<fold text=' = ' expand='false'>(</fold><fold text='' expand='false'>Duration.parse("PT</fold>15<fold text='.minutes' expand='false'>M")</fold><fold text='' expand='false'>)</fold>
        <fold text='' expand='false'>        .build(</fold>)<fold text='' expand='false'>;</fold>
    }</fold>

   <fold text=' @Builder @RequiredArgsConstructor(default) ' expand='false'> </fold>static class Event <fold text='{...}' expand='true'>{
        private final OffsetDateTime createdAt;
        private final Duration timeout;<fold text='' expand='false'>

        </fold><fold text='' expand='false'>Event(OffsetDateTime createdAt, Duration timeout) <fold text='{...}' expand='true'>{
            this.createdAt = <fold text='<<' expand='false'>createdAt</fold>;
            this.timeout = <fold text='<<' expand='false'>timeout</fold>;
        }</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public static EventBuilder builder()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='' expand='false'>new </fold>EventBuilder()<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>static class EventBuilder <fold text='{...}' expand='true'>{
            private OffsetDateTime createdAt;
            private Duration timeout;

            public EventBuilder createdAt(OffsetDateTime createdAt) <fold text='{...}' expand='true'>{
                this.createdAt = <fold text='<<' expand='false'>createdAt</fold>;
                return this;
            }</fold>

            public EventBuilder timeout(Duration timeout) <fold text='{...}' expand='true'>{
                this.timeout = <fold text='<<' expand='false'>timeout</fold>;
                return this;
            }</fold>

            public Event build()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
                </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='' expand='false'>new </fold>Event(createdAt, timeout)<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
            </fold>}</fold>
        }</fold></fold>
    }</fold>
}
