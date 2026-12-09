### Intended gameplay differences compared to the Forge version.
- Hose Pulleys can hold 3 buckets instead of 1.5.
- Placed fluids behave a bit different due to no Fabric Fluid API
- Shortened / Full Number option for Display Links on Smart Observers
  Set to read fluids has been replaced with fluid unit selection.

### Minecraft 26.4 port notes (this branch)
- This is a standalone Fabric port targeting Minecraft 26.4; the old Create Fabric / Registrate / Porting Lib / Flywheel / Ponder Maven setup is not required.
- Flywheel and Ponder are vendored into the client source set (`com.zurrtum.create.client.foundation.render` and `com.zurrtum.create.client.ponder`).
- Iris shader-pack support is disabled in this port (the Iris API now targets `renderpearl.api.pipeline.RenderPipeline`, incompatible with the blaze3d pipelines used here).
- Goggle / schematic / cardboard-helmet HUD overlays degrade gracefully where the 26.4 HUD API no longer provides a `DeltaTracker`.
- A few block models are still missing (train door, belt casing, valve handles, nixie tube, kryppers package) and need asset generation.
- The dedicated-server JAR must not be used as a client JAR; vanilla clients are unsupported.
