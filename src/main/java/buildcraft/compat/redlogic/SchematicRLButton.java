package buildcraft.compat.redlogic;

import java.lang.reflect.Method;
import java.util.Set;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.google.common.collect.Sets;

import buildcraft.api.blueprints.IBuilderContext;
import buildcraft.api.blueprints.SchematicTile;
import buildcraft.api.core.BCLog;
import buildcraft.api.core.BlockIndex;

public class SchematicRLButton extends SchematicTile {

    private static final byte[] shiftMatrix = { 0, 1, 5, 4, 2, 3, 6, 7 };

    @Override
    public void rotateLeft(IBuilderContext context) {
        if (tileNBT != null) {
            tileNBT.setByte("side", shiftMatrix[tileNBT.getByte("side") & 7]);
        }
    }

    @Override
    public void storeRequirements(IBuilderContext context, int x, int y, int z) {
        TileEntity tile = context.world().getTileEntity(x, y, z);
        if (tile != null) {
            // RedLogic's button tile exposes its dropped item only through a public
            // getItemDropped() method and there is no matching BuildCraft API for it,
            // so fall back to reflection. Failing to read it is non-fatal: the blueprint
            // simply stores no requirements for this button.
            try {
                Method m = tile.getClass().getMethod("getItemDropped");
                Object o = m.invoke(tile);
                if (o instanceof ItemStack) {
                    this.storedRequirements = new ItemStack[1];
                    this.storedRequirements[0] = (ItemStack) o;
                }
            } catch (ReflectiveOperationException e) {
                BCLog.logger.debug("Failed to read the dropped item from " + tile.getClass().getName(), e);
            }
        }
    }

    @Override
    public Set<BlockIndex> getPrerequisiteBlocks(IBuilderContext context) {
        if (tileNBT.hasKey("side")) {
            return Sets.newHashSet(new BlockIndex[] { RELATIVE_INDEXES[tileNBT.getByte("side") & 7] });
        }
        return null;
    }
}
