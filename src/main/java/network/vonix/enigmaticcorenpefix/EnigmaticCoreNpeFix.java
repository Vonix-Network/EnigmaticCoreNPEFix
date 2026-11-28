package network.vonix.enigmaticcorenpefix;

import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Companion patch for Enigmatic Addons 1.2.6.
 *
 * <p>Defect: {@code auviotre.enigmatic.addon.mixin.MixinHumanoidArmorLayer#getArmorTextureMix}
 * (@Inject at RETURN on {@code HumanoidArmorLayer#getArmorResource}) resolves the Etherium Core
 * curio twice:
 *
 * <pre>
 *   if (!SuperpositionHandler.hasCurio(player, ETHERIUM_CORE)) return;   // lookup 1
 *   ItemStack curioStack = SuperpositionHandler.getCurioStack(player, ETHERIUM_CORE); // lookup 2
 *   if (curioStack.isEmpty()) return;                                   // NPE when lookup 2 missed
 * </pre>
 *
 * <p>{@code getCurioStack} returns {@code null} (not {@code ItemStack.EMPTY}) when the curio is
 * absent, so a second lookup that misses null-checks nothing and the Render thread dies with
 * {@code Cannot invoke "ItemStack.m_41619_()" because "curioStack" is null}.
 *
 * <p>{@link net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer#getArmorResource} is a
 * render-thread path, so the fault is a hard client crash rather than a disconnect.
 *
 * <p>This patch guards that single call site. It deliberately does NOT change
 * {@code SuperpositionHandler.getCurioStack}, because six other callers (Enigmatic Legacy's
 * {@code MixinEntityRenderer}, {@code EnigmaticEventHandler}, {@code CosmicScroll},
 * {@code EnigmaticAmulet}, {@code ClientProxy} and Enigmatic Addons' {@code BlessRing$Helper})
 * explicitly null-check its return value; changing the shared API to return
 * {@code ItemStack.EMPTY} would alter their semantics.
 */
@Mod(EnigmaticCoreNpeFix.MOD_ID)
public final class EnigmaticCoreNpeFix {
    public static final String MOD_ID = "enigmatic_core_npe_fix";
    public static final Logger LOGGER = LoggerFactory.getLogger("EnigmaticCoreNpeFix");
}
