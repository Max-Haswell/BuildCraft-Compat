package buildcraft.compat.bluepower;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.bluepowermod.api.tube.IPneumaticTube;

import buildcraft.api.core.EnumColor;
import buildcraft.api.transport.IInjectable;

public class BPPneumaticTubeInjectable implements IInjectable {

    public final IPneumaticTube tube;

    public BPPneumaticTubeInjectable(IPneumaticTube tube) {
        this.tube = tube;
    }

    @Override
    public boolean canInjectItems(ForgeDirection forgeDirection) {
        return true;
    }

    @Override
    public int injectItem(ItemStack stack, boolean doAdd, ForgeDirection from, EnumColor color) {
        IPneumaticTube.TubeColor tubeColor = IPneumaticTube.TubeColor.NONE;
        if (color != null) {
            tubeColor = IPneumaticTube.TubeColor.values()[color.ordinal()];
        }

        boolean injected = tube.injectStack(stack, from.getOpposite(), tubeColor, !doAdd);
        if (injected) {
            return stack.stackSize;
        } else {
            return 0;
        }
    }
}
