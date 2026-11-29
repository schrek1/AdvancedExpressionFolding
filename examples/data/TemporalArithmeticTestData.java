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
        Instant expiresAt = issuedAt.plus(Duration.ofMinutes(15));
        LocalDate dueDate = invoiceDate.plusDays(30);
        OffsetDateTime cutoff = now.minusMonths(6).minusDays(1);
        Instant deadline = start.plus(timeout);
        Instant earlier = start.minus(timeout);
    }

    public void units(Instant issuedAt, LocalDate invoiceDate, LocalDateTime createdAt, int hours) {
        Instant a = issuedAt.plusSeconds(30);
        Instant b = issuedAt.minusMillis(250);
        LocalDate c = invoiceDate.plusWeeks(2);
        LocalDate d = invoiceDate.minusYears(1);
        LocalDateTime e = createdAt.plusHours(hours);
        LocalDateTime f = createdAt.plus(hours, ChronoUnit.HOURS);
        LocalDateTime g = createdAt.minus(3, ChronoUnit.WEEKS);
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
        ZonedDateTime a = zoned.plusDays(1);
        LocalTime b = opensAt.plusMinutes(90);
        Year c = year.plusYears(5);
        YearMonth d = month.minusMonths(3);
        Duration e = timeout.plus(grace);
        Duration f = timeout.plusMinutes(5);
        Period g = contract.plusMonths(6);
        Period h = contract.minus(Period.ofDays(2));
    }

    public void chains(LocalDate invoiceDate, Duration timeout) {
        LocalDate a = invoiceDate.plusMonths(1).minusDays(1).plusWeeks(2);
        LocalDate b = invoiceDate
            .plusMonths(1)
            .minusDays(1);
        LocalDate c = invoiceDate.plus(Period.ofDays(7)).plusDays(1);
        Instant d = Instant.now().plus(timeout).plusSeconds(1);
    }

    public void asArgument(LocalDate invoiceDate, Instant issuedAt) {
        schedule(invoiceDate.plusDays(1), issuedAt.plus(Duration.ofSeconds(30)));
        LocalDate next = true ? invoiceDate.plusDays(1) : invoiceDate;
        LocalDate parenthesized = (invoiceDate.plusDays(1));
        boolean due = (invoiceDate.plusDays(1)).isBefore(invoiceDate.plusDays(30));
    }

    public void insideOtherFolds(LocalDate invoiceDate) {
        boolean overdue = invoiceDate.plusDays(1).isBefore(invoiceDate);
        boolean early = invoiceDate.isAfter(invoiceDate.minusDays(1));
        String text = "due " + invoiceDate.plusDays(30);
        Object boxed = (Object) invoiceDate.plusDays(1);
    }

    public void negativeLiterals(LocalDate invoiceDate, Instant issuedAt) {
        LocalDate before = invoiceDate.plusDays(-1);
        LocalDate after = invoiceDate.minusDays(-1);
        Instant earlier = issuedAt.plus(-2, ChronoUnit.HOURS);
    }

    public void amountIsACall(Instant issuedAt, Duration timeout, Duration grace) {
        Instant a = issuedAt.plus(timeout.plus(grace));
        Instant b = issuedAt.plus(Duration.ofMinutes(5).plusSeconds(30));
    }

    public void staysUnfolded(LocalDate invoiceDate, Instant issuedAt, Duration timeout, Duration grace, int days, int extra, ChronoUnit unit, String label) {
        LocalDate sum = invoiceDate.plusDays(days + extra);
        Instant variableUnit = issuedAt.plus(days, unit);
        Instant halfDays = issuedAt.plus(days, ChronoUnit.HALF_DAYS);
        Instant conditionalAmount = issuedAt.plus(days > 1 ? timeout : grace);
        String joined = label + invoiceDate.plusDays(30);
    }

    public void chainedAfterwards(Clock clock, LocalDate invoiceDate) {
        OffsetDateTime day = OffsetDateTime.now(clock).minusDays(1);
        OffsetDateTime week = OffsetDateTime.now(clock).minusWeeks(1).truncatedTo(ChronoUnit.DAYS);
        OffsetDateTime month = OffsetDateTime.now(clock).minusMonths(1).truncatedTo(ChronoUnit.DAYS);
        OffsetDateTime year = OffsetDateTime.now(clock).minusYears(1).truncatedTo(ChronoUnit.DAYS);
        boolean same = invoiceDate.plusDays(1).equals(invoiceDate);
        LocalDate keepsCall = invoiceDate.plusDays(1).atStartOfDay().toLocalDate();
        LocalDate nextMonthStart = invoiceDate.plusMonths(1).withDayOfMonth(1);
    }

    public void legacyDateIsNotTemporal(Date date, Calendar calendar, Instant issuedAt) {
        Date moved = new Date(date.getTime() + 1000);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        Instant fromDate = date.toInstant().plusSeconds(1);
        long millis = Duration.ofMinutes(15).toMillis();
    }

    private void schedule(LocalDate day, Instant at) {
    }
}
