package dev.lolcraft.registry;

import dev.lolcraft.LolCraft;
import dev.lolcraft.block.BananaPeelBlock;
import dev.lolcraft.block.PrankTntBlock;
import dev.lolcraft.block.WhoopeeCushionBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(LolCraft.MOD_ID);

    public static final DeferredBlock<BananaPeelBlock> BANANA_PEEL = BLOCKS.register("banana_peel",
            () -> new BananaPeelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .instabreak()
                    .noCollission()
                    .noOcclusion()
                    .sound(SoundType.SLIME_BLOCK)
                    .pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<WhoopeeCushionBlock> WHOOPEE_CUSHION = BLOCKS.register("whoopee_cushion",
            () -> new WhoopeeCushionBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(0.3F)
                    .noOcclusion()
                    .sound(SoundType.WOOL)
                    .pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<PrankTntBlock> PRANK_TNT = BLOCKS.register("prank_tnt",
            () -> new PrankTntBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PINK)
                    .instabreak()
                    .sound(SoundType.GRASS)));
}
