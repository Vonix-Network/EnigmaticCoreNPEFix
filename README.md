# Enigmatic Core NPE Fix

Companion mod that fixes a fatal client crash in **Enigmatic Addons 1.2.6** when the
player wears an **Etherium Core** curio.

- **Minecraft:** 1.20.1
- **Loader:** Forge 47.x
- **Side:** Client
- **Release:** `1.0.2`
- **Pinned host:** `enigmaticaddons-1.2.6.jar` (sha256 `38455995…038ff7`)
  and `EnigmaticLegacy-2.30.1.jar` (sha256 `6a6389e9…90f7`)

## The crash

```
java.lang.NullPointerException: Cannot invoke "net.minecraft.world.item.ItemStack.m_41619_()"
    because "curioStack" is null
  at EnigmaticAddons MixinHumanoidArmorLayer.getArmorTextureMix(HumanoidArmorLayer.java:7034)
  at net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer.getArmorResource
  at punchy.client.render.PunchyArmRenderer.handler$mdo000$linggango$forgeTexture
  ...
```

Because this runs on the **Render thread** it is a hard client crash, not a disconnect. Players
wearing the Etherium Core crash on join or shortly after.

## Root cause

`SuperpositionHandler.getCurioStack(entity, item)` returns `null` — **not** `ItemStack.EMPTY` — when
the curio is absent:

```java
return helper.findEquippedCurio(item, entity)
        .map(ImmutableTriple::getRight)
        .orElse(null);
```

Enigmatic Addons does two independent lookups and guards only the first:

```java
if (entity instanceof Player player && hasCurio(player, ETHERIUM_CORE)) {   // lookup A
    ItemStack curioStack = getCurioStack(player, ETHERIUM_CORE);            // lookup B
    if (!curioStack.isEmpty() && ...) {                                     // NPE here
```

Lookup A and lookup B are separate reads of the Curios capability. When B misses after A hit — a
capability invalidation or client-side resync between the two reads — the unguarded `isEmpty()`
dereferences the null.

## Why this is a companion and not an API change

Six other call sites explicitly null-check `getCurioStack`, so changing it to return
`ItemStack.EMPTY` would silently alter all of them:

- Enigmatic Legacy: `MixinEntityRenderer`, `EnigmaticEventHandler`, `CosmicScroll`,
  `EnigmaticAmulet`, `ClientProxy`
- Enigmatic Addons: `BlessRing$Helper`

This companion uses an ordered Mixin config plugin to patch only the single
`getCurioStack` call after Enigmatic Addons' generated
`handler$bbhd000$getArmorTextureMix` callback has been copied into
`HumanoidArmorLayer`. It normalizes a null to `ItemStack.EMPTY`. Valid stacks — including a
legitimately empty one — pass through untouched, so behaviour is identical whenever the bug does
not fire. The plugin is pinned to the Enigmatic Addons 1.2.6 bytecode by the dependency range and
the host SHA-256 checks.

## Install

Drop the jar in `mods/` next to Enigmatic Addons. No config. It is client-side only and is a
harmless no-op if the curio lookup never returns null.

## Build

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
./gradlew build
```

`verifyHostPins` runs before `compileJava` and fails if either pinned host jar's SHA-256 differs from
the build this was authored against.

## Upstream

The defect is still present on `Auviotre/Enigmatic-Addons` `main` at 1.2.7. A one-line null guard is
proposed upstream; this companion stays as the deployable fix until a release carries it.

## License

All Rights Reserved — Vonix Network.
