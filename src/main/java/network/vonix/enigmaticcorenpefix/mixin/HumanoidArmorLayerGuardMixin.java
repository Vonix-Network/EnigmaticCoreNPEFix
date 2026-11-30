package network.vonix.enigmaticcorenpefix.mixin;

import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Ordered marker for the Enigmatic Addons 1.2.6 bytecode guard.
 *
 * <p>The companion plugin performs the guard in {@code postApply}, after Enigmatic Addons' mixin
 * has added its generated callback to the target class. This marker mixin gives the plugin a
 * deterministic application point without trying to target the generated method during Mixin's
 * prepare phase.</p>
 */
@Mixin(value = HumanoidArmorLayer.class, priority = 1100)
public abstract class HumanoidArmorLayerGuardMixin {
}
