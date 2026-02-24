package kr.pyke.damageskins.client.tooltip;

import kr.pyke.damageskins.data.DamageSkinData;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record DamageSkinTooltipData(DamageSkinData damageSkinData) implements TooltipComponent { }
