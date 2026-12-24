# Zalo Liquid Glass: classic search tab fallback

While preparing the `26.12.02` ARM64 port, source inspection found that the
classic search lens hid the native indicator and cleared backgrounds before
several reflective lookups finished. If one of the later fields did not exist,
the catch returned without a lens or a native indicator.

Resolve and validate all four fields before altering the stock tab layout.
Install the replacement lens before hiding the indicator. Robolectric
regression cases cover a missing late field and a supported tab layout receiving
one lens after two install calls. These model the view contract; they do not
verify the live classic or V3 layouts on `261202903`.

The supported target list is unchanged. This addresses partial styling on
field-resolution failure, not live toggle restoration, contact search result
selection, or the separate dock, chat and long-press menu port.

## Follow-up: reversible native tab chrome

Classic and V3 tab overlays now have an explicit owner that removes the
overlay and restores indicator/divider alpha, backgrounds, overscroll and
height on disable or root detach. Restoration checks the current property
before writing, so a distinguishable newer host value is left alone.
Re-enabling recreates the tab overlay from the current native state.

The modeled classic-tab regression covers disable, repeated cleanup, and
reinstall. Search header colors, status bar, tab label colors and the
chat/composer lifecycle still need separate work. This change does not grant
support for `261202903`; it has not been exercised on that APK.
