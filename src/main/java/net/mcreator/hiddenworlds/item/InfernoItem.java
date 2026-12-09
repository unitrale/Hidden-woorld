package net.mcreator.hiddenworlds.item;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/**
 * Inferno: right-click state machine kept in custom data (was NBT in 1.20.1).
 *   state 0: sneak -> draw (state 1)      | otherwise -> poison cloud
 *   state 1: sneak -> flaming blade       | otherwise -> sheathe (state 0)
 * NOTE: reconstructed from bytecode; GeckoLib animations ("SwordEx", "FlameSW", "SwordRe") are not ported yet.
 */
public class InfernoItem extends Item {
    public InfernoItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            if (!player.getCooldowns().isOnCooldown(this)) player.getCooldowns().addCooldown(this, 15);
            CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            double state = tag.getDouble("sword_state");
            boolean sneak = player.isShiftKeyDown();
            if (state == 0) {
                if (sneak) {
                    tag.putString("geckoAnim", "SwordEx");
                    tag.putDouble("sword_state", 1);
                } else {
                    CommandSourceStack src = new CommandSourceStack(CommandSource.NULL, player.position(), Vec2.ZERO, sl, 4,
                            player.getName().getString(), player.getDisplayName(), sl.getServer(), player);
                    sl.getServer().getCommands().performPrefixedCommand(src,
                            "summon area_effect_cloud ~ ~ ~ {Radius:3.0f,Duration:200,potion_contents:{potion:\"minecraft:poison\"}}");
                }
            } else if (state == 1) {
                if (sneak) {
                    tag.putString("geckoAnim", "FlameSW");
                    tag.putBoolean("flaming_blade", true);
                } else {
                    tag.putString("geckoAnim", "SwordRe");
                    tag.putBoolean("flaming_blade", false);
                    tag.putDouble("sword_state", 0);
                }
            }
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
        return InteractionResultHolder.success(stack);
    }
}
