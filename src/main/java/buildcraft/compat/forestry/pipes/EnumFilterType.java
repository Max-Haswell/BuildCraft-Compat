package buildcraft.compat.forestry.pipes;

import java.util.Locale;

import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import buildcraft.compat.CompatModuleForestry;
import buildcraft.texture.TextureManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import forestry.api.apiculture.IBeeRoot;

public enum EnumFilterType {

    CLOSED,
    ANYTHING,
    ITEM,
    BEE,
    DRONE,
    PRINCESS,
    QUEEN,
    PURE_BREED,
    NOCTURNAL,
    PURE_NOCTURNAL,
    FLYER,
    PURE_FLYER,
    CAVE,
    PURE_CAVE,
    NATURAL;

    public static EnumFilterType getType(ItemStack stack) {
        IBeeRoot beeRoot = CompatModuleForestry.getBeeRoot();
        if (beeRoot != null && beeRoot.isMember(stack)) {
            if (beeRoot.isDrone(stack)) {
                return DRONE;
            } else if (beeRoot.isMated(stack)) {
                return QUEEN;
            } else {
                return PRINCESS;
            }
        }

        return ITEM;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIcon() {
        return TextureManager.getInstance().getIcon("propolisPipe/" + this.toString().toLowerCase(Locale.ENGLISH));
    }
}
