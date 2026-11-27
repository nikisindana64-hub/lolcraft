package dev.lolcraft.event;

import dev.lolcraft.LolCraft;
import dev.lolcraft.registry.ModEntities;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@EventBusSubscriber(modid = LolCraft.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class CommonSetup {
    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.JOKE_MERCHANT.get(),
                Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5D).build());
    }
}
