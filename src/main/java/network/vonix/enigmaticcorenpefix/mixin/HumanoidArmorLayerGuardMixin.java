package network.vonix.enigmaticcorenpefix.mixin;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Companion guard for Enigmatic Addons 1.2.6.
 *
 * <h2>The defect</h2>
 * {@code auviotre.enigmatic.addon.mixin.MixinHumanoidArmorLayer#getArmorTextureMix} is
 * {@code @Inject(method = "getArmorResource", at = @At("RETURN"), cancellable = true, remap = false)}.
 * Its body, from the shipped 1.2.6 bytecode:
 *
 * <pre>
 *   if (!(entity instanceof Player p))                       return;
 *   if (!SuperpositionHandler.hasCurio(p, ETHERIUM_CORE))    return;   // lookup A
 *   ItemStack curioStack = SuperpositionHandler.getCurioStack(p, ETHERIUM_CORE); // lookup B
 *   if (curioStack.isEmpty())                                return;   // &lt;-- NPE
 *   ...
 * </pre>
 *
 * {@code SuperpositionHandler.getCurioStack} is {@code
 * Optional#isPresent() ? triple.getRight() : null} — it returns a bare {@code null} on a miss,
 * never {@code ItemStack.EMPTY}. Lookups A and B are two independent reads of the Curios
 * capability, so B can miss after A hit (capability invalidation or client-side resync between the
 * two reads). The unguarded {@code isEmpty()} then dereferences that null.
 *
 * <h2>Why the fix lives here and not in {@code getCurioStack}</h2>
 * Six other call sites explicitly null-check the helper's return value — Enigmatic Legacy's
 * {@code MixinEntityRenderer}, {@code EnigmaticEventHandler}, {@code CosmicScroll},
 * {@code EnigmaticAmulet}, {@code ClientProxy}, and Enigmatic Addons' {@code BlessRing$Helper}.
 * Changing the shared helper to return {@code ItemStack.EMPTY} would silently alter all of them.
 *
 * <p>So this class redirects the <em>single</em> call and normalizes only a null to
 * {@code ItemStack.EMPTY}. Valid stacks — including a legitimately empty one — pass through
 * untouched, preserving the original control flow exactly whenever the bug does not fire.
 *
 * <h2>Why {@code remap = false} on both the method and the target</h2>
 * {@code getArmorResource} is not a Mojang-mapped 1.20.1 method: Forge adds it to
 * {@code HumanoidArmorLayer} as a backwards-compatibility shim, so it has no SRG name to remap to
 * (verified: it is absent from {@code build/createMcpToSrg/output.tsrg}, which lists only
 * {@code getArmorLocation}/{@code m_117080_}). Enigmatic Addons' own mixin therefore declares
 * {@code remap = false} as well. The redirect target {@code SuperpositionHandler.getCurioStack} is
 * mod code and equally unmapped.
 *
 * <h2>Why the priority is high</h2>
 * Enigmatic Addons injects into {@code getArmorResource} at its {@code RETURN} opcode. The
 * {@code getCurioStack} invocation being redirected only exists inside that method body
 * <em>after</em> EA's mixin has been applied, and higher-priority mixins apply later. Priority
 * 2000 (above the default 1000) therefore both sees the injected call and leaves EA's own
 * injection order intact.
 */
@Mixin(value = HumanoidArmorLayer.class, priority = 2000)
public abstract class HumanoidArmorLayerGuardMixin {

    @Redirect(
        method = "getArmorResource",
        at = @At(
            value = "INVOKE",
            target = "Lcom/aizistral/enigmaticlegacy/handlers/SuperpositionHandler;"
                   + "getCurioStack(Lnet/minecraft/world/entity/LivingEntity;"
                   + "Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/item/ItemStack;"
        ),
        remap = false,
        require = 0
    )
    private ItemStack enigmatic_core_npe_fix$normalizeCurioLookup(LivingEntity entity, Item item) {
        ItemStack stack = SuperpositionHandler.getCurioStack(entity, item);
        return stack == null ? ItemStack.EMPTY : stack;
    }
}
