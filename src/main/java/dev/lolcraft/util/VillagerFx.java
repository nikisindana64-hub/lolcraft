package dev.lolcraft.util;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.Villager;

/** Villager#setUnhappy() приватный, поэтому повторяем его через публичный счётчик недовольства. */
public final class VillagerFx {
    private VillagerFx() {
    }

    public static void unhappy(Villager villager) {
        villager.setUnhappyCounter(40);   // житель мотает головой
        if (!villager.level().isClientSide) {
            villager.playSound(SoundEvents.VILLAGER_NO, villager.getSoundVolume(), villager.getVoicePitch());
        }
    }
}
