package data;

public class SetterApplyBlockTestData {

    public void folded(String baseUrl, int timeout, Client source) {
        var client = new Client(baseUrl);
        client.setTimeout(timeout);
        client.setRetries(3);

        Client single = new Client("https://example.org");
        single.setRetries(5);

        var copy = new Client(source.getName());
        copy.setTimeout(source.getTimeout() + 1);
        System.out.println(copy);

        var partial = new Client(baseUrl);
        partial.setRetries(1);
        partial.setTimeout(partial.getTimeout() + 1);

        var renamed = new Client(baseUrl);
        renamed.setRetries(1);
        renamed.setRetries(2);
    }

    public void readsOwnProperty(String baseUrl) {
        var counted = new Client(baseUrl);
        counted.setRetries(counted.getRetries() + 1);

        var ended = new Client(baseUrl);
        ended.setRetries(ended.hashCode());
        ended.setTimeout(5);
    }

    public void notFolded(String baseUrl, Client source) {
        var commented = new Client(baseUrl);
        // a comment keeps the setters as they are
        commented.setRetries(1);

        var other = new Client(baseUrl);
        source.setRetries(2);

        var anonymous = new Client(baseUrl) {
        };
        anonymous.setRetries(3);

        var noSetters = new Client(baseUrl);
        System.out.println(noSetters);

        var noArguments = new Client();
        noArguments.setRetries(4);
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
