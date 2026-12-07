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
        Map<String, Order> byId = orders.associateBy { it.id };
        Map<String, Order> firstById = orders.distinctBy { it.id }.associateBy { it.id };
        Map<String, Order> lastById = orders.associateBy { it.id };
        Map<String, BigDecimal> amountById = orders.associate { it.id to it.amount };
        Map<String, String> nameByEmail = customers.distinctBy { it.email }.associate { it.email to it.name };
        Map<String, Customer> byEmail = customers.associateBy { it.email };
        Map<Order, BigDecimal> amountByOrder = orders.associateWith { it.amount };
        Map<String, Order> paidById = orders.stream()
                .filter(Order::isPaid)
                .associateBy { it.id };

        Map<String, Order> merged = orders.stream().collect(toMap(Order::getId, identity(), (first, second) -> pick(first, second)));
        Map<String, Order> sorted = orders.stream().collect(toMap(Order::getId, identity(), (first, _) -> first, TreeMap::new));
        Map<String, BigDecimal> trimmedIds = orders.stream().collect(toMap(order -> order.id.trim(), Order::getAmount));
    }

    private Order pick(Order first, Order second) {
        return first.paid ? first : second;
    }
}
