package network.vonix.enigmaticcorenpefix.support;

import net.minecraft.world.item.ItemStack;

/** Null normalization used only by the Enigmatic Addons armor callback guard. */
public final class ArmorStackGuard {
    private ArmorStackGuard() {
    }

    public static ItemStack normalize(ItemStack stack) {
        return stack == null ? ItemStack.EMPTY : stack;
    }
}
