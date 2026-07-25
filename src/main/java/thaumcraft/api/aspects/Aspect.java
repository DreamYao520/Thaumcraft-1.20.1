package thaumcraft.api.aspects;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;

/**
 * An immutable Thaumcraft aspect definition.
 *
 * <p>The legacy tag is the persistent identity. Display names are deliberately
 * represented by translation keys so this common API remains safe to load on a
 * dedicated server.</p>
 */
public final class Aspect {
    private static final Map<String, Aspect> REGISTRY = new LinkedHashMap<>();
    private static final Map<String, String> LEGACY_ALIASES = new LinkedHashMap<>();

    public static final Aspect AIR = primal("aer", 0xFFFF7E, "e", 1);
    public static final Aspect EARTH = primal("terra", 0x56C000, "2", 1);
    public static final Aspect FIRE = primal("ignis", 0xFF5A01, "c", 1);
    public static final Aspect WATER = primal("aqua", 0x3CD4FC, "3", 1);
    public static final Aspect ORDER = primal("ordo", 0xD5D4EC, "7", 1);
    public static final Aspect ENTROPY = primal("perditio", 0x404040, "8", 771);

    public static final Aspect VOID = compound("vacuos", 0x888888, AIR, ENTROPY, 771);
    public static final Aspect LIGHT = compound("lux", 0xFFF663, AIR, FIRE);
    public static final Aspect WEATHER = compound("tempestas", 0xFFFFFF, AIR, WATER);
    public static final Aspect MOTION = compound("motus", 0xCDCCF4, AIR, ORDER);
    public static final Aspect COLD = compound("gelum", 0xE1FFFF, FIRE, ENTROPY);
    public static final Aspect CRYSTAL = compound("vitreus", 0x80FFFF, EARTH, ORDER);
    public static final Aspect LIFE = compound("victus", 0xDE0005, WATER, EARTH);
    public static final Aspect POISON = compound("venenum", 0x89F000, WATER, ENTROPY);
    public static final Aspect ENERGY = compound("potentia", 0xC0FFFF, ORDER, FIRE);
    public static final Aspect EXCHANGE = compound("permutatio", 0x578357, ENTROPY, ORDER);
    public static final Aspect METAL = compound("metallum", 0xB5B5CD, EARTH, CRYSTAL);
    public static final Aspect DEATH = compound("mortuus", 0x887788, LIFE, ENTROPY);
    public static final Aspect FLIGHT = compound("volatus", 0xE7E7D7, AIR, MOTION);
    public static final Aspect DARKNESS = compound("tenebrae", 0x222222, VOID, LIGHT);
    public static final Aspect SOUL = compound("spiritus", 0xEBEBFB, LIFE, DEATH);
    public static final Aspect HEAL = compound("sano", 0xFF2F34, LIFE, ORDER);
    public static final Aspect TRAVEL = compound("iter", 0xE0585B, MOTION, EARTH);
    public static final Aspect ELDRITCH = compound("alienis", 0x805080, VOID, DARKNESS);
    public static final Aspect MAGIC = compound("praecantatio", 0x9700C0, VOID, ENERGY);
    public static final Aspect AURA = compound("auram", 0xFFC0FF, MAGIC, AIR);
    public static final Aspect TAINT = compound("vitium", 0x800080, MAGIC, ENTROPY);
    public static final Aspect FLUX = TAINT;
    public static final Aspect SLIME = compound("limus", 0x01F800, LIFE, WATER);
    public static final Aspect PLANT = compound("herba", 0x01AC00, LIFE, EARTH);
    public static final Aspect TREE = compound("arbor", 0x876531, AIR, PLANT);
    public static final Aspect BEAST = compound("bestia", 0x9F6409, MOTION, LIFE);
    public static final Aspect FLESH = compound("corpus", 0xEE478D, DEATH, BEAST);
    public static final Aspect UNDEAD = compound("exanimis", 0x3A4000, MOTION, DEATH);
    public static final Aspect MIND = compound("cognitio", 0xFFC2B3, FIRE, SOUL);
    public static final Aspect SENSES = compound("sensus", 0x0FD9FF, AIR, SOUL);
    public static final Aspect MAN = compound("humanus", 0xFFD7C0, BEAST, MIND);
    public static final Aspect CROP = compound("messis", 0xE1B371, PLANT, MAN);
    public static final Aspect MINE = compound("perfodio", 0xDCD2D8, MAN, EARTH);
    public static final Aspect TOOL = compound("instrumentum", 0x4040EE, MAN, ORDER);
    public static final Aspect HARVEST = compound("meto", 0xEEAD82, CROP, TOOL);
    public static final Aspect WEAPON = compound("telum", 0xC05050, TOOL, FIRE);
    public static final Aspect ARMOR = compound("tutamen", 0x00C0C0, TOOL, EARTH);
    public static final Aspect HUNGER = compound("fames", 0x9A0305, LIFE, VOID);
    public static final Aspect GREED = compound("lucrum", 0xE6BE44, MAN, HUNGER);
    public static final Aspect CRAFT = compound("fabrico", 0x809D80, MAN, TOOL);
    public static final Aspect CLOTH = compound("pannus", 0xEAEAC2, TOOL, BEAST);
    public static final Aspect MECHANISM = compound("machina", 0x8080A0, MOTION, TOOL);
    public static final Aspect TRAP = compound("vinculum", 0x9A8080, MOTION, ENTROPY);

