package kr.pyke.damageskins.data;

import net.minecraft.resources.ResourceLocation;

public record DamageSkinData(String skinID, String displayName, ResourceLocation texture, String creator) { }
