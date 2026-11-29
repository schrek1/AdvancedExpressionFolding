package data;

import <fold text='...' expand='false'>java.time.Clock;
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
import java.util.Date;</fold>

public class TemporalArithmeticTestData {
    public void operators(Instant issuedAt, LocalDate invoiceDate, OffsetDateTime now, Instant start, Duration timeout) <fold text='{...}' expand='true'>{
        Instant expiresAt = issuedAt<fold text=' + ' expand='false'>.plus(</fold><fold text='' expand='false'>Duration.ofMinutes(</fold>15<fold text='.minutes' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
        LocalDate dueDate = invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>30<fold text='.days' expand='false'>)</fold>;
        OffsetDateTime cutoff = now<fold text=' - ' expand='false'>.minusMonths(</fold>6<fold text='.months' expand='false'>)</fold><fold text=' - ' expand='false'>.minusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
        Instant deadline = start<fold text=' + ' expand='false'>.plus(</fold>timeout<fold text='' expand='false'>)</fold>;
        Instant earlier = start<fold text=' - ' expand='false'>.minus(</fold>timeout<fold text='' expand='false'>)</fold>;
    }</fold>

    public void units(Instant issuedAt, LocalDate invoiceDate, LocalDateTime createdAt, int hours) <fold text='{...}' expand='true'>{
        Instant a = issuedAt<fold text=' + ' expand='false'>.plusSeconds(</fold>30<fold text='.seconds' expand='false'>)</fold>;
        Instant b = issuedAt<fold text=' - ' expand='false'>.minusMillis(</fold>250<fold text='.milliseconds' expand='false'>)</fold>;
        LocalDate c = invoiceDate<fold text=' + ' expand='false'>.plusWeeks(</fold>2<fold text='.weeks' expand='false'>)</fold>;
        LocalDate d = invoiceDate<fold text=' - ' expand='false'>.minusYears(</fold>1<fold text='.years' expand='false'>)</fold>;
        LocalDateTime e = createdAt<fold text=' + ' expand='false'>.plusHours(</fold>hours<fold text='.hours' expand='false'>)</fold>;
        LocalDateTime f = createdAt<fold text=' + ' expand='false'>.plus(</fold>hours<fold text='.hours' expand='false'>, ChronoUnit.HOURS)</fold>;
        LocalDateTime g = createdAt<fold text=' - ' expand='false'>.minus(</fold>3<fold text='.weeks' expand='false'>, ChronoUnit.WEEKS)</fold>;
    }</fold>

    public void everyTemporalType(
        ZonedDateTime zoned,
        LocalTime opensAt,
        Year year,
        YearMonth month,
        Duration timeout,
        Duration grace,
        Period contract
    ) <fold text='{...}' expand='true'>{
        ZonedDateTime a = zoned<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
        LocalTime b = opensAt<fold text=' + ' expand='false'>.plusMinutes(</fold>90<fold text='.minutes' expand='false'>)</fold>;
        Year c = year<fold text=' + ' expand='false'>.plusYears(</fold>5<fold text='.years' expand='false'>)</fold>;
        YearMonth d = month<fold text=' - ' expand='false'>.minusMonths(</fold>3<fold text='.months' expand='false'>)</fold>;
        Duration e = timeout<fold text=' + ' expand='false'>.plus(</fold>grace<fold text='' expand='false'>)</fold>;
        Duration f = timeout<fold text=' + ' expand='false'>.plusMinutes(</fold>5<fold text='.minutes' expand='false'>)</fold>;
        Period g = contract<fold text=' + ' expand='false'>.plusMonths(</fold>6<fold text='.months' expand='false'>)</fold>;
        Period h = contract<fold text=' - ' expand='false'>.minus(</fold><fold text='' expand='false'>Period.ofDays(</fold>2<fold text='.days' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
    }</fold>

    public void chains(LocalDate invoiceDate, Duration timeout) <fold text='{...}' expand='true'>{
        LocalDate a = invoiceDate<fold text=' + ' expand='false'>.plusMonths(</fold>1<fold text='.months' expand='false'>)</fold><fold text=' - ' expand='false'>.minusDays(</fold>1<fold text='.days' expand='false'>)</fold><fold text=' + ' expand='false'>.plusWeeks(</fold>2<fold text='.weeks' expand='false'>)</fold>;
        LocalDate b = invoiceDate<fold text=' + ' expand='false'>
            .plusMonths(</fold>1<fold text='.months' expand='false'>)</fold><fold text=' - ' expand='false'>
            .minusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
        LocalDate c = invoiceDate<fold text=' + ' expand='false'>.plus(</fold><fold text='' expand='false'>Period.ofDays(</fold>7<fold text='.days' expand='false'>)</fold><fold text='' expand='false'>)</fold><fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
        Instant d = Instant.now()<fold text=' + ' expand='false'>.plus(</fold>timeout<fold text='' expand='false'>)</fold><fold text=' + ' expand='false'>.plusSeconds(</fold>1<fold text='.seconds' expand='false'>)</fold>;
    }</fold>

    public void asArgument(LocalDate invoiceDate, Instant issuedAt) <fold text='{...}' expand='true'>{
        schedule(invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold>, issuedAt<fold text=' + ' expand='false'>.plus(</fold><fold text='' expand='false'>Duration.ofSeconds(</fold>30<fold text='.seconds' expand='false'>)</fold><fold text='' expand='false'>)</fold>);
        LocalDate next = true ? invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold> : invoiceDate;
        LocalDate parenthesized = (invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold>);
        boolean due = <fold text='' expand='false'>(</fold>invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold><fold text=' < ' expand='false'>).isBefore(</fold>invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>30<fold text='.days' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
    }</fold>

    public void insideOtherFolds(LocalDate invoiceDate) <fold text='{...}' expand='true'>{
        boolean overdue = invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold><fold text=' < ' expand='false'>.isBefore(</fold>invoiceDate<fold text='' expand='false'>)</fold>;
        boolean early = invoiceDate<fold text=' > ' expand='false'>.isAfter(</fold>invoiceDate<fold text=' - ' expand='false'>.minusDays(</fold>1<fold text='.days' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
        String text = "due <fold text='${' expand='false'>" + </fold>invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>30<fold text='.days}"' expand='false'>)</fold>;
        Object boxed = <fold text='' expand='false'>(Object) </fold>invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
    }</fold>

    public void negativeLiterals(LocalDate invoiceDate, Instant issuedAt) <fold text='{...}' expand='true'>{
        LocalDate before = invoiceDate<fold text=' - ' expand='false'>.plusDays(-</fold>1<fold text='.days' expand='false'>)</fold>;
        LocalDate after = invoiceDate<fold text=' + ' expand='false'>.minusDays(-</fold>1<fold text='.days' expand='false'>)</fold>;
        Instant earlier = issuedAt<fold text=' - ' expand='false'>.plus(-</fold>2<fold text='.hours' expand='false'>, ChronoUnit.HOURS)</fold>;
    }</fold>

    public void amountIsACall(Instant issuedAt, Duration timeout, Duration grace) <fold text='{...}' expand='true'>{
        Instant a = issuedAt<fold text=' + ' expand='false'>.plus(</fold>timeout.plus(grace)<fold text='' expand='false'>)</fold>;
        Instant b = issuedAt<fold text=' + ' expand='false'>.plus(</fold><fold text='' expand='false'>Duration.ofMinutes(</fold>5<fold text='.minutes' expand='false'>)</fold>.plusSeconds(30)<fold text='' expand='false'>)</fold>;
    }</fold>

    public void staysUnfolded(LocalDate invoiceDate, Instant issuedAt, Duration timeout, Duration grace, int days, int extra, ChronoUnit unit, String label) <fold text='{...}' expand='true'>{
        LocalDate sum = invoiceDate.plusDays(days + extra);
        Instant variableUnit = issuedAt.plus(days, unit);
        Instant halfDays = issuedAt.plus(days, ChronoUnit.HALF_DAYS);
        Instant conditionalAmount = issuedAt.plus(days > 1 ? timeout : grace);
        String joined = label + invoiceDate.plusDays(30);
    }</fold>

    public void chainedAfterwards(Clock clock, LocalDate invoiceDate) <fold text='{...}' expand='true'>{
        OffsetDateTime day = OffsetDateTime.now(clock)<fold text=' - ' expand='false'>.minusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
        OffsetDateTime week = <fold text='(O' expand='false'>O</fold>ffsetDateTime.now(clock)<fold text=' - ' expand='false'>.minusWeeks(</fold>1<fold text='.weeks)' expand='false'>)</fold>.truncatedTo(ChronoUnit.DAYS);
        OffsetDateTime month = <fold text='(O' expand='false'>O</fold>ffsetDateTime.now(clock)<fold text=' - ' expand='false'>.minusMonths(</fold>1<fold text='.months)' expand='false'>)</fold>.truncatedTo(ChronoUnit.DAYS);
        OffsetDateTime year = <fold text='(O' expand='false'>O</fold>ffsetDateTime.now(clock)<fold text=' - ' expand='false'>.minusYears(</fold>1<fold text='.years)' expand='false'>)</fold>.truncatedTo(ChronoUnit.DAYS);
        boolean same = <fold text='(i' expand='false'>i</fold>nvoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days)' expand='false'>)</fold>.equals(invoiceDate);
        LocalDate keepsCall = <fold text='(i' expand='false'>i</fold>nvoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days)' expand='false'>)</fold>.atStartOfDay().toLocalDate();
        LocalDate nextMonthStart = <fold text='(i' expand='false'>i</fold>nvoiceDate<fold text=' + ' expand='false'>.plusMonths(</fold>1<fold text='.months)' expand='false'>)</fold>.withDayOfMonth(1);
    }</fold>

    public void legacyDateIsNotTemporal(Date date, Calendar calendar, Instant issuedAt) <fold text='{...}' expand='true'>{
        Date moved = new Date(date.getTime() + 1000);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        Instant fromDate = date.toInstant()<fold text=' + ' expand='false'>.plusSeconds(</fold>1<fold text='.seconds' expand='false'>)</fold>;
        long millis = <fold text='' expand='false'>Duration.ofMinutes(</fold>15<fold text='.minutes' expand='false'>)</fold>.toMillis();
    }</fold>

    private void schedule(LocalDate day, Instant at) <fold text='{}' expand='true'>{
    }</fold>
}
