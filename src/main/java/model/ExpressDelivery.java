// ExpressDelivery: fast delivery. Also "extends Delivery".
// Rule (F-07): always 10000, whatever the amount.
package model;

public class ExpressDelivery extends Delivery {

    public ExpressDelivery() {
        super("Express"); // name = "Express"
    }

    @Override
    public int calcFee(int amount) {
        return 10000; // amount is not used, but the method must keep the same signature
    }
}
