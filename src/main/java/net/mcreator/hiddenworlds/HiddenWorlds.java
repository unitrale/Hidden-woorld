package net.mcreator.hiddenworlds;

import net.mcreator.hiddenworlds.init.ModRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(HiddenWorlds.MODID)
public class HiddenWorlds {
    public static final String MODID = "hiddenworlds";

    public HiddenWorlds(IEventBus modBus) {
        ModRegistry.register(modBus);
    }
}
