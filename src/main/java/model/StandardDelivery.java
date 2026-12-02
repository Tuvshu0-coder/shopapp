// StandardDelivery: normal delivery. INHERITANCE: "extends Delivery" = it IS a Delivery,
// so it gets getName() for free and only has to write its own calcFee.
// Rule (F-07): fee 5000, but FREE if the amount is 50000 or more.
package model;

public class StandardDelivery extends Delivery {

    public StandardDelivery() {
        super("Standard"); // call the parent constructor -> name = "Standard"
    }

    @Override // "this replaces the parent's abstract calcFee" (compiler checks the spelling)
    public int calcFee(int amount) {
        if (amount >= 50000) {
            return 0;
        }
        return 5000;
    }
}
