/*
 * To change this license header, choose License Headers in Project Properties. To change this template file, choose
 * Tools | Templates and open the template in the editor.
 */

package buildcraft.compat.minetweaker;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import buildcraft.api.recipes.BuildcraftRecipeRegistry;
import buildcraft.api.recipes.IFlexibleRecipe;
import buildcraft.api.recipes.IFlexibleRecipeViewable;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.annotations.ModOnly;
import minetweaker.api.liquid.ILiquidStack;
import minetweaker.api.minecraft.MineTweakerMC;
import stanhebben.zenscript.annotations.Optional;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

/**
 *
 * @author Stan
 * @author asie
 */
@ZenClass("mods.buildcraft.Refinery")
@ModOnly("BuildCraft|Factory")
public class Refinery {

    @ZenMethod
    public static void addRecipe(ILiquidStack output, int energyPerMB, int ticksPerMB, ILiquidStack input1,
            @Optional ILiquidStack input2) {
        MineTweakerAPI.apply(new AddRecipeAction(output, energyPerMB, ticksPerMB, input1, input2));
    }

    @ZenMethod
    public static void removeRecipe(ILiquidStack output) {
        Fluid fluid = MineTweakerMC.getLiquidStack(output).getFluid();

        List<IFlexibleRecipe<FluidStack>> toRemove = new ArrayList<IFlexibleRecipe<FluidStack>>();
        for (IFlexibleRecipe<FluidStack> recipe : BuildcraftRecipeRegistry.refinery.getRecipes()) {
            if (recipe instanceof IFlexibleRecipeViewable) {
                Object recipeOutput = ((IFlexibleRecipeViewable) recipe).getOutput();
                if (recipeOutput == fluid
                        || (recipeOutput instanceof FluidStack && ((FluidStack) recipeOutput).getFluid() == fluid)) {
                    toRemove.add(recipe);
                }
            }
        }

        for (IFlexibleRecipe<FluidStack> recipe : toRemove) {
            MineTweakerAPI.apply(new RemoveRecipeAction(recipe));
        }
    }

    // Deprecated method for backwards compability
    @ZenMethod
    public static void remove(ILiquidStack output) {
        removeRecipe(output);
    }

    // ######################
    // ### Action Classes ###
    // ######################

    private static class AddRecipeAction implements IUndoableAction {

        private final ILiquidStack output, input1, input2;
        private final int energyPerMB, ticksPerMB;

        public AddRecipeAction(ILiquidStack output, int energyPerMB, int ticksPerMB, ILiquidStack input1,
                ILiquidStack input2) {
            this.output = output;
            this.input1 = input1;
            this.input2 = input2;
            this.energyPerMB = energyPerMB;
            this.ticksPerMB = ticksPerMB;
        }

        private String recipeName() {
            if (input2 == null) {
                return "MineTweaker:" + input1.getName() + ":" + output.getName();
            }
            return "MineTweaker:" + input1.getName() + ":" + input2.getName() + ":" + output.getName();
        }

        @Override
        public void apply() {
            if (input2 == null) {
                BuildcraftRecipeRegistry.refinery.addRecipe(
                        recipeName(),
                        MineTweakerMC.getLiquidStack(input1),
                        MineTweakerMC.getLiquidStack(output),
                        energyPerMB,
                        ticksPerMB);
            } else {
                BuildcraftRecipeRegistry.refinery.addRecipe(
                        recipeName(),
                        MineTweakerMC.getLiquidStack(input1),
                        MineTweakerMC.getLiquidStack(input2),
                        MineTweakerMC.getLiquidStack(output),
                        energyPerMB,
                        ticksPerMB);
            }
        }

        @Override
        public boolean canUndo() {
            return true;
        }

        @Override
        public void undo() {
            BuildcraftRecipeRegistry.refinery.removeRecipe(recipeName());
        }

        @Override
        public String describe() {
            return "Adding refinery recipe for " + output;
        }

        @Override
        public String describeUndo() {
            return "Removing refinery recipe for " + output;
        }

