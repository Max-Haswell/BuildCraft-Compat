package buildcraft.compat;

import buildcraft.BuildCraftCompat;
import cpw.mods.fml.common.event.FMLInterModComms;

public class CompatModuleWAILA extends CompatModuleBase {

    private static boolean builderDebugEnabled = false;

    public static boolean isBuilderDebugEnabled() {
        return builderDebugEnabled;
    }

    @Override
    public String name() {
        return "Waila";
    }

    @Override
    public void preInit() {
        builderDebugEnabled = BuildCraftCompat.instance.getConfig().getBoolean(
                "showBuilderSupportDebug",
                "waila",
                false,
                "Should WAILA tooltips show whether a block is supported by Builders or not?");
    }

    @Override
    public void init() {
        FMLInterModComms.sendMessage("Waila", "register", "buildcraft.compat.waila.WailaCallback.callback");
    }
}
