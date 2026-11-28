package data;

import <fold text='...' expand='false'>java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;</fold>

@SuppressWarnings("ALL")
public class OptionalTestData {

    public void enter(Optional<Data> opt, Data data, Data dataNull) <fold text='{...}' expand='true'>{
        Object o = null;
        if (opt.isPresent()) <fold text='{...}' expand='true'>{
            o = opt<fold text='!!' expand='false'>.get()</fold>;
        }</fold>
        o = opt<fold text='!!' expand='false'>.orElseThrow()</fold>;

        o = <fold text='' expand='false'>Optional.ofNullable(</fold>dataNull<fold text='' expand='false'>)</fold>;
        o = <fold text='' expand='false'>Optional.of(</fold>data<fold text='!!' expand='false'>)</fold>;

        o = <fold text='' expand='false'>Optional.ofNullable(</fold>dataNull<fold text='' expand='false'>)</fold><fold text=' ?: ' expand='false'>.orElseGet(this::</fold>orElseGetReturn<fold text='()' expand='false'>)</fold>;
        o = <fold text='' expand='false'>Optional.ofNullable(</fold>dataNull<fold text='' expand='false'>)</fold><fold text=' ?: ' expand='false'>.orElseGet(() -> </fold>data.getData().getData()<fold text='' expand='false'>)</fold>;

        o = <fold text='' expand='false'>Optional.of(</fold>data<fold text='!!' expand='false'>)</fold><fold text='.' expand='false'>.map(</fold><fold text='data' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text=' ?: ' expand='false'>.orElse(</fold>null<fold text='' expand='false'>)</fold>;
        o = <fold text='' expand='false'>Optional.ofNullable(</fold>dataNull<fold text='' expand='false'>)</fold>.map(OptionalTestData::getOutsideData)<fold text='!!' expand='false'>.get()</fold>;

        o = opt.map(Data::new).filter(Data.class::isInstance).map(Data.class::cast);

        o = <fold text='' expand='false'>Optional.of(</fold>data<fold text='!!' expand='false'>)</fold>.map(Data::<fold text='data' expand='false'>getData</fold>)
                .map(Data::<fold text='data' expand='false'>getData</fold>)
                .filter(it -> it.ok)
                .map(Function.identity())<fold text='?.' expand='false'>
                .map(</fold><fold text='ok' expand='false'>Data::isOk</fold><fold text='' expand='false'>)</fold>
                .map(it -> !it).map(it -> <fold text='{...}' expand='true'>{
                var s = it.toString();
        return s.equals("false");
                }</fold>)<fold text=' ?: ' expand='false'>.orElse(</fold>null<fold text='' expand='false'>)</fold>;

        o = <fold text='' expand='false'>Optional.of(</fold>data.getData()<fold text='!!' expand='false'>)</fold>.map(OptionalTestData::getOutsideData)<fold text='?.' expand='false'>.map(</fold><fold text='string' expand='false'>Data::getString</fold><fold text='' expand='false'>)</fold><fold text=' ?: ' expand='false'>.orElse(</fold>data.getString()<fold text='' expand='false'>)</fold>;

        <fold text='' expand='false'>Optional.of(</fold>data<fold text='!!' expand='false'>)</fold>.flatMap(this::ofNullable).map(data::getDataMethod)<fold text=' ?: ' expand='false'>.orElseGet(() -> </fold>getOutsideData(data)<fold text='' expand='false'>)</fold>;

        o = opt<fold text=' ?: ' expand='false'>.orElseGet(</fold>OptionalTestData<fold text='.' expand='false'>::</fold>fallbackData<fold text='()' expand='false'>)</fold>;
        o = opt<fold text=' ?: ' expand='false'>.orElseGet(</fold>data<fold text='.' expand='false'>::</fold>getData<fold text='()' expand='false'>)</fold>;
        o = Optional.<fold text='<~>' expand='false'><StringBuilder></fold>empty()<fold text=' ?: ' expand='false'>.orElseGet(</fold>StringBuilder<fold text='()' expand='false'>::new)</fold>;
        o = opt.orElseGet(() -> <fold text='{...}' expand='true'>{
            return data;
        }</fold>);

        o =<fold text=' listOfNotNull(' expand='false'> </fold>Optional.<fold text='<~>' expand='false'><Data></fold>empty()<fold text='?.' expand='false'>.map(</fold><fold text='data' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text=')' expand='false'>.stream()</fold><fold text='*.' expand='false'>.map(</fold><fold text='data()' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text='.filterNotNull()' expand='false'>.filter(Objects::nonNull</fold><fold text='' expand='false'>)</fold>.findAny()<fold text='?.' expand='false'>.map(</fold><fold text='string' expand='false'>Data::getString</fold><fold text='' expand='false'>)</fold><fold text='!!' expand='false'>.get()</fold>;

        o = opt<fold text='?.' expand='false'>.map(</fold><fold text='data' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text=' ?: ' expand='false'>.orElse(</fold>null<fold text='' expand='false'>)</fold>;

        o =<fold text=' listOfNotNull(' expand='false'> </fold>Optional.<fold text='<~>' expand='false'><Data></fold>empty()<fold text='?.' expand='false'>.map(</fold><fold text='data' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text=')' expand='false'>.stream()</fold><fold text='*.' expand='false'>.map(</fold><fold text='data()' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text='.filterNotNull()' expand='false'> .filter(Objects::nonNull</fold><fold text='' expand='false'>)</fold>.findAny()<fold text='?.' expand='false'>.map(</fold><fold text='string' expand='false'>Data::getString</fold><fold text='' expand='false'>)</fold><fold text='!!' expand='false'>.get()</fold>;

        Stream.of(data)<fold text='*.' expand='false'>.map(</fold><fold text='data()' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text='.filterNotNull()' expand='false'>.filter(Objects::nonNull</fold><fold text='' expand='false'>)</fold>;
        Stream.of(data)<fold text='*.' expand='false'>.map(</fold><fold text='data()' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text='.filterNotNull()' expand='false'> .filter(Objects::nonNull</fold><fold text='' expand='false'>)</fold><fold text='*.' expand='false'>.map(</fold><fold text='data()' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold>.findFirst()<fold text='!!' expand='false'>.orElseThrow()</fold>;

        o =<fold text=' listOfNotNull(' expand='false'> </fold>opt<fold text='?.' expand='false'>.map(</fold><fold text='data' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text=')' expand='false'>.stream()</fold>;
        o =<fold text=' listOfNotNull(' expand='false'> </fold>opt<fold text=')' expand='false'>.stream()</fold>;
        o = <fold text='listOfNotNull(' expand='false'>Optional.ofNullable(</fold>dataNull<fold text='' expand='false'>)</fold><fold text='?.' expand='false'>.map(</fold><fold text='data' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text=')' expand='false'>.stream()</fold>;
        o = Stream.of(opt).flatMap(it -><fold text=' listOfNotNull(' expand='false'> </fold>it<fold text='?.' expand='false'>.map(</fold><fold text='data' expand='false'>Data::getData</fold><fold text='' expand='false'>)</fold><fold text=')' expand='false'>.stream()</fold>);
        o = opt.map(Data::<fold text='data' expand='false'>getData</fold>).map(Data::<fold text='string' expand='false'>getString</fold>).isPresent();
        o = opt.map(Data::<fold text='data' expand='false'>getData</fold>).isEmpty();
        opt.map(Data::<fold text='data' expand='false'>getData</fold>).ifPresent(System.out::println);
        o = opt.map(Data::<fold text='data' expand='false'>getData</fold>).filter(Data::isOk);
    }</fold>

    private Data orElseGetReturn()<fold text=' { ' expand='false'> {
        </fold>return null;<fold text=' }' expand='false'>
    }</fold>

    private Optional<Data> ofNullable(Data data)<fold text=' { ' expand='false'> {
        </fold>return Optional.empty();<fold text=' }' expand='false'>
    }</fold>

    private Stream<Data> streamOf(Optional<Data> opt)<fold text=' { ' expand='false'> {
        </fold>return <fold text='listOfNotNull(opt' expand='false'>opt</fold><fold text=')' expand='false'>.stream()</fold>;<fold text=' }' expand='false'>
    }</fold>

    private static Data getOutsideData(Data data)<fold text=' { ' expand='false'> {
        </fold>return null;<fold text=' }' expand='false'>
    }</fold>

    private static Data fallbackData()<fold text=' { ' expand='false'> {
        </fold>return null;<fold text=' }' expand='false'>
    }</fold>

    static class Data <fold text='{...}' expand='true'>{
        Data data;
        boolean ok;

        String string;

        public Data(Data data)<fold text=' { ' expand='false'> {
            </fold>this.data = data;<fold text=' }' expand='false'>
        }</fold>

        public Data getData()<fold text=' { ' expand='false'> {
                </fold>return data;<fold text=' }' expand='false'>
        }</fold>

        public boolean isOk()<fold text=' { ' expand='false'> {
                </fold>return ok;<fold text=' }' expand='false'>
        }</fold>

        public void setData(Data data)<fold text=' { ' expand='false'> {
                </fold>this.data = data;<fold text=' }' expand='false'>
        }</fold>

        public void setOk(boolean ok)<fold text=' { ' expand='false'> {
                </fold>this.ok = ok;<fold text=' }' expand='false'>
        }</fold>

        public String getString()<fold text=' { ' expand='false'> {
                </fold>return string;<fold text=' }' expand='false'>
        }</fold>

        public void setString(String string)<fold text=' { ' expand='false'> {
                </fold>this.string = string;<fold text=' }' expand='false'>
        }</fold>

        public Data getDataMethod(Data data)<fold text=' { ' expand='false'> {
                </fold>return data;<fold text=' }' expand='false'>
        }</fold>
    }</fold>
}
