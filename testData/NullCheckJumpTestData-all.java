package data;

import <fold text='...' expand='false'>java.util.List;
import java.util.Optional;</fold>

public class NullCheckJumpTestData {

    static class Order <fold text='{...}' expand='true'>{
        Order parent;

        void ship() <fold text='{}' expand='true'>{
        }</fold>

        String label()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>""<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static class NotFoundException extends RuntimeException <fold text='{...}' expand='true'>{
        NotFoundException(long id)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold>super("order <fold text='$' expand='false'>" + </fold>id<fold text='")' expand='false'>)</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    interface Repository <fold text='{...}' expand='true'>{
        Order find(long id);

       <fold text='@FindBy ' expand='false'> </fold>Optional<Order> findByName(String name);
    }</fold>

    Order cached;

    void returnVoid(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id)<fold text=' ?: ' expand='false'>;
        if (order == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return<fold text='' expand='false'>;
        }</fold></fold>
        order.ship();
    }</fold>

    void returnVoidWithoutBraces(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id)<fold text=' ?: ' expand='false'>;
        if (order == null) </fold>return<fold text='' expand='false'>;</fold>
        order.ship();
    }</fold>

    String returnNull(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id)<fold text=' ?: return null' expand='false'>;
        if (order == null) <fold text='{...}' expand='true'>{
            return null;
        }</fold></fold>
        return order.label();
    }</fold>

    String returnValueFromOptionalOrElseNull(Repository repository, String name) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.findByName(name)<fold text='' expand='false'>.orElse(null)</fold><fold text=' ?: ' expand='false'>;
        if (order == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return "unknown"<fold text='' expand='false'>;
        }</fold></fold>
        return order.label();
    }</fold>

    int returnValue(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id)<fold text=' ?: ' expand='false'>;
        if (order == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return -1<fold text='' expand='false'>;
        }</fold></fold>
        return order.label().length();
    }</fold>

    String throwNotFound(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id)<fold text=' ?: ' expand='false'>;
        if (order == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>throw <fold text='' expand='false'>new </fold>NotFoundException(id)<fold text='' expand='false'>;
        }</fold></fold>
        return order.label();
    }</fold>

    String returnNullAfterFieldRead() <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> current = cached<fold text=' ?: ' expand='false'>;
        if (current == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return null<fold text='' expand='false'>;
        }</fold></fold>
        return current.label();
    }</fold>

    String throwIllegalState(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id)<fold text=' ?: ' expand='false'>;
        if (order == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold><fold text='error' expand='false'>throw new IllegalStateException</fold>("order is missing")<fold text='' expand='false'>;
        }</fold></fold>
        return order.label();
    }</fold>

    void requireParameter<fold text='(@NonNull ' expand='true'>(</fold>Order order) <fold text='{...}' expand='true'>{
<fold text='' expand='false'>        if (order == null) <fold text='{...}' expand='true'>{
            throw new IllegalArgumentException("order is required");
        }</fold>
</fold>        order.ship();
    }</fold>

    void skipMissing(Repository repository, List<Long> ids) <fold text='{...}' expand='true'>{
        for <fold text='' expand='false'>(</fold><fold text='val' expand='false'>long</fold> id : ids<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            <fold text='val' expand='false'>Order</fold> order = repository.find(id)<fold text=' ?: ' expand='false'>;
            if (order == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
                </fold>continue<fold text='' expand='false'>;
            }</fold></fold>
            order.ship();
        }</fold>
    }</fold>

    void stopAtMissing(Repository repository, List<Long> ids) <fold text='{...}' expand='true'>{
        for <fold text='' expand='false'>(</fold><fold text='val' expand='false'>long</fold> id : ids<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            <fold text='val' expand='false'>Order</fold> order = repository.find(id)<fold text=' ?: ' expand='false'>;
            if (order == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
                </fold>break<fold text='' expand='false'>;
            }</fold></fold>
            order.ship();
        }</fold>
    }</fold>

    void fromFieldAndElement(Order[] orders) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> current = cached<fold text=' ?: ' expand='false'>;
        if (current == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return<fold text='' expand='false'>;
        }</fold></fold>
        <fold text='val' expand='false'>Order</fold> first = orders[0]<fold text=' ?: ' expand='false'>;
        if (first == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return<fold text='' expand='false'>;
        }</fold></fold>
        current.ship();
        first.ship();
    }</fold>

    void parameterAndFieldGuards(Order order, Order other) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>if (</fold>order<fold text=' ?: ' expand='false'> == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return<fold text='' expand='false'>;
        }</fold></fold>
        <fold text='' expand='false'>if (</fold>other.parent<fold text=' ?: ' expand='false'> == null) </fold>return<fold text='' expand='false'>;</fold>
        order.ship();
    }</fold>

    void guardAfterAnotherDeclaration(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id);
        <fold text='val' expand='false'>Order</fold> other = repository.find(id + 1);
        <fold text='' expand='false'>if (</fold>order<fold text=' ?: ' expand='false'> == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return<fold text='' expand='false'>;
        }</fold></fold>
        order.ship();
        other.ship();
    }</fold>

    void extraStatementInBody(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id);
        if <fold text='' expand='false'>(</fold>order == null<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            <fold text='' expand='false'>System.out.</fold>println("missing <fold text='$' expand='false'>" + </fold>id<fold text='")' expand='false'>)</fold>;
            return;
        }</fold>
        order.ship();
    }</fold>

    void withElseBranch(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id);
        if <fold text='' expand='false'>(</fold>order == null<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            return;
        }</fold> else <fold text='{...}' expand='true'>{
            order.ship();
        }</fold>
    }</fold>

    void commentInBody(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id);
        if <fold text='' expand='false'>(</fold>order == null<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            // nothing to ship
            return;
        }</fold>
        order.ship();
    }</fold>

    void commentBetweenDeclarationAndGuard(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id);
        // an order may be gone
        <fold text='' expand='false'>if (</fold>order<fold text=' ?: ' expand='false'> == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return<fold text='' expand='false'>;
        }</fold></fold>
        order.ship();
    }</fold>

    void variableUsedBeforeGuard(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id);
        <fold text='' expand='false'>System.out.</fold>println(order);
        <fold text='' expand='false'>if (</fold>order<fold text=' ?: ' expand='false'> == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return<fold text='' expand='false'>;
        }</fold></fold>
        order.ship();
    }</fold>

    void conditionWithMoreThanTheNullCheck(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = repository.find(id);
        if <fold text='' expand='false'>(</fold>order == null || id < 0<fold text='' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return;<fold text='' expand='false'>
        }</fold></fold>
        order.ship();
    }</fold>

    void variableReassignedLater(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='var' expand='false'>Order</fold> order = repository.find(id);
        <fold text='' expand='false'>if (</fold>order<fold text=' ?: ' expand='false'> == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return<fold text='' expand='false'>;
        }</fold></fold>
        order = repository.find(id + 1);
        order.ship();
    }</fold>

    void initializerThatIsNotACallOrAReference(Repository repository, long id) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Order</fold> order = id > 0 ? repository.find(id) : null;
        <fold text='' expand='false'>if (</fold>order<fold text=' ?: ' expand='false'> == null) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>return<fold text='' expand='false'>;
        }</fold></fold>
        order.ship();
    }</fold>

    void insideLambda(Repository repository, List<Long> ids) <fold text='{...}' expand='true'>{
        ids.forEach<fold text='' expand='false'>(id -></fold> <fold text='{...}' expand='true'>{
            <fold text='val' expand='false'>Order</fold> order = repository.find(<fold text='it' expand='false'>id</fold>);
            if <fold text='' expand='false'>(</fold>order == null<fold text='' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
                </fold>return;<fold text='' expand='false'>
            }</fold></fold>
            order.ship();
        }</fold><fold text='' expand='false'>)</fold>;
    }</fold>

    void breakOfSwitchIsNotALoopBreak(Repository repository, int kind, long id) <fold text='{...}' expand='true'>{
        switch <fold text='' expand='false'>(</fold>kind<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            case 1:
                <fold text='val' expand='false'>Order</fold> order = repository.find(id);
                if <fold text='' expand='false'>(</fold>order == null<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                    break;
                }</fold>
                order.ship();
                break;
            default:
                break;
        }</fold>
    }</fold>
}
