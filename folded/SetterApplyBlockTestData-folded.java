package data;

public class SetterApplyBlockTestData {

    public void folded(String baseUrl, int timeout, Client source) {
        val client = Client(baseUrl).apply {
        this.timeout = timeout
        retries = 3

        val single = Client("https://example.org").apply {
        retries = 5

        val copy = Client(source.name).apply {
        this.timeout = source.timeout + 1
        System.out.println(copy);

        val partial = Client(baseUrl).apply {
        retries = 1
        this.timeout = this.timeout + 1

        val renamed = Client(baseUrl).apply {
        retries = 1
        retries = 2
    }

    public void readsOwnProperty(String baseUrl) {
        val counted = Client(baseUrl).apply {
        retries = retries + 1

        val ended = new Client(baseUrl);
        ended.retries = ended.hashCode();
        ended.timeout = 5;
    }

    public void notFolded(String baseUrl, Client source) {
        val commented = new Client(baseUrl);
        // a comment keeps the setters as they are
        commented.retries = 1;

        val other = new Client(baseUrl);
        source.retries = 2;

        val anonymous = new Client(baseUrl) {
        };
        anonymous.retries = 3;

        val noSetters = new Client(baseUrl);
        System.out.println(noSetters);

        val noArguments = new Client();
        noArguments.retries = 4;
    }

    static class Client {
        private String name;
        private int timeout;
        private int retries;

        Client() {
        }

        Client(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public int getTimeout() {
            return timeout;
        }

        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }

        public int getRetries() {
            return retries;
        }

        public void setRetries(int retries) {
            this.retries = retries;
        }
    }
}
