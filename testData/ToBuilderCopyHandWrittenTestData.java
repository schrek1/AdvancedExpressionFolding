package data;

public class ToBuilderCopyHandWrittenTestData {

    public Order ship(Order order, Shipping shipping) <fold text='{...}' expand='true'>{
        order = order.<fold text='copy(' expand='false'>toBuilder()</fold>
            <fold text='s' expand='false'>.setS</fold>hippingInfoBuilder<fold text=' = ' expand='false'>(</fold>shipping.toBuilder<fold text='(s' expand='false'>()
                .setS</fold>hippedAt<fold text=' = ' expand='false'>(</fold>now())<fold text=',' expand='false'>
            )</fold>
            <fold text='t' expand='false'>.setT</fold>otalAmount<fold text=' = ' expand='false'>(</fold>shipping.getOfferedTotal()<fold text=',' expand='false'>)</fold>
            <fold text='f' expand='false'>.setF</fold>ee<fold text=' = ' expand='false'>(</fold>shipping.getOfferedFee()<fold text=',' expand='false'>)</fold>
            // keep the fee for later refunds
            <fold text='f' expand='false'>.setF</fold>eeRefundable<fold text=' = ' expand='false'>(</fold>true<fold text='' expand='false'>)</fold>
        <fold text='' expand='false'>    .build(</fold>)<fold text='' expand='false'>;</fold>
        return order;
    }</fold>

    public Order shipWithoutNesting(Order order, Shipping shipping) <fold text='{...}' expand='true'>{
        return order.<fold text='copy(' expand='false'>toBuilder()</fold>
            <fold text='t' expand='false'>.setT</fold>otalAmount<fold text=' = ' expand='false'>(</fold>shipping.getOfferedTotal()<fold text=',' expand='false'>)</fold>
            <fold text='f' expand='false'>.setF</fold>ee<fold text=' = ' expand='false'>(</fold>shipping.getOfferedFee()<fold text='' expand='false'>)</fold>
        <fold text='' expand='false'>    .build(</fold>)<fold text='' expand='false'>;</fold>
    }</fold>

    private long now()<fold text=' { ' expand='false'> {
        </fold>return 1L;<fold text=' }' expand='false'>
    }</fold>

    static class Shipping <fold text='{...}' expand='true'>{
        private final long shippedAt;
        private final long offeredTotal;
        private final long offeredFee;

        Shipping(long shippedAt, long offeredTotal, long offeredFee) <fold text='{...}' expand='true'>{
            this.shippedAt = shippedAt;
            this.offeredTotal = offeredTotal;
            this.offeredFee = offeredFee;
        }</fold>

        public long getOfferedTotal()<fold text=' { ' expand='false'> {
            </fold>return offeredTotal;<fold text=' }' expand='false'>
        }</fold>

        public long getOfferedFee()<fold text=' { ' expand='false'> {
            </fold>return offeredFee;<fold text=' }' expand='false'>
        }</fold>

        <fold text='/** Builder with the same data as this instance. */' expand='true'>/** Builder with the same data as this instance. */</fold>
        public Builder toBuilder()<fold text=' { ' expand='false'> {
            </fold>return new Builder().setShippedAt(shippedAt);<fold text=' }' expand='false'>
        }</fold>

        static class Builder <fold text='{...}' expand='true'>{
            private long shippedAt;

            public Builder setShippedAt(long shippedAt) <fold text='{...}' expand='true'>{
                this.shippedAt = shippedAt;
                return this;
            }</fold>

            public Shipping build()<fold text=' { ' expand='false'> {
                </fold>return new Shipping(shippedAt, 0, 0);<fold text=' }' expand='false'>
            }</fold>
        }</fold>
    }</fold>

    static class Order <fold text='{...}' expand='true'>{
        private final Shipping shippingInfo;
        private final long totalAmount;
        private final long fee;
        private final boolean feeRefundable;

        Order(Shipping shippingInfo, long totalAmount, long fee, boolean feeRefundable) <fold text='{...}' expand='true'>{
            this.shippingInfo = shippingInfo;
            this.totalAmount = totalAmount;
            this.fee = fee;
            this.feeRefundable = feeRefundable;
        }</fold>

        <fold text='/** Builder with the same data as this instance. */' expand='true'>/** Builder with the same data as this instance. */</fold>
        public Builder toBuilder() <fold text='{...}' expand='true'>{
            return new Builder().setShippingInfoBuilder(shippingInfo.toBuilder())
                .setTotalAmount(totalAmount)
                .setFee(fee)
                .setFeeRefundable(feeRefundable);
        }</fold>

        static class Builder <fold text='{...}' expand='true'>{
            private Shipping.Builder shippingInfoBuilder;
            private long totalAmount;
            private long fee;
            private boolean feeRefundable;

            public Builder setShippingInfoBuilder(Shipping.Builder shippingInfoBuilder) <fold text='{...}' expand='true'>{
                this.shippingInfoBuilder = shippingInfoBuilder;
                return this;
            }</fold>

            public Builder setTotalAmount(long totalAmount) <fold text='{...}' expand='true'>{
                this.totalAmount = totalAmount;
                return this;
            }</fold>

            public Builder setFee(long fee) <fold text='{...}' expand='true'>{
                this.fee = fee;
                return this;
            }</fold>

            public Builder setFeeRefundable(boolean feeRefundable) <fold text='{...}' expand='true'>{
                this.feeRefundable = feeRefundable;
                return this;
            }</fold>

            public Order build()<fold text=' { ' expand='false'> {
                </fold>return new Order(shippingInfoBuilder.build(), totalAmount, fee, feeRefundable);<fold text=' }' expand='false'>
            }</fold>
        }</fold>
    }</fold>
}
