package data;

import <fold text='...' expand='false'>java.util.List;
import java.util.Map;
import java.util.stream.Collectors;</fold>

@SuppressWarnings("ALL")
public class KotlinLambdaCollectorTestData {
   <fold text=' @RequiredArgsConstructor(package) @Getter ' expand='false'> </fold>static class Order <fold text='{...}' expand='true'>{
        private final String id;
        private final String customerId;
        private final String region;<fold text='' expand='false'>

        </fold><fold text='' expand='false'>Order(String id, String customerId, String region) <fold text='{...}' expand='true'>{
            this.id = <fold text='<<' expand='false'>id</fold>;
            this.customerId = <fold text='<<' expand='false'>customerId</fold>;
            this.region = <fold text='<<' expand='false'>region</fold>;
        }</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public String getId()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>id<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public String getCustomerId()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>customerId<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public String getRegion()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>region<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold>
    }</fold>

    static class CustomerOrder <fold text='{...}' expand='true'>{
        CustomerOrder(String id, String region) <fold text='{}' expand='true'>{
        }</fold>
    }</fold>

    Map<String, CustomerOrder> latestOrderPerCustomer(List<Order> orders) <fold text='{...}' expand='true'>{
        return orders<fold text='' expand='false'>.stream()</fold>
                <fold text='.' expand='false'>.collect(Collectors.</fold>toMap(Order::getCustomerId,
                        <fold text='{' expand='false'>order -></fold> <fold text='' expand='false'>new </fold>CustomerOrder(<fold text='it' expand='false'>order</fold>.<fold text='i' expand='false'>getI</fold>d<fold text='' expand='false'>()</fold>, <fold text='it' expand='false'>order</fold>.<fold text='r' expand='false'>getR</fold>egion<fold text='' expand='false'>()</fold>)<fold text=' },' expand='false'>,</fold>
                        <fold text='{ ' expand='false'>(</fold>older, newer<fold text='' expand='false'>)</fold> -> newer<fold text=' })' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
    }</fold>

    Map<String, List<String>> idsPerRegion(List<Order> orders) <fold text='{...}' expand='true'>{
        return orders<fold text='' expand='false'>.stream()</fold>
                .collect(Collectors.groupingBy(<fold text='{' expand='false'>order -></fold> <fold text='it' expand='false'>order</fold>.<fold text='r' expand='false'>getR</fold>egion<fold text='' expand='false'>()</fold><fold text=' },' expand='false'>,</fold>
                        Collectors.mapping(<fold text='{' expand='false'>order -></fold> <fold text='it' expand='false'>order</fold>.<fold text='i' expand='false'>getI</fold>d<fold text='' expand='false'>()</fold><fold text=' },' expand='false'>,</fold> Collectors.toList())));
    }</fold>

    Map<String, String> oneLine(List<Order> orders) <fold text='{...}' expand='true'>{<fold text=' ' expand='true'>
        </fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>orders.stream()<fold text='.' expand='false'>.collect(Collectors.</fold>toMap(Order::getId, Order::getRegion<fold text=')' expand='false'>,</fold> <fold text='{ ' expand='false'>(</fold>first, second<fold text='' expand='false'>)</fold> -> first<fold text=' }' expand='false'>)</fold><fold text='' expand='false'>)</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'>
    </fold>}</fold>
}
