package data;

import <fold text='...' expand='false'>java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;</fold>

public class StreamAssociateTestData {

    record Customer(String email, String name) <fold text='{...}' expand='true'>{
    }</fold>

    static class Order <fold text='{...}' expand='true'>{
        private String id;
        private BigDecimal amount;
        private boolean paid;

        public String getId()<fold text=' { ' expand='false'> {
            </fold>return id;<fold text=' }' expand='false'>
        }</fold>

        public BigDecimal getAmount()<fold text=' { ' expand='false'> {
            </fold>return amount;<fold text=' }' expand='false'>
        }</fold>

        public boolean isPaid()<fold text=' { ' expand='false'> {
            </fold>return paid;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    public void associate(List<Order> orders, List<Customer> customers) <fold text='{...}' expand='true'>{
        Map<String, Order> byId = orders<fold text='.associateBy { it.id }' expand='false'>.stream().collect(toMap(Order::getId, identity()))</fold>;
        Map<String, Order> firstById = orders<fold text='.distinctBy { it.id }.associateBy { it.id }' expand='false'>.stream().collect(toMap(Order::getId, identity(), (first, _) -> first))</fold>;
        Map<String, Order> lastById = orders<fold text='.associateBy { it.id }' expand='false'>.stream().collect(toMap(Order::getId, Function.identity(), (first, second) -> second))</fold>;
        Map<String, BigDecimal> amountById = orders<fold text='.associate { it.id to it.amount }' expand='false'>.stream().collect(Collectors.toMap(Order::getId, Order::getAmount))</fold>;
        Map<String, String> nameByEmail = customers<fold text='.distinctBy { it.email }.associate { it.email to it.name }' expand='false'>.stream().collect(toMap(Customer::email, Customer::name, (first, _) -> first))</fold>;
        Map<String, Customer> byEmail = customers<fold text='.associateBy { it.email }' expand='false'>.stream().collect(toMap(Customer::email, customer -> customer))</fold>;
        Map<Order, BigDecimal> amountByOrder = orders<fold text='.associateWith { it.amount }' expand='false'>.stream().collect(toMap(identity(), Order::getAmount))</fold>;
        Map<String, Order> paidById = orders.stream()
                .filter(Order::isPaid)
                <fold text='.associateBy { it.id }' expand='false'>.collect(toMap(Order::getId, identity()))</fold>;

        Map<String, Order> merged = orders.stream().collect(toMap(Order::getId, identity(), (first, second) -> pick(first, second)));
        Map<String, Order> sorted = orders.stream().collect(toMap(Order::getId, identity(), (first, _) -> first, TreeMap::new));
        Map<String, BigDecimal> trimmedIds = orders.stream().collect(toMap(order -> order.<fold text='i' expand='false'>getI</fold>d<fold text='' expand='false'>()</fold>.trim(), Order::getAmount));
    }</fold>

    private Order pick(Order first, Order second)<fold text=' { ' expand='false'> {
        </fold>return first.<fold text='p' expand='false'>isP</fold>aid<fold text='' expand='false'>()</fold> ? first : second;<fold text=' }' expand='false'>
    }</fold>
}
