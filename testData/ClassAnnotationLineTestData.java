package data;

import java.util.logging.Logger;

<fold text='/** Base converter. */' expand='true'>/** Base converter. */</fold>
abstract class BaseConverter <fold text='{...}' expand='true'>{<fold text='' expand='false'>
    </fold><fold text='' expand='false'>private static final Logger log = Logger.getLogger("BaseConverter");</fold>

    abstract String convert(String value);
}</fold>

public class ClassAnnotationLineTestData <fold text='{...}' expand='true'>{

    <fold text='/** Talks to one endpoint. */' expand='true'>/** Talks to one endpoint. */</fold>
    private static final class Gateway <fold text='{...}' expand='true'>{
        private final String endpoint;<fold text='' expand='false'>

        </fold><fold text='' expand='false'>private Gateway(String endpoint)<fold text=' { ' expand='false'> {
            </fold>this.endpoint = endpoint;<fold text=' }' expand='false'>
        }</fold></fold>

        String describe()<fold text=' { ' expand='false'> {
            </fold>return "gateway " + endpoint;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    @Deprecated
    public static class Invoice <fold text='{...}' expand='true'>{<fold text='' expand='false'>
        </fold><fold text='' expand='false'>private static final Logger log = Logger.getLogger("Invoice");</fold>

        private final String id;
        private final int amount;<fold text='' expand='false'>

        </fold><fold text='' expand='false'>public Invoice(String id, int amount) <fold text='{...}' expand='true'>{
            this.id = id;
            this.amount = amount;
        }</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public String getId()<fold text=' { ' expand='false'> {
            </fold>return id;<fold text=' }' expand='false'>
        }</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public int getAmount()<fold text=' { ' expand='false'> {
            </fold>return amount;<fold text=' }' expand='false'>
        }</fold></fold>
    }</fold>

    static<fold text=' ' expand='true'> </fold>class Shape <fold text='{...}' expand='true'>{
        private String name;

        static class Builder <fold text='{...}' expand='true'>{
            private String name;

            Builder name(String name) <fold text='{...}' expand='true'>{
                this.name = name;
                return this;
            }</fold>
        }</fold>
    }</fold>

    static class Order <fold text='{...}' expand='true'>{
       <fold text=' @Getter ' expand='false'> </fold>private String id;
        private String note;<fold text='' expand='false'>

        </fold><fold text='' expand='false'>public String getId()<fold text=' { ' expand='false'> {
            </fold>return id;<fold text=' }' expand='false'>
        }</fold></fold>
    }</fold>
}</fold>
