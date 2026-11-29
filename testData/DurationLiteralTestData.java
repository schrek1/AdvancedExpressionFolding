package data;

import <fold text='...' expand='false'>java.time.Duration;
import java.time.LocalDate;
import java.time.Period;
import java.util.concurrent.TimeUnit;

import static java.util.concurrent.TimeUnit.SECONDS;</fold>

public class DurationLiteralTestData {
    public void literals(OrderClient client) throws InterruptedException <fold text='{...}' expand='true'>{
        client.timeout(<fold text='' expand='false'>Duration.ofSeconds(</fold>30<fold text='.seconds' expand='false'>)</fold>);
        Duration retryDelay = <fold text='' expand='false'>Duration.ofMillis(</fold>250<fold text='.milliseconds' expand='false'>)</fold>;
        Duration cacheTtl = <fold text='' expand='false'>Duration.ofMinutes(</fold>15<fold text='.minutes' expand='false'>)</fold>;
        Duration sessionLength = <fold text='' expand='false'>Duration.ofHours(</fold>8L<fold text='.hours' expand='false'>)</fold>;
        Duration retention = <fold text='' expand='false'>Duration.ofDays(</fold>30<fold text='.days' expand='false'>)</fold>;
        Duration tick = <fold text='' expand='false'>Duration.ofNanos(</fold>1_000<fold text='.nanoseconds' expand='false'>)</fold>;

        <fold text='' expand='false'>TimeUnit.MILLISECONDS.</fold>sleep(500<fold text='.milliseconds)' expand='false'>)</fold>;
        <fold text='' expand='false'>TimeUnit.MICROSECONDS.</fold>sleep(10<fold text='.microseconds)' expand='false'>)</fold>;
        <fold text='' expand='false'>TimeUnit.NANOSECONDS.</fold>sleep(100<fold text='.nanoseconds)' expand='false'>)</fold>;
        <fold text='' expand='false'>TimeUnit.MINUTES.</fold>sleep(1<fold text='.minutes)' expand='false'>)</fold>;
        <fold text='' expand='false'>SECONDS.</fold>sleep(2<fold text='.seconds)' expand='false'>)</fold>;
    }</fold>

    public void periods(LocalDate invoiceDate) <fold text='{...}' expand='true'>{
        Period grace = <fold text='' expand='false'>Period.ofDays(</fold>3<fold text='.days' expand='false'>)</fold>;
        Period sprint = <fold text='' expand='false'>Period.ofWeeks(</fold>2<fold text='.weeks' expand='false'>)</fold>;
        Period term = <fold text='' expand='false'>Period.ofMonths(</fold>1<fold text='.months' expand='false'>)</fold>;
        Period contract = <fold text='' expand='false'>Period.ofYears(</fold>2<fold text='.years' expand='false'>)</fold>;
        LocalDate due = invoiceDate.plus(<fold text='' expand='false'>Period.ofMonths(</fold>1<fold text='.months' expand='false'>)</fold>);
        LocalDate earlier = invoiceDate.minus(<fold text='' expand='false'>Period.ofWeeks(</fold>2<fold text='.weeks' expand='false'>)</fold>);
    }</fold>

    public void periodsStayUnfolded(int days) <fold text='{...}' expand='true'>{
        Period variable = Period.ofDays(days);
        Period mixed = Period.of(1, 2, 3);
        Period negative = Period.ofMonths(-1);
    }</fold>

    public void staysUnfolded(OrderClient client, long seconds, TimeUnit unit) throws InterruptedException <fold text='{...}' expand='true'>{
        client.timeout(Duration.ofSeconds(seconds));
        client.timeout(Duration.ofSeconds(seconds * 2));
        client.timeout(Duration.ofSeconds(-1));
        client.timeout(Duration.ofSeconds(30, 500));
        client.timeout(Duration.of(30, java.time.temporal.ChronoUnit.SECONDS));
        unit.sleep(500);
        TimeUnit.SECONDS.sleep(seconds);
        Thread.sleep(500);
    }</fold>

    public interface OrderClient <fold text='{...}' expand='true'>{
        void timeout(Duration timeout);
    }</fold>
}
