package data;

import <fold text='...' expand='false'>java.time.Duration;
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
        <fold text='val' expand='false'>Instant</fold> expiresAt = issuedAt<fold text=' + ' expand='false'>.plus(</fold><fold text='' expand='false'>Duration.ofMinutes(</fold>15<fold text='.minutes' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
        <fold text='val' expand='false'>LocalDate</fold> dueDate = invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>30<fold text='.days' expand='false'>)</fold>;
        <fold text='val' expand='false'>OffsetDateTime</fold> cutoff = now<fold text=' - ' expand='false'>.minusMonths(</fold>6<fold text='.months' expand='false'>)</fold><fold text=' - ' expand='false'>.minusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
        <fold text='val' expand='false'>Instant</fold> deadline = start<fold text=' + ' expand='false'>.plus(</fold>timeout<fold text='' expand='false'>)</fold>;
        <fold text='val' expand='false'>Instant</fold> earlier = start<fold text=' - ' expand='false'>.minus(</fold>timeout<fold text='' expand='false'>)</fold>;
    }</fold>

    public void units(Instant issuedAt, LocalDate invoiceDate, LocalDateTime createdAt, int hours) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Instant</fold> a = issuedAt<fold text=' + ' expand='false'>.plusSeconds(</fold>30<fold text='.seconds' expand='false'>)</fold>;
        <fold text='val' expand='false'>Instant</fold> b = issuedAt<fold text=' - ' expand='false'>.minusMillis(</fold>250<fold text='.milliseconds' expand='false'>)</fold>;
        <fold text='val' expand='false'>LocalDate</fold> c = invoiceDate<fold text=' + ' expand='false'>.plusWeeks(</fold>2<fold text='.weeks' expand='false'>)</fold>;
        <fold text='val' expand='false'>LocalDate</fold> d = invoiceDate<fold text=' - ' expand='false'>.minusYears(</fold>1<fold text='.years' expand='false'>)</fold>;
        <fold text='val' expand='false'>LocalDateTime</fold> e = createdAt<fold text=' + ' expand='false'>.plusHours(</fold>hours<fold text='.hours' expand='false'>)</fold>;
        <fold text='val' expand='false'>LocalDateTime</fold> f = createdAt<fold text=' + ' expand='false'>.plus(</fold>hours<fold text='.hours' expand='false'>, ChronoUnit.HOURS)</fold>;
        <fold text='val' expand='false'>LocalDateTime</fold> g = createdAt<fold text=' - ' expand='false'>.minus(</fold>3<fold text='.weeks' expand='false'>, ChronoUnit.WEEKS)</fold>;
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
        <fold text='val' expand='false'>ZonedDateTime</fold> a = zoned<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
        <fold text='val' expand='false'>LocalTime</fold> b = opensAt<fold text=' + ' expand='false'>.plusMinutes(</fold>90<fold text='.minutes' expand='false'>)</fold>;
        <fold text='val' expand='false'>Year</fold> c = year<fold text=' + ' expand='false'>.plusYears(</fold>5<fold text='.years' expand='false'>)</fold>;
        <fold text='val' expand='false'>YearMonth</fold> d = month<fold text=' - ' expand='false'>.minusMonths(</fold>3<fold text='.months' expand='false'>)</fold>;
        <fold text='val' expand='false'>Duration</fold> e = timeout<fold text=' + ' expand='false'>.plus(</fold>grace<fold text='' expand='false'>)</fold>;
        <fold text='val' expand='false'>Duration</fold> f = timeout<fold text=' + ' expand='false'>.plusMinutes(</fold>5<fold text='.minutes' expand='false'>)</fold>;
        <fold text='val' expand='false'>Period</fold> g = contract<fold text=' + ' expand='false'>.plusMonths(</fold>6<fold text='.months' expand='false'>)</fold>;
        <fold text='val' expand='false'>Period</fold> h = contract<fold text=' - ' expand='false'>.minus(</fold><fold text='' expand='false'>Period.ofDays(</fold>2<fold text='.days' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
    }</fold>

    public void chains(LocalDate invoiceDate, Duration timeout) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>LocalDate</fold> a = invoiceDate<fold text=' + ' expand='false'>.plusMonths(</fold>1<fold text='.months' expand='false'>)</fold><fold text=' - ' expand='false'>.minusDays(</fold>1<fold text='.days' expand='false'>)</fold><fold text=' + ' expand='false'>.plusWeeks(</fold>2<fold text='.weeks' expand='false'>)</fold>;
        <fold text='val' expand='false'>LocalDate</fold> b = invoiceDate<fold text=' + ' expand='false'>
            .plusMonths(</fold>1<fold text='.months' expand='false'>)</fold><fold text=' - ' expand='false'>
            .minusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
        <fold text='val' expand='false'>LocalDate</fold> c = invoiceDate<fold text=' + ' expand='false'>.plus(</fold><fold text='' expand='false'>Period.ofDays(</fold>7<fold text='.days' expand='false'>)</fold><fold text='' expand='false'>)</fold><fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
        <fold text='val' expand='false'>Instant</fold> d = Instant.now()<fold text=' + ' expand='false'>.plus(</fold>timeout<fold text='' expand='false'>)</fold><fold text=' + ' expand='false'>.plusSeconds(</fold>1<fold text='.seconds' expand='false'>)</fold>;
    }</fold>

    public void asArgument(LocalDate invoiceDate, Instant issuedAt) <fold text='{...}' expand='true'>{
        schedule(invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold>, issuedAt<fold text=' + ' expand='false'>.plus(</fold><fold text='' expand='false'>Duration.ofSeconds(</fold>30<fold text='.seconds' expand='false'>)</fold><fold text='' expand='false'>)</fold>);
        <fold text='val' expand='false'>LocalDate</fold> next = true ? invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold> : invoiceDate;
        <fold text='val' expand='false'>LocalDate</fold> parenthesized = (invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold>);
        <fold text='val' expand='false'>boolean</fold> due = <fold text='' expand='false'>(</fold>invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold><fold text=' < ' expand='false'>).isBefore(</fold>invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>30<fold text='.days' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
    }</fold>

    public void insideOtherFolds(LocalDate invoiceDate) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>boolean</fold> overdue = invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold><fold text=' < ' expand='false'>.isBefore(</fold>invoiceDate<fold text='' expand='false'>)</fold>;
        <fold text='val' expand='false'>boolean</fold> early = invoiceDate<fold text=' > ' expand='false'>.isAfter(</fold>invoiceDate<fold text=' - ' expand='false'>.minusDays(</fold>1<fold text='.days' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
        <fold text='val' expand='false'>String</fold> text = "due <fold text='${' expand='false'>" + </fold>invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>30<fold text='.days}"' expand='false'>)</fold>;
        <fold text='val' expand='false'>Object</fold> boxed = <fold text='' expand='false'>(Object) </fold>invoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days' expand='false'>)</fold>;
    }</fold>

    public void negativeLiterals(LocalDate invoiceDate, Instant issuedAt) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>LocalDate</fold> before = invoiceDate<fold text=' - ' expand='false'>.plusDays(-</fold>1<fold text='.days' expand='false'>)</fold>;
        <fold text='val' expand='false'>LocalDate</fold> after = invoiceDate<fold text=' + ' expand='false'>.minusDays(-</fold>1<fold text='.days' expand='false'>)</fold>;
        <fold text='val' expand='false'>Instant</fold> earlier = issuedAt<fold text=' - ' expand='false'>.plus(-</fold>2<fold text='.hours' expand='false'>, ChronoUnit.HOURS)</fold>;
    }</fold>

    public void amountIsACall(Instant issuedAt, Duration timeout, Duration grace) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Instant</fold> a = issuedAt<fold text=' + ' expand='false'>.plus(</fold>timeout.plus(grace)<fold text='' expand='false'>)</fold>;
        <fold text='val' expand='false'>Instant</fold> b = issuedAt<fold text=' + ' expand='false'>.plus(</fold><fold text='' expand='false'>Duration.ofMinutes(</fold>5<fold text='.minutes' expand='false'>)</fold>.plusSeconds(30)<fold text='' expand='false'>)</fold>;
    }</fold>

    public void staysUnfolded(LocalDate invoiceDate, Instant issuedAt, Duration timeout, Duration grace, int days, int extra, ChronoUnit unit, String label) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>LocalDate</fold> sum = invoiceDate.plusDays(days + extra);
        <fold text='val' expand='false'>Instant</fold> variableUnit = issuedAt.plus(days, unit);
        <fold text='val' expand='false'>Instant</fold> halfDays = issuedAt.plus(days, ChronoUnit.HALF_DAYS);
        <fold text='val' expand='false'>Instant</fold> conditionalAmount = issuedAt.plus(days > 1 ? timeout : grace);
        <fold text='val' expand='false'>boolean</fold> same = <fold text='(i' expand='false'>i</fold>nvoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days)' expand='false'>)</fold><fold text=' ≡ ' expand='false'>.equals(</fold>invoiceDate<fold text='' expand='false'>)</fold>;
        <fold text='val' expand='false'>String</fold> joined = label + invoiceDate.plusDays(30);
        <fold text='val' expand='false'>LocalDate</fold> keepsCall = <fold text='(i' expand='false'>i</fold>nvoiceDate<fold text=' + ' expand='false'>.plusDays(</fold>1<fold text='.days)' expand='false'>)</fold>.atStartOfDay().toLocalDate();
    }</fold>

    public void legacyDateIsNotTemporal(Date date, Calendar calendar, Instant issuedAt) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Date</fold> moved = <fold text='' expand='false'>new </fold>Date(date.<fold text='t' expand='false'>getT</fold>ime<fold text='' expand='false'>()</fold> + 1000);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        <fold text='val' expand='false'>Instant</fold> fromDate = date.toInstant()<fold text=' + ' expand='false'>.plusSeconds(</fold>1<fold text='.seconds' expand='false'>)</fold>;
        <fold text='val' expand='false'>long</fold> millis = <fold text='' expand='false'>Duration.ofMinutes(</fold>15<fold text='.minutes' expand='false'>)</fold>.toMillis();
    }</fold>

    private void schedule(LocalDate day, Instant at) <fold text='{}' expand='true'>{
    }</fold>
}
