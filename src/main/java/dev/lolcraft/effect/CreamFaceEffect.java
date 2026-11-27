package dev.lolcraft.effect;

import dev.lolcraft.LolCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Торт на лице. Сам по себе эффект тихий: он лишь замедляет цель, потому что ничего не видно.
 * Вся красота (крем на лице моба, крем на экране игрока) рисуется на клиенте по наличию эффекта.
 */
public class CreamFaceEffect extends MobEffect {
    public CreamFaceEffect() {
        super(MobEffectCategory.HARMFUL, 0xFFF1D6);
        addAttributeModifier(Attributes.MOVEMENT_SPEED,
                ResourceLocation.fromNamespaceAndPath(LolCraft.MOD_ID, "cream_face_slow"),
                -0.15D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
