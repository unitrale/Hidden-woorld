package net.mcreator.hiddenworlds.block;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/**
 * Structure marker: when placed it summons an entity and turns into air.
 * (In the 1.20.1 build this ran from animateTick on the client and never fired; it now runs server side.)
 */
public class SpawnMarkerBlock extends Block {
    private final String entityId;

    public SpawnMarkerBlock(Properties props, String entityId) {
        super(props);
        this.entityId = entityId;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        level.scheduleTick(pos, this, 1);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        if (level.getServer() != null) {
            CommandSourceStack src = new CommandSourceStack(CommandSource.NULL, Vec3.atBottomCenterOf(pos), Vec2.ZERO, level, 4,
                    "", Component.literal(""), level.getServer(), null);
            level.getServer().getCommands().performPrefixedCommand(src, "summon " + entityId);
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }
}
