package gym.model;

/** A membership plan from the pricing page (name + price in EGP). */
public class Plan {
    public final String name;
    public final int price;

    public Plan(String name, int price) {
        this.name = name;
        this.price = price;
    }
}
