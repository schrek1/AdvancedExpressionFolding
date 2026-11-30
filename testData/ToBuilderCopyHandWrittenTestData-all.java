package data;

public class ToBuilderCopyHandWrittenTestData {

    public Order ship(Order order, Shipping shipping) <fold text='{...}' expand='true'>{
        order = order.<fold text='copy(' expand='false'>toBuilder()</fold>
            <fold text='s' expand='false'>.setS</fold>hippingInfoBuilder<fold text=' = ' expand='false'>(</fold>shipping.toBuilder<fold text='(s' expand='false'>()
                .setS</fold>hippedAt<fold text=' = ' expand='false'>(</fold>now())<fold text=',' expand='false'>
            )</fold>
            <fold text='t' expand='false'>.setT</fold>otalAmount<fold text=' = ' expand='false'>(</fold>shipping.<fold text='o' expand='false'>getO</fold>fferedTotal<fold text='' expand='false'>()</fold><fold text=',' expand='false'>)</fold>
            <fold text='f' expand='false'>.setF</fold>ee<fold text=' = ' expand='false'>(</fold>shipping.<fold text='o' expand='false'>getO</fold>fferedFee<fold text='' expand='false'>()</fold><fold text=',' expand='false'>)</fold>
            // keep the fee for later refunds
            <fold text='f' expand='false'>.setF</fold>eeRefundable<fold text=' = ' expand='false'>(</fold>true<fold text='' expand='false'>)</fold>
        <fold text='' expand='false'>    .build(</fold>)<fold text='' expand='false'>;</fold>
        return order;
    }</fold>

    public Order shipWithoutNesting(Order order, Shipping shipping) <fold text='{...}' expand='true'>{
        return order.<fold text='copy(' expand='false'>toBuilder()</fold>
            <fold text='t' expand='false'>.setT</fold>otalAmount<fold text=' = ' expand='false'>(</fold>shipping.<fold text='o' expand='false'>getO</fold>fferedTotal<fold text='' expand='false'>()</fold><fold text=',' expand='false'>)</fold>
            <fold text='f' expand='false'>.setF</fold>ee<fold text=' = ' expand='false'>(</fold>shipping.<fold text='o' expand='false'>getO</fold>fferedFee<fold text='' expand='false'>()</fold><fold text='' expand='false'>)</fold>
        <fold text='' expand='false'>    .build(</fold>)<fold text='' expand='false'>;</fold>
    }</fold>

    private long now()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
        </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>1L<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
    </fold>}</fold>

   <fold text=' @HasBuilder(Builder) @RequiredArgsConstructor(default) ' expand='false'> </fold>static class Shipping <fold text='{...}' expand='true'>{
        private final long shippedAt;
       <fold text=' @Getter ' expand='false'> </fold>private final long offeredTotal;
       <fold text=' @Getter ' expand='false'> </fold>private final long offeredFee;<fold text='' expand='false'>

        </fold><fold text='' expand='false'>Shipping(long shippedAt, long offeredTotal, long offeredFee) <fold text='{...}' expand='true'>{
            this.shippedAt = <fold text='<<' expand='false'>shippedAt</fold>;
            this.offeredTotal = <fold text='<<' expand='false'>offeredTotal</fold>;
            this.offeredFee = <fold text='<<' expand='false'>offeredFee</fold>;
        }</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public long getOfferedTotal()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>offeredTotal<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold><fold text='' expand='false'>

        </fold><fold text='' expand='false'>public long getOfferedFee()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>offeredFee<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold>

        <fold text='/** Builder with the same data as this instance. */' expand='true'>/** Builder with the same data as this instance. */</fold>
        public Builder toBuilder()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='' expand='false'>new </fold>Builder().<fold text='s' expand='false'>setS</fold>hippedAt<fold text=' = ' expand='false'>(</fold>shippedAt<fold text='' expand='false'>)</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>

        static class Builder <fold text='{...}' expand='true'>{
            private long shippedAt;

            public Builder setShippedAt(long shippedAt) <fold text='{...}' expand='true'>{
                this.shippedAt = <fold text='<<' expand='false'>shippedAt</fold>;
                return this;
            }</fold>

            public Shipping build()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
                </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='' expand='false'>new </fold>Shipping(shippedAt, 0, 0)<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
            </fold>}</fold>
        }</fold>
    }</fold>

   <fold text=' @HasBuilder(Builder) @RequiredArgsConstructor(default) ' expand='false'> </fold>static class Order <fold text='{...}' expand='true'>{
        private final Shipping shippingInfo;
        private final long totalAmount;
        private final long fee;
        private final boolean feeRefundable;<fold text='' expand='false'>

        </fold><fold text='' expand='false'>Order(Shipping shippingInfo, long totalAmount, long fee, boolean feeRefundable) <fold text='{...}' expand='true'>{
            this.shippingInfo = <fold text='<<' expand='false'>shippingInfo</fold>;
            this.totalAmount = <fold text='<<' expand='false'>totalAmount</fold>;
            this.fee = <fold text='<<' expand='false'>fee</fold>;
            this.feeRefundable = <fold text='<<' expand='false'>feeRefundable</fold>;
        }</fold></fold>

        <fold text='/** Builder with the same data as this instance. */' expand='true'>/** Builder with the same data as this instance. */</fold>
        public Builder toBuilder() <fold text='{...}' expand='true'>{
            return <fold text='' expand='false'>new </fold>Builder().setShippingInfoBuilder(shippingInfo.toBuilder())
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
                this.shippingInfoBuilder = <fold text='<<' expand='false'>shippingInfoBuilder</fold>;
                return this;
            }</fold>

            public Builder setTotalAmount(long totalAmount) <fold text='{...}' expand='true'>{
                this.totalAmount = <fold text='<<' expand='false'>totalAmount</fold>;
                return this;
            }</fold>

            public Builder setFee(long fee) <fold text='{...}' expand='true'>{
                this.fee = <fold text='<<' expand='false'>fee</fold>;
                return this;
            }</fold>

            public Builder setFeeRefundable(boolean feeRefundable) <fold text='{...}' expand='true'>{
                this.feeRefundable = <fold text='<<' expand='false'>feeRefundable</fold>;
                return this;
            }</fold>

            public Order build()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
                </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='' expand='false'>new </fold>Order(shippingInfoBuilder.build(), totalAmount, fee, feeRefundable)<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
            </fold>}</fold>
        }</fold>
    }</fold>
}
