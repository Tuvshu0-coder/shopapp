package model;

public class ExpressDelivery extends Delivery {

    public ExpressDelivery() {
        super("Express");
    }

    @Override
    public int calcFee(int amount) {
        return 10000;
    }
}
