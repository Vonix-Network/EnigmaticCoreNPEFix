package network.vonix.enigmaticcorenpefix.plugin;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Adds the null normalization after Enigmatic Addons' generated callback has been copied into the
 * target class. Mixin annotations cannot target a callback generated during the same application.
 */
public final class HumanoidArmorGuardPlugin implements IMixinConfigPlugin {
    private static final String TARGET = "net/minecraft/client/renderer/entity/layers/HumanoidArmorLayer";
    private static final String CALLBACK_SUFFIX = "$getArmorTextureMix";
    private static final String CURIO_OWNER =
        "com/aizistral/enigmaticlegacy/handlers/SuperpositionHandler";
    private static final String CURIO_NAME = "getCurioStack";
    private static final String CURIO_DESC =
        "(Lnet/minecraft/world/entity/LivingEntity;"
            + "Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/item/ItemStack;";
    private static final String GUARD_OWNER =
        "network/vonix/enigmaticcorenpefix/support/ArmorStackGuard";
    private static final String STACK_DESC =
        "(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(
        String targetClassName,
        ClassNode targetClass,
        String mixinClassName,
        IMixinInfo mixinInfo
    ) {
    }

    @Override
    public void postApply(
        String targetClassName,
        ClassNode targetClass,
        String mixinClassName,
        IMixinInfo mixinInfo
    ) {
        if (!TARGET.equals(targetClass.name)) {
            return;
        }

        int patchedCalls = 0;
        for (MethodNode method : targetClass.methods) {
            if (!method.name.startsWith("handler$") || !method.name.endsWith(CALLBACK_SUFFIX)) {
                continue;
            }
            for (AbstractInsnNode instruction = method.instructions.getFirst();
                 instruction != null;
                 instruction = instruction.getNext()) {
                if (!(instruction instanceof MethodInsnNode invocation)
                    || invocation.getOpcode() != Opcodes.INVOKESTATIC
                    || !CURIO_OWNER.equals(invocation.owner)
                    || !CURIO_NAME.equals(invocation.name)
                    || !CURIO_DESC.equals(invocation.desc)) {
                    continue;
                }
                AbstractInsnNode next = instruction.getNext();
                if (next instanceof MethodInsnNode existing
                    && existing.getOpcode() == Opcodes.INVOKESTATIC
                    && GUARD_OWNER.equals(existing.owner)
                    && "normalize".equals(existing.name)
                    && STACK_DESC.equals(existing.desc)) {
                    patchedCalls++;
                    continue;
                }
                method.instructions.insert(
                    instruction,
                    new MethodInsnNode(
                        Opcodes.INVOKESTATIC,
                        GUARD_OWNER,
                        "normalize",
                        STACK_DESC,
                        false
                    )
                );
                patchedCalls++;
            }
        }

        if (patchedCalls == 0) {
            throw new IllegalStateException(
                "Enigmatic Addons 1.2.6 armor callback or getCurioStack call was not found"
            );
        }
    }
}
