package buildcraft.compat.immersiveengineering;

/**
 * Schematic handler for Immersive Engineering blocks that Builders place without any extra
 * position-dependent state of their own. Everything needed (facing rotation plus stripping the
 * connector and breaker-switch NBT that must not be copied into a blueprint) is inherited from
 * {@link SchematicIEBase}, so this class intentionally adds no behaviour of its own. It exists as
 * a separate registered type so that "supported" blocks can be told apart from the blocks handled
 * directly by {@link SchematicIEBase} if a future IE version needs diverging handling.
 */
public class SchematicIESupported extends SchematicIEBase {}
