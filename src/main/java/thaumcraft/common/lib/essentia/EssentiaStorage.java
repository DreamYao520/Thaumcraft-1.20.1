package thaumcraft.common.lib.essentia;

import thaumcraft.api.aspects.Aspect;

public interface EssentiaStorage {
    Aspect essentiaType();
    int essentiaAmount();
    int essentiaCapacity();
    boolean insertEssentia(Aspect aspect, int amount);
    boolean extractEssentia(Aspect aspect, int amount);
}
