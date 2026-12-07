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
        private boolean paid;<fold text='' expand='false'>

        </fold><fold text='' expand='false'>public String getId()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>id<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public BigDecimal getAmount()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>amount<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public boolean isPaid()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>paid<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold>
    }</fold>

    public void associate(List<Order> orders, List<Customer> customers) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Map<String, Order></fold> byId = orders<fold text='.associateBy { it.id }' expand='false'>.stream().collect(toMap(Order::getId, identity()))</fold>;
        <fold text='val' expand='false'>Map<String, Order></fold> firstById = orders<fold text='.distinctBy { it.id }.associateBy { it.id }' expand='false'>.stream().collect(toMap(Order::getId, identity(), (first, _) -> first))</fold>;
        <fold text='val' expand='false'>Map<String, Order></fold> lastById = orders<fold text='.associateBy { it.id }' expand='false'>.stream().collect(toMap(Order::getId, Function.identity(), (first, second) -> second))</fold>;
        <fold text='val' expand='false'>Map<String, BigDecimal></fold> amountById = orders<fold text='.associate { it.id to it.amount }' expand='false'>.stream().collect(Collectors.toMap(Order::getId, Order::getAmount))</fold>;
        <fold text='val' expand='false'>Map<String, String></fold> nameByEmail = customers<fold text='.distinctBy { it.email }.associate { it.email to it.name }' expand='false'>.stream().collect(toMap(Customer::email, Customer::name, (first, _) -> first))</fold>;
        <fold text='val' expand='false'>Map<String, Customer></fold> byEmail = customers<fold text='.associateBy { it.email }' expand='false'>.stream().collect(toMap(Customer::email, customer -> customer))</fold>;
        <fold text='val' expand='false'>Map<Order, BigDecimal></fold> amountByOrder = orders<fold text='.associateWith { it.amount }' expand='false'>.stream().collect(toMap(identity(), Order::getAmount))</fold>;
        <fold text='val' expand='false'>Map<String, Order></fold> paidById = orders<fold text='' expand='false'>.stream()</fold>
                .filter(Order::isPaid)
                <fold text='.associateBy { it.id }' expand='false'>.collect(toMap(Order::getId, identity()))</fold>;

        <fold text='val' expand='false'>Map<String, Order></fold> merged = orders<fold text='.' expand='false'>.stream().</fold>collect(toMap(Order::getId, identity()<fold text=')' expand='false'>,</fold> <fold text='{ ' expand='false'>(</fold>first, second<fold text='' expand='false'>)</fold> -> pick(first, second)<fold text=' }' expand='false'>)</fold>);
        <fold text='val' expand='false'>Map<String, Order></fold> sorted = orders<fold text='.' expand='false'>.stream().</fold>collect(toMap(Order::getId, identity(), <fold text='{ ' expand='false'>(</fold>first, _<fold text='' expand='false'>)</fold> -> first<fold text=' },' expand='false'>,</fold> TreeMap::new));
        <fold text='val' expand='false'>Map<String, BigDecimal></fold> trimmedIds = orders<fold text='.' expand='false'>.stream().</fold>collect(toMap(<fold text='{' expand='false'>order -></fold> <fold text='it' expand='false'>order</fold>.<fold text='i' expand='false'>getI</fold>d<fold text='' expand='false'>()</fold>.trim()<fold text=' },' expand='false'>,</fold> Order::getAmount));
    }</fold>

    private Order pick(Order first, Order second)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
        </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>first.<fold text='p' expand='false'>isP</fold>aid<fold text='' expand='false'>()</fold> ? first : second<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
    </fold>}</fold>
}
