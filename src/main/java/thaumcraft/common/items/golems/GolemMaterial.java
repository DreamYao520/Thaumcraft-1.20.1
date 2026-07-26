package thaumcraft.common.items.golems;

public enum GolemMaterial {
    STRAW(10, 1, 0, 0, 0.38D, false),
    WOOD(20, 4, 1, 6, 0.35D, false),
    TALLOW(20, 8, 2, 9, 0.33D, false),
    CLAY(25, 8, 2, 9, 0.33D, true),
    FLESH(15, 4, 1, 6, 0.35D, false),
    STONE(30, 16, 3, 12, 0.32D, true),
    IRON(35, 32, 4, 15, 0.31D, true),
    THAUMIUM(40, 32, 4, 15, 0.32D, true);

    private final int health;
    private final int carry;
    private final int strength;
    private final int armor;
    private final double speed;
    private final boolean fireResistant;

    GolemMaterial(int health, int carry, int strength, int armor,
            double speed, boolean fireResistant) {
        this.health = health;
        this.carry = carry;
        this.strength = strength;
        this.armor = armor;
        this.speed = speed;
        this.fireResistant = fireResistant;
    }

    public int health() { return health; }
    public int carry() { return carry; }
    public int strength() { return strength; }
    public int armor() { return armor; }
    public double speed() { return speed; }
    public boolean fireResistant() { return fireResistant; }
    public String path() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
    public static GolemMaterial byId(int id) {
        return values()[Math.floorMod(id, values().length)];
    }
}
