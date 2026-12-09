package net.mcreator.hiddenworlds.client;

import net.mcreator.hiddenworlds.HiddenWorlds;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;

@EventBusSubscriber(modid = HiddenWorlds.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void effects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(ResourceLocation.parse("hiddenworlds:hidden_world"),
                new DimensionSpecialEffects(Float.NaN, true, DimensionSpecialEffects.SkyType.NONE, false, false) {
                    @Override
                    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
                        return color;
                    }

                    @Override
                    public boolean isFoggyAt(int x, int y) {
                        return false;
                    }
                });
    }
}
