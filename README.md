# More Minerals

More Minerals changes overworld ore generation into distance-scaled large vein generation for Minecraft 1.21.1 on NeoForge 21.1.235.

The mod installs a dynamic NeoForge biome modifier that scans each biome's `UNDERGROUND_ORES` generation step. Every placed feature in that step is wrapped with a distance-based placement repeater. Vanilla-style `OreConfiguration` features are also replaced with `moreminerals:distance_scaled_ore`, which clamps the ore vein size to a configurable large minimum so touched ores do not use tiny single-block-style ore configs.

## Config

The common config is generated as `moreminerals-common.toml`.

- `baseRateMultiplier`: frequency multiplier at the spawn center. Default `1.20`, matching vanilla plus 20%.
- `maxDistanceMultiplier`: total multiplier at or beyond `distanceCap`. Default `4.0`.
- `distanceCap`: horizontal distance in blocks where scaling stops increasing. Default `10000`.
- `scalingMode`: `LINEAR` or `STEPPED`. Default `STEPPED`.
- `stepSize`: distance-ring size in blocks for stepped mode. Default `1000`.
- `minOreVeinSize`: fallback minimum vanilla-style ore vein size for ores without a built-in profile. Default `8`.
- `spawnCenterX` / `spawnCenterZ`: scaling center. Defaults to `0,0`.
- `featureBlacklist`: placed feature ids to leave untouched.
- `featureMultiplierOverrides`: optional per-feature frequency tuning formatted as `namespace:placed_feature=multiplier`.
- `featureVeinSizeOverrides`: optional per-feature vein size tuning formatted as `namespace:placed_feature=size`.

Built-in vanilla-style profiles make common ores feel abundant and rare ores stay rare: iron defaults to larger and more frequent veins, copper/coal are also large, gold/lapis/redstone are medium, and diamond/emerald remain small clustered veins.

Config changes apply only to newly generated chunks.

## Compatibility Notes

The replacement is dynamic and id-agnostic: vanilla and modded ore features registered in the standard `UNDERGROUND_ORES` step are affected without a hardcoded ore list. Standard Minecraft `OreConfiguration` entries get large-vein clamping. Fully custom modded feature configs are still distance-scaled by frequency, but their internal shape is controlled by that mod's feature implementation.
