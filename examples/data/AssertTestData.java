package data;

public class AssertTestData {
    public static void main(String[] args) {
        if (args.length == 0) {
            throw new IllegalArgumentException();
        }
        if (args.length == 1) {
            throw new IllegalArgumentException("...");
        }
        if (args.length == 2)
            throw new IllegalArgumentException("...");
        if (args.length < 3) {
            throw new IllegalStateException("negative quantity");
        }
    }

    static void checkOrder(java.math.BigDecimal amount, java.math.BigDecimal fee) {
        if (amount.compareTo(fee) <= 0) {
            throw new IllegalArgumentException("amount must exceed the fee");
        }
        if (amount.compareTo(fee) < 0) {
            throw new IllegalArgumentException("amount must cover the fee");
        }
        if (amount.compareTo(fee) == 0) {
            throw new IllegalArgumentException("amount must differ from the fee");
        }
    }
}
