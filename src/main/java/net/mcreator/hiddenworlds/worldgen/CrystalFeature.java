package net.mcreator.hiddenworlds.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/** Procedural crystal formations. Origin must be an air block touching the floor (or ceiling when hanging). */
public class CrystalFeature extends Feature<CrystalConfig> {
    private static final int MAX_SPREAD = 14; // stay inside the chunks worldgen may write to

    public CrystalFeature() {
        super(CrystalConfig.CODEC);
    }

    private static boolean free(BlockState s) {
        return s.isAir() || s.is(Blocks.WATER);
    }

    @Override
    public boolean place(FeaturePlaceContext<CrystalConfig> ctx) {
        WorldGenLevel level = ctx.level();
        BlockPos o = ctx.origin();
        if (!free(level.getBlockState(o))) return false;
        CrystalConfig c = ctx.config();
        return c.shape().equals("pillar") ? pillar(level, o, ctx.random(), c) : cluster(level, o, ctx.random(), c);
    }

    private boolean put(WorldGenLevel level, BlockPos origin, BlockPos p, BlockState s) {
        if (Math.abs(p.getX() - origin.getX()) > MAX_SPREAD || Math.abs(p.getZ() - origin.getZ()) > MAX_SPREAD) return false;
        if (p.getY() < level.getMinBuildHeight() + 6 || p.getY() >= level.getMaxBuildHeight() - 6) return false; // keep bedrock layers
        if (!free(level.getBlockState(p))) return false;
        setBlock(level, p, s);
        return true;
    }

    private boolean cluster(WorldGenLevel level, BlockPos o, RandomSource r, CrystalConfig c) {
        int sign = c.hanging() ? -1 : 1;
        if (!level.getBlockState(o.below(sign)).canOcclude()) return false;
        int shards = c.shards().sample(r), h = c.height().sample(r), r0 = c.radius().sample(r);
        boolean placed = false;
        for (int s = 0; s < shards; s++) {
            boolean main = s == 0;
            double len = main ? h : h * (0.35 + 0.4 * r.nextDouble());
            double rad = main ? r0 : Math.max(1.0, r0 * (0.4 + 0.3 * r.nextDouble()));
            double tilt = main ? r.nextDouble() * 0.2 : 0.3 + 0.5 * r.nextDouble();
            double az = r.nextDouble() * Math.PI * 2;
            BlockPos base = main ? o : o.offset(r.nextInt(2 * r0 + 1) - r0, 0, r.nextInt(2 * r0 + 1) - r0);
            double ax = Math.sin(tilt) * Math.cos(az), ay = sign * Math.cos(tilt), azz = Math.sin(tilt) * Math.sin(az);
            for (double t = 0; t <= len; t += 0.5) {
                double u = t / len;
                double rr = rad * Math.pow(1.0 - u, 0.75);
                double cx = base.getX() + 0.5 + ax * t, cy = base.getY() + 0.5 + ay * t, cz = base.getZ() + 0.5 + azz * t;
                int ri = rr < 0.5 ? 0 : (int) Math.ceil(rr);
                for (int dx = -ri; dx <= ri; dx++)
                    for (int dz = -ri; dz <= ri; dz++)
                        for (int dy = -ri; dy <= ri; dy++) {
                            int ax2 = Math.abs(dx), az2 = Math.abs(dz);
                            double d = Math.max(ax2, az2) + 0.35 * Math.min(ax2, az2); // octagonal, reads as faceted
                            if (ri > 0 && (d > rr || Math.abs(dy) > rr * 0.8)) continue;
                            BlockPos p = BlockPos.containing(cx + dx, cy + dy, cz + dz);
                            boolean glow = u > 0.88 || (dx == 0 && dz == 0 && dy == 0 && u > 0.3 && r.nextFloat() < c.accentChance());
                            BlockState st = glow ? c.accent().getState(r, p) : c.body().getState(r, p);
                            if (put(level, o, p, st)) placed = true;
                            if (u < 0.15) // roots: connect the base to the rock
                                for (int k = 1; k <= 6; k++) {
                                    BlockPos q = p.below(sign * k);
                                    if (!put(level, o, q, c.body().getState(r, q))) break;
                                }
                        }
            }
        }
        return placed;
    }

    private boolean pillar(WorldGenLevel level, BlockPos o, RandomSource r, CrystalConfig c) {
        if (!level.getBlockState(o.below()).canOcclude()) return false;
        int gap = -1;
        for (int k = 1; k <= 48; k++) {
            BlockState s = level.getBlockState(o.above(k));
            if (!free(s)) { if (s.canOcclude()) gap = k; break; }
        }
        if (gap < 6) return false;
        double rmax = c.radius().sample(r) + 1.0, rmin = Math.max(1.0, rmax * 0.4);
        double phase = r.nextDouble() * 6.28;
        boolean placed = false;
        for (int k = -1; k <= gap; k++) {
            double f = Math.abs(2.0 * k / gap - 1.0);
            double rr = rmin + (rmax - rmin) * f * f + 0.35 * Math.sin(k * 0.8 + phase);
            int ri = (int) Math.ceil(rr);
            boolean band = k > 0 && k % 7 == 0;
            for (int dx = -ri; dx <= ri; dx++)
                for (int dz = -ri; dz <= ri; dz++) {
                    int ax = Math.abs(dx), az = Math.abs(dz);
                    double d = Math.max(ax, az) + 0.35 * Math.min(ax, az);
                    if (d > rr) continue;
                    BlockPos p = o.offset(dx, k, dz);
                    boolean glow = band && d > rr - 1.0;
                    if (put(level, o, p, glow ? c.accent().getState(r, p) : c.body().getState(r, p))) placed = true;
                }
        }
        return placed;
    }
}
