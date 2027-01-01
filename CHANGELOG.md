# Changelog

What changed for a caller in each release. Versions are semver; while the kit is `0.x`, a minor bump may break callers, and the entry says how.

## 0.10.2

**Fixed**

- `NumericInput` and `toNumericDisplay` write out a value below 0.001 (`0.00078`). It was shown as `0`.

## 0.10.1

**Fixed**

- Jars compiled against 0.9.x or earlier that call `CopyIconButton` link again. 0.10.0 dropped its unused `contentColor`, which renamed the function on the JVM, so a host jar built against 0.9.x threw `NoSuchMethodError` from its copy buttons. The old signature is back as a hidden, deprecated overload that forwards to the current one; source callers see no change.

**Other**

- `scripts/release.sh` now runs `./gradlew checkHostLinkage` with the tests: every kit class, method and field referenced by the latest host jars on Maven Central must exist in the new build, or the release stops before it is tagged.

## 0.10.0

The public API is now deliberate: the build runs in Kotlin's explicit API mode, so every declaration says `public` or `internal`, and every public one has KDoc.

**Breaking**

- About forty helpers that no host used are now `internal`. Among them: `ActionPillDefaults`, `NamedHeader`, `HeaderContentGap`, `CollapsibleSectionDefaults`, `ProvideFlagEmojiFont`, `flagEmojiRanges`, `focusRingFor`, `scaleCharAt`, `seamLook`, `HoverCardSizes`, and `Width`/`Height`/`CornerRadius` on `SlideToggleDefaults`, `ContentPadding` on `CompactButtonDefaults` and `IconSize` on `SubsectionToolbar`.
- Removed, because they were one product's styling rather than general controls: `Modifier.issuesLocatorUnderbar`, `whereCardColor`, `whereCardBorderColor`, `workedExampleStripColor`, `workedExampleStripOnColor`, `tipBandTint` and `tipBandFill`. A host that wants them can copy them; each is a few lines.
- `CollapseGrabberDivider`'s `collapsedLabel` and `expandedLabel` are now `collapseLabel` and `expandLabel`, named for the action the click takes. The old names read as states and invited the wrong label: `collapseLabel` is announced while the region is shown.
- `CopyIconButton` drops its `contentColor` parameter, which it never used.

**Other**

- The process-wide hooks (`OpenLists`, `FocusBeacon`, `LatchedTipEscape`, `HoverTipDepth`) say they are process-wide and how a host wires them. The gallery wires them as a host would and shows them on a new "Host hooks" page.
- `flagEmojiFontBytes` is documented as the pair to `FLAG_EMOJI_FONT_IDENTITY`. The span tests for flag emoji live in the kit now.
- Tests run on the v2 `runComposeUiTest`.

## 0.9.0

- Descriptions can be styled text. A one-line toggle label that is cut short names itself on hover.

## 0.8.0

- `CopyableTooltipBody` takes a composed body in place of a `String` detail.

## 0.7.0

- KDoc describes every control in general terms. No API change.
- Published to Maven Central only.

## 0.6.0

- The first version on Maven Central.
