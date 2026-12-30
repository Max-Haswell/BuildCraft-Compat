package buildcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import buildcraft.compat.forestry.pipes.EnumFilterType;
import buildcraft.compat.redlogic.SchematicRLButton;

/**
 * Smoke tests for the compat module registry. These deliberately avoid calling
 * {@link CompatModuleBase#canLoad()} (which needs a bootstrapped FML {@code Loader}) and instead
 * pin down the invariants {@code BuildCraftCompat#preInit} relies on: one instance per module
 * class, with a unique, non-empty config name per module.
 */
public class CompatModulesSmokeTest {

    // Keep in sync with the offerModule(...) calls in BuildCraftCompat#preInit.
    private static final Class<?>[] MODULE_CLASSES = { CompatModuleWitchery.class, CompatModuleAMT.class,
            CompatModuleAquaTweaks.class, CompatModuleFMP.class, CompatModuleForestry.class,
            CompatModuleRailcraft.class,
            CompatModuleRedLogic.class, CompatModuleImmibisMicroblocks.class, CompatModuleMFR.class,
            CompatModuleMineTweaker3.class, CompatModuleNEI.class, CompatModuleCarpentersBlocks.class,
            CompatModuleIronChest.class, CompatModuleWAILA.class, CompatModuleBundledRedstone.class,
            CompatModuleAgriCraft.class, CompatModulePamHarvestCraft.class, CompatModuleBinnie.class,
            CompatModuleEnderIO.class, CompatModuleBigReactors.class, CompatModuleFactorization.class,
            CompatModuleImmersiveEngineering.class, CompatModuleEnderStorage.class, CompatModuleThermalExpansion.class,
            CompatModuleRemainInMotion.class, CompatModuleMagicCrops.class, CompatModuleNatura.class,
            CompatModuleForbiddenMagic.class };

    @Test
    void allModulesCanBeInstantiatedWithUniqueNames() throws Exception {
        Set<String> names = new HashSet<String>();
        for (Class<?> moduleClass : MODULE_CLASSES) {
            assertTrue(CompatModuleBase.class.isAssignableFrom(moduleClass), moduleClass.getName());
            Object module = moduleClass.getDeclaredConstructor().newInstance();
            String name = ((CompatModuleBase) module).name();
            assertNotNull(name, moduleClass.getName());
            assertTrue(!name.trim().isEmpty(), moduleClass.getName());
            assertTrue(names.add(name), "Duplicate module name: " + name);
        }
        assertEquals(MODULE_CLASSES.length, names.size());
    }

    @Test
    void moduleCountMatchesRegistrations() {
        // Guards against accidentally dropping (or duplicating) a module when editing preInit.
        assertEquals(28, MODULE_CLASSES.length);
    }

    @Test
    void redLogicButtonRotationCyclesSides() {
        SchematicRLButton button = new SchematicRLButton();
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setByte("side", (byte) 2);
        button.tileNBT = nbt;

        button.rotateLeft(null);
        assertEquals(5, button.tileNBT.getByte("side"));

        button.rotateLeft(null);
        assertEquals(3, button.tileNBT.getByte("side"));
    }

    @Test
    void propolisFilterTypeDefaultsToItemWithoutBeeRoot() {
        // Forestry never initialises the bee root in the test runtime, so classification must
        // degrade to ITEM instead of throwing a NullPointerException.
        assertEquals(EnumFilterType.ITEM, EnumFilterType.getType(null));
    }
}
