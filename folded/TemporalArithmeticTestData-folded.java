package data;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.Period;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;

public class TemporalArithmeticTestData {
    public void operators(Instant issuedAt, LocalDate invoiceDate, OffsetDateTime now, Instant start, Duration timeout) {
        Instant expiresAt = issuedAt + 15.minutes;
        LocalDate dueDate = invoiceDate + 30.days;
        OffsetDateTime cutoff = now - 6.months - 1.days;
        Instant deadline = start + timeout;
        Instant earlier = start - timeout;
    }

    public void units(Instant issuedAt, LocalDate invoiceDate, LocalDateTime createdAt, int hours) {
        Instant a = issuedAt + 30.seconds;
        Instant b = issuedAt - 250.milliseconds;
        LocalDate c = invoiceDate + 2.weeks;
        LocalDate d = invoiceDate - 1.years;
        LocalDateTime e = createdAt + hours.hours;
        LocalDateTime f = createdAt + hours.hours;
        LocalDateTime g = createdAt - 3.weeks;
    }

    public void everyTemporalType(
        ZonedDateTime zoned,
        LocalTime opensAt,
        Year year,
        YearMonth month,
        Duration timeout,
        Duration grace,
        Period contract
    ) {
        ZonedDateTime a = zoned + 1.days;
        LocalTime b = opensAt + 90.minutes;
        Year c = year + 5.years;
        YearMonth d = month - 3.months;
        Duration e = timeout + grace;
        Duration f = timeout + 5.minutes;
        Period g = contract + 6.months;
        Period h = contract - Period.ofDays(2);
    }

    public void chains(LocalDate invoiceDate, Duration timeout) {
        LocalDate a = invoiceDate + 1.months - 1.days + 2.weeks;
        LocalDate b = invoiceDate + 1.months - 1.days;
        LocalDate c = invoiceDate + Period.ofDays(7) + 1.days;
        Instant d = Instant.now() + timeout + 1.seconds;
    }

    public void asArgument(LocalDate invoiceDate, Instant issuedAt) {
        schedule(invoiceDate + 1.days, issuedAt + 30.seconds);
        LocalDate next = true ? invoiceDate + 1.days : invoiceDate;
        LocalDate parenthesized = (invoiceDate + 1.days);
        boolean due = invoiceDate + 1.days < invoiceDate + 30.days;
    }

    public void insideOtherFolds(LocalDate invoiceDate) {
        boolean overdue = invoiceDate + 1.days < invoiceDate;
        boolean early = invoiceDate > invoiceDate - 1.days;
        String text = "due ${invoiceDate + 30.days}";
        Object boxed = invoiceDate + 1.days;
    }

    public void negativeLiterals(LocalDate invoiceDate, Instant issuedAt) {
        LocalDate before = invoiceDate - 1.days;
        LocalDate after = invoiceDate + 1.days;
        Instant earlier = issuedAt - 2.hours;
    }

    public void amountIsACall(Instant issuedAt, Duration timeout, Duration grace) {
        Instant a = issuedAt + timeout.plus(grace);
        Instant b = issuedAt + 5.minutes.plusSeconds(30);
    }

    public void staysUnfolded(LocalDate invoiceDate, Instant issuedAt, Duration timeout, Duration grace, int days, int extra, ChronoUnit unit, String label) {
        LocalDate sum = invoiceDate.plusDays(days + extra);
        Instant variableUnit = issuedAt.plus(days, unit);
        Instant halfDays = issuedAt.plus(days, ChronoUnit.HALF_DAYS);
        Instant conditionalAmount = issuedAt.plus(days > 1 ? timeout : grace);
        String joined = label + invoiceDate.plusDays(30);
    }

    public void chainedAfterwards(Clock clock, LocalDate invoiceDate) {
        OffsetDateTime day = OffsetDateTime.now(clock) - 1.days;
        OffsetDateTime week = (OffsetDateTime.now(clock) - 1.weeks).truncatedTo(ChronoUnit.DAYS);
        OffsetDateTime month = (OffsetDateTime.now(clock) - 1.months).truncatedTo(ChronoUnit.DAYS);
        OffsetDateTime year = (OffsetDateTime.now(clock) - 1.years).truncatedTo(ChronoUnit.DAYS);
        boolean same = (invoiceDate + 1.days).equals(invoiceDate);
        LocalDate keepsCall = (invoiceDate + 1.days).atStartOfDay().toLocalDate();
        LocalDate nextMonthStart = (invoiceDate + 1.months).withDayOfMonth(1);
    }

    public void legacyDateIsNotTemporal(Date date, Calendar calendar, Instant issuedAt) {
        Date moved = new Date(date.getTime() + 1000);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        Instant fromDate = date.toInstant() + 1.seconds;
        long millis = 15.minutes.toMillis();
    }

    private void schedule(LocalDate day, Instant at) {
    }
}
