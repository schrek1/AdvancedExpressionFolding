package data;

import <fold text='...' expand='false'>java.util.List;
import java.util.Map;
import java.util.stream.Collectors;</fold>

@SuppressWarnings("ALL")
public class KotlinLambdaCollectorTestData {
    static class Order <fold text='{...}' expand='true'>{
        private final String id;
        private final String customerId;
        private final String region;

        Order(String id, String customerId, String region) <fold text='{...}' expand='true'>{
            this.id = id;
            this.customerId = customerId;
            this.region = region;
        }</fold>

        public String getId()<fold text=' { ' expand='false'> {
            </fold>return id;<fold text=' }' expand='false'>
        }</fold>

        public String getCustomerId()<fold text=' { ' expand='false'> {
            </fold>return customerId;<fold text=' }' expand='false'>
        }</fold>

        public String getRegion()<fold text=' { ' expand='false'> {
            </fold>return region;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    static class CustomerOrder <fold text='{...}' expand='true'>{
        CustomerOrder(String id, String region) <fold text='{}' expand='true'>{
        }</fold>
    }</fold>

    Map<String, CustomerOrder> latestOrderPerCustomer(List<Order> orders) <fold text='{...}' expand='true'>{
        return orders<fold text='' expand='false'>.stream()</fold>
                <fold text='.' expand='false'>.collect(Collectors.</fold>toMap(Order::getCustomerId,
                        <fold text='{' expand='false'>order -></fold> new CustomerOrder(<fold text='it' expand='false'>order</fold>.<fold text='i' expand='false'>getI</fold>d<fold text='' expand='false'>()</fold>, <fold text='it' expand='false'>order</fold>.<fold text='r' expand='false'>getR</fold>egion<fold text='' expand='false'>()</fold>)<fold text=' },' expand='false'>,</fold>
                        <fold text='{ ' expand='false'>(</fold>older, newer<fold text='' expand='false'>)</fold> -> newer<fold text=' })' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
    }</fold>

    Map<String, List<String>> idsPerRegion(List<Order> orders) <fold text='{...}' expand='true'>{
        return orders<fold text='' expand='false'>.stream()</fold>
                .collect(Collectors.groupingBy(<fold text='{' expand='false'>order -></fold> <fold text='it' expand='false'>order</fold>.<fold text='r' expand='false'>getR</fold>egion<fold text='' expand='false'>()</fold><fold text=' },' expand='false'>,</fold>
                        Collectors.mapping(<fold text='{' expand='false'>order -></fold> <fold text='it' expand='false'>order</fold>.<fold text='i' expand='false'>getI</fold>d<fold text='' expand='false'>()</fold><fold text=' },' expand='false'>,</fold> Collectors.toList())));
    }</fold>

    Map<String, String> oneLine(List<Order> orders) <fold text='{...}' expand='true'>{
        return orders.stream()<fold text='.' expand='false'>.collect(Collectors.</fold>toMap(Order::getId, Order::getRegion<fold text=')' expand='false'>,</fold> <fold text='{ ' expand='false'>(</fold>first, second<fold text='' expand='false'>)</fold> -> first<fold text=' }' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
    }</fold>
}
