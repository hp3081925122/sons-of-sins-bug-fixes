**Sons of Sins Bug Fixes** is a non-invasive bug-fix, performance, and compatibility addon for **Sons of Sins**, fixing server crashes, armor-bypass bugs, item dupes, visual glitches, and lag while preserving original gameplay.

## What It Fixes
- **Crashes & Dedicated Server**: Fixes grab-execution server crashes (including PlayerRevive compatibility), dedicated server client-class crashes, tooltip/dimension string crashes, delayed-task leaks, and invincible utility entities blocking `/kill` or void damage.
- **Combat, Griefing & Exploits**: Fixes the armor-bypass damage bug where armor and protection were ignored, fixes Urn/carcass/projectile/portable-bag dupes, protects bedrock and containers from Sin Monsters, prevents tamed mobs attacking allies, and fixes weapon-stealing item loss.
- **Performance & Rendering**: Eliminates per-tick empty GUI packet storms, caches entity/armor models and GUI previews, fixes Remnant Chestplate first-person blocking and missing addon organ texture crashes, and clamps oversized entity tracking ranges.
- **Maps, Tags & Modular Tools**: Adds missing map colors to 22 blocks for Xaero's and vanilla maps, restores solid-block light occlusion, replaces hardcoded pickaxe checks with standard tags, and fills missing enchantable/block/item tags.
- **Loot, JEI & Localization**: Adds standard data-driven entity and chest loot tables with Looting support, removes JEI unknown-category log warnings, and localizes hardcoded tooltips, titles, and messages (`en_us` / `zh_cn` / `fr_fr`).

Most fixes can be toggled individually in `sonsofsinsbugfix-common.toml` and `sonsofsinsbugfix-client.toml`.  
Source Code: https://github.com/hp3081925122/sons-of-sins-bug-fixes

---

**Sons of Sins Bug Fixes（原罪之子 Bug 修复）** 是面向 **原罪之子（Sons of Sins）** 的非侵入式漏洞修复与性能优化补丁模组，在保留原版玩法的前提下修复崩服、无视护甲、刷物漏洞、渲染穿模与卡顿问题。

## 修复内容
- **崩溃与专用服务端安全**：修复抓人处决空指针炸服（解决与倒地复活模组冲突）、专服客户端类崩溃、提示/维度名越界崩溃、延迟队列泄漏，以及无敌功能实体拦截 `/kill` 与虚空伤害的问题。
- **战斗、防破坏与刷物漏洞**：修复护甲与保护附魔完全失效的穿甲 Bug，封堵骨灰坛/躯壳/弹射物/便携容器刷物漏洞，阻止原罪怪拆基岩与容器、驯服血肉造物攻击友军及偷武器丢物问题。
- **性能与客户端渲染**：消除便携界面每刻空包风暴，缓存实体/盔甲模型与界面预览实体，修复遗骸胸甲遮挡第一人称视野与缺失附属器官贴图崩溃，并收敛实体超大追踪半径。
- **地图显示与标准标签**：为 22 个隐形方块补齐地图色（适配 Xaero 与原版地图），恢复血肉方块遮光，将硬编码镐子判定改为标准标签，并补齐缺失的附魔/方块/物品标签。
- **战利品、JEI 与多语言**：补齐支持抢夺附魔的标准生物与箱子战利品表，消除 JEI 未知配方分类警告，并将硬编码提示与界面标题本地化（内置英/简中/法语）。

绝大多数修复项均可在 `sonsofsinsbugfix-common.toml` 与 `sonsofsinsbugfix-client.toml` 中独立开关。  
源码仓库：https://github.com/hp3081925122/sons-of-sins-bug-fixes
