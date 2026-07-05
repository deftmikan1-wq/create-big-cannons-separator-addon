package com.example.cbcseparator;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlockEntity;
import rbasamoyai.createbigcannons.cannons.big_cannons.material.BigCannonMaterial;
import rbasamoyai.createbigcannons.crafting.casting.CannonCastShape;
import rbasamoyai.createbigcannons.index.CBCBigCannonMaterials;

public class SeparatorBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, CBCSeparatorAddon.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, CBCSeparatorAddon.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CBCSeparatorAddon.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CBCSeparatorAddon.MOD_ID);

    private static final List<DeferredHolder<Block, SeparatingCannonBlock>> SEPARATOR_BLOCKS = new ArrayList<>();
    private static final List<DeferredHolder<Item, BlockItem>> SEPARATOR_ITEMS = new ArrayList<>();

    public static final DeferredHolder<Block, SeparatingCannonBlock> LOG_CANNON_SEPARATOR =
        registerSeparator("log", CBCBigCannonMaterials.LOG, logProperties());
    public static final DeferredHolder<Block, SeparatingCannonBlock> WROUGHT_IRON_CANNON_SEPARATOR =
        registerSeparator("wrought_iron", CBCBigCannonMaterials.WROUGHT_IRON, standardProperties());
    public static final DeferredHolder<Block, SeparatingCannonBlock> CAST_IRON_CANNON_SEPARATOR =
        registerSeparator("cast_iron", CBCBigCannonMaterials.CAST_IRON, standardProperties());
    public static final DeferredHolder<Block, SeparatingCannonBlock> BRONZE_CANNON_SEPARATOR =
        registerSeparator("bronze", CBCBigCannonMaterials.BRONZE, standardProperties());
    public static final DeferredHolder<Block, SeparatingCannonBlock> STEEL_CANNON_SEPARATOR =
        registerSeparator("steel", CBCBigCannonMaterials.STEEL, strongProperties());
    public static final DeferredHolder<Block, SeparatingCannonBlock> NETHERSTEEL_CANNON_SEPARATOR =
        registerSeparator("nethersteel", CBCBigCannonMaterials.NETHERSTEEL, strongProperties());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BigCannonBlockEntity>> CANNON_SEPARATOR_BLOCK_ENTITY =
        BLOCK_ENTITY_TYPES.register("cannon_separator", () ->
            BlockEntityType.Builder.of(SeparatorBlocks::newSeparatorBlockEntity, separatorBlocks()).build(null));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SEPARATOR_TAB =
        CREATIVE_TABS.register("separators", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + CBCSeparatorAddon.MOD_ID + ".separators"))
            .icon(() -> new ItemStack(CAST_IRON_CANNON_SEPARATOR.get()))
            .withTabsBefore(CreateBigCannons.resource("base"))
            .displayItems((parameters, output) -> {
                for (DeferredHolder<Item, BlockItem> item : SEPARATOR_ITEMS) {
                    output.accept(item.get());
                }
            })
            .build());

    private SeparatorBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }

    private static DeferredHolder<Block, SeparatingCannonBlock> registerSeparator(String materialName, BigCannonMaterial material,
                                                                                 BlockBehaviour.Properties properties) {
        String id = materialName + "_cannon_separator";
        DeferredHolder<Block, SeparatingCannonBlock> block = BLOCKS.register(id,
            () -> new SeparatingCannonBlock(properties, material, CannonCastShape.MEDIUM));
        DeferredHolder<Item, BlockItem> item = ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
        SEPARATOR_BLOCKS.add(block);
        SEPARATOR_ITEMS.add(item);
        return block;
    }

    private static Block[] separatorBlocks() {
        return SEPARATOR_BLOCKS.stream().map(DeferredHolder::get).toArray(Block[]::new);
    }

    private static BigCannonBlockEntity newSeparatorBlockEntity(BlockPos pos, BlockState state) {
        return new BigCannonBlockEntity(CANNON_SEPARATOR_BLOCK_ENTITY.get(), pos, state);
    }

    private static BlockBehaviour.Properties standardProperties() {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(5.0f, 6.0f)
            .sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties strongProperties() {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(50.0f, 1200.0f)
            .sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties logProperties() {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.CRIMSON_STEM)
            .strength(2.0f)
            .sound(SoundType.WOOD);
    }
}
