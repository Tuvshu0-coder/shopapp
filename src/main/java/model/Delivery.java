// Delivery = a delivery method (Lesson 15). THE main OOP example of this project.
//
// ABSTRACT CLASS:
//   "abstract" means you can NOT write new Delivery("x"). It is only a common "parent"
//   that says: every delivery method HAS a name and CAN calculate a fee.
//   HOW the fee is calculated is left to the child classes (StandardDelivery, ExpressDelivery).
//
// POLYMORPHISM (in OrderServlet):
//   Delivery delivery = findDelivery("Express");   // the real object is an ExpressDelivery
//   int fee = delivery.calcFee(amount);            // Java runs ExpressDelivery's calcFee
//   The Servlet does not need "if Standard ... else if Express ..." - each class knows its
//   own rule. To add a new method (e.g. "Pickup"), you add one new class; the Servlet stays
//   the same except for the list in makeDeliveryList().
package model;

public abstract class Delivery {
    private String name; // "Standard" or "Express"

    // Child classes call this with super("Standard") / super("Express").
    public Delivery(String name) {
        this.name = name;
    }

    // Normal method: the same for every child class.
    public String getName() {
        return name;
    }

    // Abstract method: no body here. Every child class MUST write it (with @Override).
    // amount = price x quantity. Returns the delivery fee.
    public abstract int calcFee(int amount);
}
