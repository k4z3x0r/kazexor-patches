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
