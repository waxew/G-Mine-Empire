# Commercial gameplay rebuild

مرجع عملکردی: Idle Miner Tycoon؛ دارایی‌ها و هویت بصری مستقل.

## Release gates
- Independent persistent mines; switching never resets another mine. Shared wallet, independent production and upgrades; migration preserves legacy progress.
- Independent unlockable floors with direct contextual touch controls, scroll and visible upgrade feedback.
- Worker cycle: extract, carry, deposit; upgrades change cycle duration and payload. Cart and elevator dispatch use actual inventory and explicit loading/travel/unloading states. No phantom workers or cargo.
- Renderer: lifecycle-safe frame scheduling, no touch required to resume, cached scenery, role-specific sprites, measured frame pacing on low-end Android. Target stable 30 FPS minimum on tested devices, 60 where supported.
- Economy: meaningful early milestones, transparent upgrade costs and throughput, offline progress, optional managers, no forced purchases. Balance through simulation and playtests, not arbitrary multipliers.
- UX: fixed currency HUD, contextual floor/lift/market controls, independent mine map, responsive feedback, Persian and English, accessible touch targets.
- Monetization: optional purchases and rewarded ads; no disruptive mid-play ads, preserve signing and existing payment safeguards. Avoid manipulative spending mechanics.
- Release only after migration, conservation, offline equivalence, touch, lifecycle, performance and device playtest gates pass.

## Priority
P0 simulation and save migration; P0 renderer and touch defects; P1 independent mine navigation and contextual UI; P1 original art and feedback; P1 economy playtesting; P2 monetization and store readiness.

This document is a design standard, not evidence of implementation or successful device testing.
