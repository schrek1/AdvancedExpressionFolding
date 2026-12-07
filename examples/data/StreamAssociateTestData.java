package data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;

public class StreamAssociateTestData {

    record Customer(String email, String name) {
    }

    static class Order {
        private String id;
        private BigDecimal amount;
        private boolean paid;

        public String getId() {
            return id;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public boolean isPaid() {
            return paid;
        }
    }

    public void associate(List<Order> orders, List<Customer> customers) {
        Map<String, Order> byId = orders.stream().collect(toMap(Order::getId, identity()));
        Map<String, Order> firstById = orders.stream().collect(toMap(Order::getId, identity(), (first, _) -> first));
        Map<String, Order> lastById = orders.stream().collect(toMap(Order::getId, Function.identity(), (first, second) -> second));
        Map<String, BigDecimal> amountById = orders.stream().collect(Collectors.toMap(Order::getId, Order::getAmount));
        Map<String, String> nameByEmail = customers.stream().collect(toMap(Customer::email, Customer::name, (first, _) -> first));
        Map<String, Customer> byEmail = customers.stream().collect(toMap(Customer::email, customer -> customer));
        Map<Order, BigDecimal> amountByOrder = orders.stream().collect(toMap(identity(), Order::getAmount));
        Map<String, Order> paidById = orders.stream()
                .filter(Order::isPaid)
                .collect(toMap(Order::getId, identity()));

        Map<String, Order> merged = orders.stream().collect(toMap(Order::getId, identity(), (first, second) -> pick(first, second)));
        Map<String, Order> sorted = orders.stream().collect(toMap(Order::getId, identity(), (first, _) -> first, TreeMap::new));
        Map<String, BigDecimal> trimmedIds = orders.stream().collect(toMap(order -> order.getId().trim(), Order::getAmount));
    }

    private Order pick(Order first, Order second) {
        return first.isPaid() ? first : second;
    }
}
