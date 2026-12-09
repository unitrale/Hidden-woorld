package net.mcreator.hiddenworlds.init;

import java.util.List;
import java.util.function.Supplier;

import net.mcreator.hiddenworlds.HiddenWorlds;
import net.mcreator.hiddenworlds.block.PortalBlock;
import net.mcreator.hiddenworlds.block.SpawnMarkerBlock;
import net.mcreator.hiddenworlds.item.InfernoItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.mcreator.hiddenworlds.worldgen.CrystalConfig;
import net.mcreator.hiddenworlds.worldgen.CrystalFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HiddenWorlds.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HiddenWorlds.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HiddenWorlds.MODID);

    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, HiddenWorlds.MODID);
    public static final DeferredHolder<Feature<?>, CrystalFeature> CRYSTAL = FEATURES.register("crystal", CrystalFeature::new);

    private static final List<DeferredBlock<?>> TAB_BLOCKS = new java.util.ArrayList<>();

    // --- Spot blocks (light 11, hardness 10) ---
    private static Properties spots() {
        return Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.AMETHYST)
                .strength(10f, 10f).requiresCorrectToolForDrops().lightLevel(s -> 11);
    }
    // --- ra..bla family (hardness 1.5, resistance 10) ---
    private static Properties plain() {
        return Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.AMETHYST)
                .strength(1.5f, 10f).requiresCorrectToolForDrops();
    }
    // --- w?a family (glowing, light 15) ---
    private static Properties glowing() {
        return Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE)
                .strength(10f, 10f).lightLevel(s -> 15).emissiveRendering((s, g, p) -> true).hasPostProcess((s, g, p) -> true);
    }
    // --- marker blocks (invisible-ish, vanish after spawning) ---
    private static Properties marker(float hardness) {
        return Properties.of().sound(SoundType.STONE).strength(hardness, 3600000f).noCollission().noOcclusion()
                .isRedstoneConductor((s, g, p) -> false).dynamicShape();
    }

    private static DeferredBlock<Block> simple(String name, Properties p) {
        DeferredBlock<Block> b = BLOCKS.registerSimpleBlock(name, p);
        ITEMS.registerSimpleBlockItem(b);
        TAB_BLOCKS.add(b);
        return b;
    }

    public static void register(IEventBus bus) {
        for (String n : new String[] { "red_spots", "orange_spots", "yellow_spots", "green_spots", "blue_spots", "purple_spots",
                "white_spots", "white_red_spots", "white_orange_spots", "white_yellow_spots", "white_green_spots",
                "white_blue_spots", "white_purple_spots" })
            simple(n, spots());
        for (String n : new String[] { "ra", "oa", "ya", "ga", "ba", "wa", "bla" })
            simple(n, plain());
        for (String n : new String[] { "wra", "woa", "wya", "wga", "wba", "wpa", "wwa" })
            simple(n, glowing());

        DeferredBlock<Block> portal = BLOCKS.register("portal", () -> new PortalBlock(
                Properties.of().sound(SoundType.STONE).strength(-1f, 3600000f).noCollission().noOcclusion()
                        .isRedstoneConductor((s, g, p) -> false).dynamicShape()));
        ITEMS.registerSimpleBlockItem(portal);

        marker("dn", "minecraft:cow", -1f);
        marker("gr", "bookofdragons:gronckle", 10f);
        marker("hz", "bookofdragons:hiddeous_zippleback", 10f);
        marker("mn", "bookofdragons:monstrousnightmare", 10f);
        marker("sk", "bookofdragons:skrill", 10f);
        marker("wd", "bookofdragons:whispering_death", 10f);

        DeferredItem<Item> inferno = ITEMS.register("inferno",
                () -> new InfernoItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

        Supplier<CreativeModeTab> tab = () -> CreativeModeTab.builder()
                .title(Component.translatable("item_group.hiddenworlds.hidden_worlds"))
                .icon(() -> inferno.get().getDefaultInstance())
                .displayItems((params, out) -> {
                    out.accept(inferno.get());
                    TAB_BLOCKS.forEach(b -> out.accept(b.get()));
                }).build();
        TABS.register("hidden_worlds", tab);

        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        FEATURES.register(bus);
    }

    private static void marker(String name, String entityId, float hardness) {
        DeferredBlock<Block> b = BLOCKS.register(name, () -> new SpawnMarkerBlock(marker(hardness), entityId));
        ITEMS.registerSimpleBlockItem(b);
    }
}
