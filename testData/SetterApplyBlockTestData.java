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
        System.out.println(copy);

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

        <fold text='val' expand='false'>var</fold> ended = new Client(baseUrl);
        ended.<fold text='r' expand='false'>setR</fold>etries<fold text=' = ' expand='false'>(</fold>ended.hashCode()<fold text='' expand='false'>)</fold>;
        ended.<fold text='t' expand='false'>setT</fold>imeout<fold text=' = ' expand='false'>(</fold>5<fold text='' expand='false'>)</fold>;
    }</fold>

    public void notFolded(String baseUrl, Client source) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>var</fold> commented = new Client(baseUrl);
        // a comment keeps the setters as they are
        commented.<fold text='r' expand='false'>setR</fold>etries<fold text=' = ' expand='false'>(</fold>1<fold text='' expand='false'>)</fold>;

        <fold text='val' expand='false'>var</fold> other = new Client(baseUrl);
        source.<fold text='r' expand='false'>setR</fold>etries<fold text=' = ' expand='false'>(</fold>2<fold text='' expand='false'>)</fold>;

        <fold text='val' expand='false'>var</fold> anonymous = new Client(baseUrl) <fold text='{...}' expand='true'>{
        }</fold>;
        anonymous.<fold text='r' expand='false'>setR</fold>etries<fold text=' = ' expand='false'>(</fold>3<fold text='' expand='false'>)</fold>;

        <fold text='val' expand='false'>var</fold> noSetters = new Client(baseUrl);
        System.out.println(noSetters);

        <fold text='val' expand='false'>var</fold> noArguments = new Client();
        noArguments.<fold text='r' expand='false'>setR</fold>etries<fold text=' = ' expand='false'>(</fold>4<fold text='' expand='false'>)</fold>;
    }</fold>

    static class Client <fold text='{...}' expand='true'>{
        private String name;
        private int timeout;
        private int retries;

        Client() <fold text='{}' expand='true'>{
        }</fold>

        Client(String name)<fold text=' { ' expand='false'> {
            </fold>this.name = name;<fold text=' }' expand='false'>
        }</fold>

        public String getName()<fold text=' { ' expand='false'> {
            </fold>return name;<fold text=' }' expand='false'>
        }</fold>

        public int getTimeout()<fold text=' { ' expand='false'> {
            </fold>return timeout;<fold text=' }' expand='false'>
        }</fold>

        public void setTimeout(int timeout)<fold text=' { ' expand='false'> {
            </fold>this.timeout = timeout;<fold text=' }' expand='false'>
        }</fold>

        public int getRetries()<fold text=' { ' expand='false'> {
            </fold>return retries;<fold text=' }' expand='false'>
        }</fold>

        public void setRetries(int retries)<fold text=' { ' expand='false'> {
            </fold>this.retries = retries;<fold text=' }' expand='false'>
        }</fold>
    }</fold>
}
