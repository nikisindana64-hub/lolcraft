package dev.lolcraft;

import dev.lolcraft.registry.ModArmorMaterials;
import dev.lolcraft.registry.ModBlocks;
import dev.lolcraft.registry.ModEffects;
import dev.lolcraft.registry.ModEntities;
import dev.lolcraft.registry.ModItems;
import dev.lolcraft.registry.ModTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(LolCraft.MOD_ID)
public class LolCraft {
    public static final String MOD_ID = "lolcraft";

    public LolCraft(IEventBus modEventBus, ModContainer container) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        ModArmorMaterials.MATERIALS.register(modEventBus);
        ModTabs.TABS.register(modEventBus);

        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }
}
