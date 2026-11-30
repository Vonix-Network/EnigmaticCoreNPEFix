# Changelog

## 1.0.2 — 2026-11-30

- Includes the ordered Mixin post-apply bytecode guard for Enigmatic Addons 1.2.6's generated
  armor-texture callback.
- Normalizes only a null `getCurioStack` result to `ItemStack.EMPTY`; valid stacks are unchanged.
- **Update required:** replace 1.0.1 with this release; 1.0.2 contains the new guard implementation.

## 1.0.1 — 2026-11-30

- Corrected the client guard to patch Enigmatic Addons 1.2.6's generated armor-texture callback
  in the ordered Mixin post-apply phase.
- Restricted the companion dependency to the pinned Enigmatic Addons 1.2.6 host build.
- **Update required:** replace 1.0.0 with this release; 1.0.0 targeted the surrounding method rather than the generated callback.

## 1.0.0 — 2026-11-28

- Initial client companion release for the Enigmatic Addons Etherium Core armor-render crash.
- **Superseded:** update to 1.0.1 for the corrected mixin target.
