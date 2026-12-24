package model;

public class StandardDelivery extends Delivery {

    public StandardDelivery() {
        super("Standard");
    }

    @Override
    public int calcFee(int amount) {
        if (amount >= 50000) {
            return 0;
        }
        return 5000;
    }
}
