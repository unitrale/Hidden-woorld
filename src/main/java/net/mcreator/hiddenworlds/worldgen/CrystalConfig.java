package net.mcreator.hiddenworlds.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/** shape: "cluster" (tilted tapering shards on a floor or ceiling) or "pillar" (floor-to-ceiling column with flared ends). */
public record CrystalConfig(String shape, boolean hanging, BlockStateProvider body, BlockStateProvider accent, float accentChance,
        IntProvider height, IntProvider radius, IntProvider shards) implements FeatureConfiguration {
    public static final Codec<CrystalConfig> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("shape").forGetter(CrystalConfig::shape),
            Codec.BOOL.optionalFieldOf("hanging", false).forGetter(CrystalConfig::hanging),
            BlockStateProvider.CODEC.fieldOf("body").forGetter(CrystalConfig::body),
            BlockStateProvider.CODEC.fieldOf("accent").forGetter(CrystalConfig::accent),
            Codec.FLOAT.optionalFieldOf("accent_chance", 0.12f).forGetter(CrystalConfig::accentChance),
            IntProvider.codec(1, 64).fieldOf("height").forGetter(CrystalConfig::height),
            IntProvider.codec(1, 8).fieldOf("radius").forGetter(CrystalConfig::radius),
            IntProvider.codec(1, 12).optionalFieldOf("shards", (IntProvider) ConstantInt.of(4)).forGetter(CrystalConfig::shards)
    ).apply(i, CrystalConfig::new));
}
