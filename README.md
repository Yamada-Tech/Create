# Create Fabric for Minecraft 26.4

Create is a technology and automation mod for Minecraft. This repository contains a standalone Fabric port intended to run without the legacy Create Fabric, Registrate, Porting Lib, Flywheel, Ponder, and other Maven artifacts listed in the [original README](./README._org.md).

## Status

The Minecraft 26.4 port is still in progress. The dedicated-server JAR builds and has reached the server's `Done` startup message in a test environment. The client source set now compiles, the full `build` produces the client JAR, the client reaches the main menu at runtime, and the dedicated server boots and listens on `:25565`. A client join test and asset generation for a few missing block models remain, so a finished client release and full gameplay have not been verified.

## Requirements

- Minecraft 26.4
- Java 25 or newer
- Fabric Loader (tested with 0.20.1)
- Fabric API (tested with 0.169.2+26.4)

Fabric API is the only mod dependency beyond Fabric Loader. The older list of Maven repositories described dependencies of the upstream published artifact and is not required to install this standalone port.

## Dedicated server

1. Install a Fabric server for Minecraft 26.4 and run it once.
2. Install Fabric API in the server's `mods` folder.
3. Add the Create dedicated-server JAR (`create-fabric-26.4-6.0.9-3-server.jar`) to that folder.
4. Start the server.

The `-server` JAR contains server code only. Do not install it as the client mod.

Pushes and pull requests run the GitHub Actions server build. Pushing a tag beginning with `v` builds and attaches the server JAR to a GitHub prerelease. Because the client port is not complete, these automated releases are explicitly server-only prereleases.

## Client

Players using Create need a modded client with the matching Minecraft version, Fabric Loader, Fabric API, and a client-capable Create JAR in the client's `mods` folder. Use the same Create version on the server and clients. The dedicated-server JAR is not a substitute for the client-capable JAR.

The client build now compiles and the full `build` task produces a client-capable JAR (`create-fabric-26.4-6.0.9-3.jar`) that reaches the main menu at runtime. However, a client join test against the dedicated server and asset generation for a few missing block models are still pending, so the client release is not yet considered complete.

## Vanilla clients

Vanilla clients are not supported. Sending a resource pack to a client does not install a Fabric mod or provide Create's block and entity logic, screens, controls, networking, or custom rendering. This project has no Polymer-based vanilla-client compatibility layer. Supporting vanilla clients would require a separate server-side implementation that represents Create content using vanilla objects, with reduced functionality.

## Addon development

Addons that compile against Create still need access to Create's classes and Fabric API. This repository does not publish a Maven artifact; use a locally built client-capable Create JAR or publish the artifact to a Maven repository available to your addon build. The five legacy repositories are not needed just to install or run this standalone mod.

The original project README, including its historical upstream description and dependency instructions, is preserved in [README._org.md](./README._org.md).