        @Override
        public Object getOverrideKey() {
            return null;
        }
    }

    private static class RemoveRecipeAction implements IUndoableAction {

        private final IFlexibleRecipe<FluidStack> recipe;
        private final boolean canRestore;
        private final String recipeId;
        private final FluidStack input1;
        private final FluidStack input2;
        private final FluidStack output;
        private final int energyCost;
        private final int craftingDelay;

        public RemoveRecipeAction(IFlexibleRecipe<FluidStack> recipe) {
            this.recipe = recipe;

            boolean restore = false;
            String id = null;
            FluidStack in1 = null;
            FluidStack in2 = null;
            FluidStack out = null;
            int energy = 0;
            int delay = 0;

            // Unlike the assembly table manager, the refinery manager has no
            // addRecipe(IFlexibleRecipe) overload, so snapshot the recipe through the viewable
            // API while it is still registered; undo re-registers an equivalent recipe from
            // this snapshot. Recipes whose inputs or output are not plain FluidStacks cannot
            // be restored this way and honestly report canUndo() == false.
            if (recipe instanceof IFlexibleRecipeViewable) {
                IFlexibleRecipeViewable viewable = (IFlexibleRecipeViewable) recipe;
                Object recipeOutput = viewable.getOutput();
                Collection<Object> inputs = viewable.getInputs();
                long craftingTime = viewable.getCraftingTime();
                if (recipeOutput instanceof FluidStack
                        && inputs != null
                        && (inputs.size() == 1 || inputs.size() == 2)
                        && craftingTime >= 0
                        && craftingTime <= Integer.MAX_VALUE) {
                    boolean fluidsOnly = true;
                    for (Object input : inputs) {
                        if (!(input instanceof FluidStack)) {
                            fluidsOnly = false;
                            break;
                        }
                    }
                    if (fluidsOnly) {
                        Iterator<Object> iterator = inputs.iterator();
                        in1 = ((FluidStack) iterator.next()).copy();
                        if (inputs.size() == 2) {
                            in2 = ((FluidStack) iterator.next()).copy();
                        }
                        out = ((FluidStack) recipeOutput).copy();
                        id = recipe.getId();
                        energy = viewable.getEnergyCost();
                        delay = (int) craftingTime;
                        restore = id != null && in1 != null && out != null;
                    }
                }
            }

            this.canRestore = restore;
            this.recipeId = id;
            this.input1 = in1;
            this.input2 = in2;
            this.output = out;
            this.energyCost = energy;
            this.craftingDelay = delay;
        }

        @Override
        public void apply() {
            BuildcraftRecipeRegistry.refinery.removeRecipe(recipe);
        }

        @Override
        public boolean canUndo() {
            return canRestore;
        }

        @Override
        public void undo() {
            if (!canRestore || BuildcraftRecipeRegistry.refinery.getRecipe(recipeId) != null) {
                return;
            }
            if (input2 == null) {
                BuildcraftRecipeRegistry.refinery.addRecipe(
                        recipeId, input1.copy(), output.copy(), energyCost, craftingDelay);
            } else {
                BuildcraftRecipeRegistry.refinery.addRecipe(
                        recipeId, input1.copy(), input2.copy(), output.copy(), energyCost, craftingDelay);
            }
        }

        private String describeOutput() {
            if (!(recipe instanceof IFlexibleRecipeViewable)) {
                return String.valueOf(recipe.getId());
            }
            Object recipeOutput = ((IFlexibleRecipeViewable) recipe).getOutput();
            if (recipeOutput instanceof FluidStack) {
                return ((FluidStack) recipeOutput).getLocalizedName();
            }
            if (recipeOutput instanceof Fluid) {
                return ((Fluid) recipeOutput).getName();
            }
            return String.valueOf(recipeOutput);
        }

        @Override
        public String describe() {
            return "Removing refinery recipe for " + describeOutput();
        }

        @Override
        public String describeUndo() {
            return "Restoring refinery recipe for " + describeOutput();
        }

        @Override
        public Object getOverrideKey() {
            return null;
        }
    }
}
