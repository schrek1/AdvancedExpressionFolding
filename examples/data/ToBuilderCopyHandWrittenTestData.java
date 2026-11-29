package data;

public class ToBuilderCopyHandWrittenTestData {

    public Order ship(Order order, Shipping shipping) {
        order = order.toBuilder()
            .setShippingInfoBuilder(shipping.toBuilder()
                .setShippedAt(now())
            )
            .setTotalAmount(shipping.getOfferedTotal())
            .setFee(shipping.getOfferedFee())
            // keep the fee for later refunds
            .setFeeRefundable(true)
            .build();
        return order;
    }

    public Order shipWithoutNesting(Order order, Shipping shipping) {
        return order.toBuilder()
            .setTotalAmount(shipping.getOfferedTotal())
            .setFee(shipping.getOfferedFee())
            .build();
    }

    private long now() {
        return 1L;
    }

    static class Shipping {
        private final long shippedAt;
        private final long offeredTotal;
        private final long offeredFee;

        Shipping(long shippedAt, long offeredTotal, long offeredFee) {
            this.shippedAt = shippedAt;
            this.offeredTotal = offeredTotal;
            this.offeredFee = offeredFee;
        }

        public long getOfferedTotal() {
            return offeredTotal;
        }

        public long getOfferedFee() {
            return offeredFee;
        }

        /** Builder with the same data as this instance. */
        public Builder toBuilder() {
            return new Builder().setShippedAt(shippedAt);
        }

        static class Builder {
            private long shippedAt;

            public Builder setShippedAt(long shippedAt) {
                this.shippedAt = shippedAt;
                return this;
            }

            public Shipping build() {
                return new Shipping(shippedAt, 0, 0);
            }
        }
    }

    static class Order {
        private final Shipping shippingInfo;
        private final long totalAmount;
        private final long fee;
        private final boolean feeRefundable;

        Order(Shipping shippingInfo, long totalAmount, long fee, boolean feeRefundable) {
            this.shippingInfo = shippingInfo;
            this.totalAmount = totalAmount;
            this.fee = fee;
            this.feeRefundable = feeRefundable;
        }

        /** Builder with the same data as this instance. */
        public Builder toBuilder() {
            return new Builder().setShippingInfoBuilder(shippingInfo.toBuilder())
                .setTotalAmount(totalAmount)
                .setFee(fee)
                .setFeeRefundable(feeRefundable);
        }

        static class Builder {
            private Shipping.Builder shippingInfoBuilder;
            private long totalAmount;
            private long fee;
            private boolean feeRefundable;

            public Builder setShippingInfoBuilder(Shipping.Builder shippingInfoBuilder) {
                this.shippingInfoBuilder = shippingInfoBuilder;
                return this;
            }

            public Builder setTotalAmount(long totalAmount) {
                this.totalAmount = totalAmount;
                return this;
            }

            public Builder setFee(long fee) {
                this.fee = fee;
                return this;
            }

            public Builder setFeeRefundable(boolean feeRefundable) {
                this.feeRefundable = feeRefundable;
                return this;
            }

            public Order build() {
                return new Order(shippingInfoBuilder.build(), totalAmount, fee, feeRefundable);
            }
        }
    }
}