    // TC6 names retained as source-compatible aliases for addons.
    public static final Aspect ALCHEMY = MAGIC;
    public static final Aspect AVERSION = WEAPON;
    public static final Aspect PROTECT = ARMOR;
    public static final Aspect DESIRE = GREED;

    static {
        LEGACY_ALIASES.put("alkimia", MAGIC.tag);
        LEGACY_ALIASES.put("aversio", WEAPON.tag);
        LEGACY_ALIASES.put("praemunio", ARMOR.tag);
        LEGACY_ALIASES.put("desiderium", GREED.tag);
    }

    private final String tag;
    private final int color;
    private final List<Aspect> components;
    private final ResourceLocation image;
    private final int blend;
    private final String chatColor;

    private Aspect(String tag, int color, List<Aspect> components, String chatColor, int blend) {
        this.tag = validateTag(tag);
        this.color = color & 0xFFFFFF;
        this.components = List.copyOf(components);
        this.image = ResourceLocation.fromNamespaceAndPath(
                "thaumcraft", "textures/aspects/" + this.tag + ".png");
        this.blend = blend;
        this.chatColor = Objects.requireNonNull(chatColor, "chatColor");

        Aspect previous = REGISTRY.putIfAbsent(this.tag, this);
        if (previous != null) {
            throw new IllegalStateException("Duplicate aspect tag: " + this.tag);
        }
    }

    private static Aspect primal(String tag, int color, String chatColor, int blend) {
        return new Aspect(tag, color, List.of(), chatColor, blend);
    }

    private static Aspect compound(String tag, int color, Aspect first, Aspect second) {
        return compound(tag, color, first, second, 1);
    }

    private static Aspect compound(String tag, int color, Aspect first, Aspect second, int blend) {
        return new Aspect(tag, color, List.of(
                Objects.requireNonNull(first, "first"),
                Objects.requireNonNull(second, "second")), "7", blend);
    }

    private static String validateTag(String tag) {
        String normalized = Objects.requireNonNull(tag, "tag").toLowerCase(Locale.ROOT);
        if (!normalized.equals(tag) || !normalized.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Invalid legacy aspect tag: " + tag);
        }
        return normalized;
    }

    public String getTag() {
        return tag;
    }

    public int getColor() {
        return color;
    }

    public Aspect[] getComponents() {
        return components.toArray(Aspect[]::new);
    }

    public List<Aspect> components() {
        return components;
    }

    public ResourceLocation getImage() {
        return image;
    }

    public int getBlend() {
        return blend;
    }

    public String getChatcolor() {
        return chatColor;
    }

    public String getTranslationKey() {
        return "tc.aspect." + tag;
    }

    public boolean isPrimal() {
        return components.isEmpty();
    }

    public static Aspect getAspect(String tag) {
        if (tag == null) {
            return null;
        }
        String normalized = tag.toLowerCase(Locale.ROOT);
        return REGISTRY.get(LEGACY_ALIASES.getOrDefault(normalized, normalized));
    }

    public static Map<String, Aspect> getAspects() {
        return Collections.unmodifiableMap(REGISTRY);
    }

    public static List<Aspect> values() {
        return List.copyOf(REGISTRY.values());
    }

    public static List<Aspect> getPrimalAspects() {
        return REGISTRY.values().stream().filter(Aspect::isPrimal).toList();
    }

    public static List<Aspect> getCompoundAspects() {
        return REGISTRY.values().stream().filter(aspect -> !aspect.isPrimal()).toList();
    }

    @Override
    public String toString() {
        return tag;
    }
}
