package data;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@SuppressWarnings("ALL")
public class KotlinLambdaCollectorTestData {
    static class Order {
        private final String id;
        private final String customerId;
        private final String region;

        Order(String id, String customerId, String region) {
            this.id = id;
            this.customerId = customerId;
            this.region = region;
        }

        public String getId() {
            return id;
        }

        public String getCustomerId() {
            return customerId;
        }

        public String getRegion() {
            return region;
        }
    }

    static class CustomerOrder {
        CustomerOrder(String id, String region) {
        }
    }

    Map<String, CustomerOrder> latestOrderPerCustomer(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.toMap(Order::getCustomerId,
                        order -> new CustomerOrder(order.getId(), order.getRegion()),
                        (older, newer) -> newer));
    }

    Map<String, List<String>> idsPerRegion(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(order -> order.getRegion(),
                        Collectors.mapping(order -> order.getId(), Collectors.toList())));
    }

    Map<String, String> oneLine(List<Order> orders) {
        return orders.stream().collect(Collectors.toMap(Order::getId, Order::getRegion, (first, second) -> first));
    }
}
