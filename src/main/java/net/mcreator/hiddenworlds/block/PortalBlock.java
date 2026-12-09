package net.mcreator.hiddenworlds.block;

import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Sends entities to the Hidden World, at the same X/Z, searching up from y=47 for free space. */
public class PortalBlock extends Block {
    public static final ResourceKey<Level> HIDDEN_WORLD = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.parse("hiddenworlds:hidden_world"));

    public PortalBlock(Properties props) {
        super(props);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (level.isClientSide || entity.getServer() == null) return;
        if (entity.getVehicle() != null) entity.stopRiding();
        if (entity instanceof LivingEntity le)
            le.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 255, false, false));

        ServerLevel target = entity.getServer().getLevel(HIDDEN_WORLD);
        if (target == null) return;
        double x = pos.getX() + 0.5, z = pos.getZ() + 0.5;

        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(x, 47, z);
        while (m.getY() < 100) {
            if (target.getBlockState(m).isAir() && target.getBlockState(m.above()).isAir()
                    && target.getBlockState(m.above(2)).isAir() && target.getBlockState(m.above(3)).isAir()) break;
            m.move(0, 1, 0);
        }
        double y = m.getY();
        if (m.getY() >= 100) { // no room: carve a small chamber at y=47
            y = 47;
            for (int dx = -2; dx <= 2; dx++)
                for (int dy = 0; dy <= 3; dy++)
                    for (int dz = -2; dz <= 2; dz++)
                        target.setBlock(BlockPos.containing(x + dx, 47 + dy, z + dz), Blocks.AIR.defaultBlockState(), 3);
        }
        if (entity.level().dimension() != HIDDEN_WORLD) {
            entity.teleportTo(target, x, y, z, Set.<RelativeMovement>of(), entity.getYRot(), entity.getXRot());
        } else {
            entity.setPos(x, y, z);
        }
    }
}
