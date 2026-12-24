package model;

public abstract class Delivery {
    private String name;

    public Delivery(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract int calcFee(int amount);
}
