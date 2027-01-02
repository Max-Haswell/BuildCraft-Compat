package buildcraft.compat.nei;

import buildcraft.api.recipes.IFlexibleRecipe;
import buildcraft.api.recipes.IFlexibleRecipeViewable;
import buildcraft.compat.CompatModuleNEI;

public class NEIIntegrationBC {

    protected static boolean isValid(IFlexibleRecipeViewable recipe) {
        if (recipe.getOutput() == null) {
            return false;
        }

        if (CompatModuleNEI.shouldHideFacadeRecipes() && recipe instanceof IFlexibleRecipe) {
            String recipeId = ((IFlexibleRecipe) recipe).getId();
            if (recipeId != null && recipeId.startsWith("buildcraft:facade")) {
                return false;
            }
        }

        for (Object o : (recipe).getInputs()) {
            if (o == null) {
                return false;
            }
        }

        return true;
    }
}
