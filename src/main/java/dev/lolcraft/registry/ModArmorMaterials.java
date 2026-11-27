package dev.lolcraft.registry;

import dev.lolcraft.LolCraft;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

public class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, LolCraft.MOD_ID);

    /**
     * Материал клоунского набора: ноль защиты и пустой список слоёв, поэтому ванильный рендер брони
     * ничего не рисует. Нос и парик рисует наш собственный слой ClownGearLayer.
     */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CLOWN = MATERIALS.register("clown",
            () -> new ArmorMaterial(
                    Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), map -> {
                        for (ArmorItem.Type type : ArmorItem.Type.values()) {
                            map.put(type, 0);
                        }
                    }),
                    0, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.EMPTY, List.of(), 0.0F, 0.0F));
}
