package data;

public class AssertTestData {
    public static void main(String[] args) {
        assert args.length != 0;
        assert args.length != 1 : "...";
        assert args.length != 2 : "...";
        assert args.length >= 3 : "negative quantity";
    }

    static void checkOrder(java.math.BigDecimal amount, java.math.BigDecimal fee) {
        assert amount > fee : "amount must exceed the fee";
        assert amount ≥ fee : "amount must cover the fee";
        assert amount ≢ fee : "amount must differ from the fee";
    }
}
