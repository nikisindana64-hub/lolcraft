package dev.lolcraft.effect;

import dev.lolcraft.LolCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Меняет размер существа через атрибут scale. Модель, хитбокс и камера подстраиваются сами. */
public class ScaleEffect extends MobEffect {
    public ScaleEffect(MobEffectCategory category, int color, String name, double scale, double stepHeight) {
        super(category, color);
        addAttributeModifier(Attributes.SCALE,
                ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, name + "_scale"),
                scale, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if (stepHeight != 0.0D) {
            addAttributeModifier(Attributes.STEP_HEIGHT,
                    ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, name + "_step"),
                    stepHeight, AttributeModifier.Operation.ADD_VALUE);
        }
    }
}
