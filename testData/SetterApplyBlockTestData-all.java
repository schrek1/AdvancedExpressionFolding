package data;

public class SetterApplyBlockTestData {

    public void folded(String baseUrl, int timeout, Client source) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>var</fold> client = <fold text='' expand='false'>new </fold>Client(baseUrl)<fold text='.apply {' expand='false'>;</fold>
        <fold text='this.t' expand='false'>client.setT</fold>imeout<fold text=' = ' expand='false'>(</fold>timeout<fold text='' expand='false'>);</fold>
        <fold text='r' expand='false'>client.setR</fold>etries<fold text=' = ' expand='false'>(</fold>3<fold text='' expand='false'>);</fold>

        <fold text='val' expand='false'>Client</fold> single = <fold text='' expand='false'>new </fold>Client("https://example.org")<fold text='.apply {' expand='false'>;</fold>
        <fold text='r' expand='false'>single.setR</fold>etries<fold text=' = ' expand='false'>(</fold>5<fold text='' expand='false'>);</fold>

        <fold text='val' expand='false'>var</fold> copy = <fold text='' expand='false'>new </fold>Client(source.<fold text='n' expand='false'>getN</fold>ame<fold text='' expand='false'>()</fold>)<fold text='.apply {' expand='false'>;</fold>
        <fold text='this.t' expand='false'>copy.setT</fold>imeout<fold text=' = ' expand='false'>(</fold>source.<fold text='t' expand='false'>getT</fold>imeout<fold text='' expand='false'>()</fold> + 1<fold text='' expand='false'>);</fold>
        <fold text='' expand='false'>System.out.</fold>println(copy);

        <fold text='val' expand='false'>var</fold> partial = <fold text='' expand='false'>new </fold>Client(baseUrl)<fold text='.apply {' expand='false'>;</fold>
        <fold text='r' expand='false'>partial.setR</fold>etries<fold text=' = ' expand='false'>(</fold>1<fold text='' expand='false'>);</fold>
        <fold text='this.t' expand='false'>partial.setT</fold>imeout<fold text=' = ' expand='false'>(</fold><fold text='this.t' expand='false'>partial.getT</fold>imeout<fold text='' expand='false'>()</fold> + 1<fold text='' expand='false'>);</fold>

        <fold text='val' expand='false'>var</fold> renamed = <fold text='' expand='false'>new </fold>Client(baseUrl)<fold text='.apply {' expand='false'>;</fold>
        <fold text='r' expand='false'>renamed.setR</fold>etries<fold text=' = ' expand='false'>(</fold>1<fold text='' expand='false'>);</fold>
        <fold text='r' expand='false'>renamed.setR</fold>etries<fold text=' = ' expand='false'>(</fold>2<fold text='' expand='false'>);</fold>
    }</fold>

    public void readsOwnProperty(String baseUrl) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>var</fold> counted = <fold text='' expand='false'>new </fold>Client(baseUrl)<fold text='.apply {' expand='false'>;</fold>
        <fold text='r' expand='false'>counted.setR</fold>etries<fold text=' = ' expand='false'>(</fold><fold text='r' expand='false'>counted.getR</fold>etries<fold text='' expand='false'>()</fold> + 1<fold text='' expand='false'>);</fold>

        <fold text='val' expand='false'>var</fold> ended = <fold text='' expand='false'>new </fold>Client(baseUrl);
        ended.<fold text='r' expand='false'>setR</fold>etries<fold text=' = ' expand='false'>(</fold>ended.hashCode()<fold text='' expand='false'>)</fold>;
        ended.<fold text='t' expand='false'>setT</fold>imeout<fold text=' = ' expand='false'>(</fold>5<fold text='' expand='false'>)</fold>;
    }</fold>

    public void notFolded(String baseUrl, Client source) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>var</fold> commented = <fold text='' expand='false'>new </fold>Client(baseUrl);
        // a comment keeps the setters as they are
        commented.<fold text='r' expand='false'>setR</fold>etries<fold text=' = ' expand='false'>(</fold>1<fold text='' expand='false'>)</fold>;

        <fold text='val' expand='false'>var</fold> other = <fold text='' expand='false'>new </fold>Client(baseUrl);
        source.<fold text='r' expand='false'>setR</fold>etries<fold text=' = ' expand='false'>(</fold>2<fold text='' expand='false'>)</fold>;

        <fold text='val' expand='false'>var</fold> anonymous = new Client(baseUrl) <fold text='{...}' expand='true'>{
        }</fold>;
        anonymous.<fold text='r' expand='false'>setR</fold>etries<fold text=' = ' expand='false'>(</fold>3<fold text='' expand='false'>)</fold>;

        <fold text='val' expand='false'>var</fold> noSetters = <fold text='' expand='false'>new </fold>Client(baseUrl);
        <fold text='' expand='false'>System.out.</fold>println(noSetters);

        <fold text='val' expand='false'>var</fold> noArguments = <fold text='' expand='false'>new </fold>Client<fold text='(r' expand='false'>();
        noArguments.setR</fold>etries<fold text=' = ' expand='false'>(</fold>4);
    }</fold>

    <fold text='@NoArgsConstructor(default) @Getter s' expand='false'>s</fold>tatic class Client <fold text='{...}' expand='true'>{
        <fold text='@Constructor(default) p' expand='false'>p</fold>rivate String name;
        <fold text='@Setter p' expand='false'>p</fold>rivate int timeout;
        <fold text='@Setter p' expand='false'>p</fold>rivate int retries;<fold text='' expand='false'>

        </fold><fold text='' expand='false'>Client() <fold text='{}' expand='true'>{
        }</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>Client(String name)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold>this.name = <fold text='<<' expand='false'>name</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public String getName()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>name<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public int getTimeout()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>timeout<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public void setTimeout(int timeout)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold>this.timeout = <fold text='<<' expand='false'>timeout</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public int getRetries()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>retries<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public void setRetries(int retries)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold>this.retries = <fold text='<<' expand='false'>retries</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold>
    }</fold>
}
