# StageCraft

Live music festival & stage production mod for Minecraft Fabric 1.21.1.

- **Website:** https://mods.korahx.com/stagecraft/
- **Modrinth:** https://modrinth.com/mod/stagecraft-dmx
- **License:** CC BY-NC 4.0

## Features
- **40+ DMX Fixtures & SFX Blocks:** Moving heads, gobo spots, RGB lasers, blinders, sunstrips, kinetic winches, LED dance floors, pyro jets, firework mortars, confetti/streamer/foam blowers, and festival props.
- **100% Standalone FX Desk:** Built-in /stagecraft fx engine and Bedrock-style FOH / DJ Booth GUIs (wave, ave, chill, ainbow, linder, pyro, sparks, confetti).
- **Art-Net (UDP 6454) & Resolume Video (UDP 6455):** Native 13-universe Art-Net receiver (U0–U12) and HD LED video wall receiver. QLC+ (.qxf / .qxw), MagicQ (.csv), and Resolume bridge included in ixtures/ and esolume/.
- **SwapCraft Compatible:** Persists stage origin in world state and cleanly resets client DMX/audio buffers on disconnect.

## Network & Data Disclosure
All DMX (UDP 6454), LED video (UDP 6455), and stage state stays strictly between your server, connected players, and any local lighting/VJ software you choose to point at it — no third-party cloud storage is used. StageCraft includes optional anonymous **opt-out telemetry** (random install UUID, MC/mod version, and aggregate show/FX/playtime counts — no usernames, IPs, or world data), which can be disabled anytime via /stagecraft stats off, the in-game Stats: ON/OFF button, or config/stagecraft_telemetry.json.
