# Zalo: restore the default Liquid Glass appearance

- Opt-in controls previously changed the stored-preference fallback for the glass dock from `true` to `false`. The patch was still bundled; installations without a saved value fell back to stock.
- Enable the optical dock, Full-Bleed, dock stretch, unread glow, chat/search surfaces, status bar, bubble glass, and filter styling by default when their respective patches are applied. An explicit stored setting still wins; Master Pause remains effective. The filter style applies to the existing enabled inbox filter, without changing how chats are classified.
- Keep Soft Blur off by default because it replaces the optical look. Keep Aurora shortcut pills opt-in. Do not overwrite existing style choices or add a patch to the catalog.
- Acceptance: check a freshly patched 26.12.01 instance with no saved preference, a saved OFF setting after reopening, Master Pause on/off, a filter-only build with no dead glass switch, and a text-color-only build with stock bubbles. Verify Full-Bleed clearance at the top of Inbox and Timeline and the bottom composer with the keyboard open. CI bundle and device checks are separate from the source check.
