# Golden Grounds — Mod Design Plan

## Overview
**Golden Grounds** is a comprehensive economy/simulation mod for Minecraft 1.21.11 (Fabric) 
that gives players virtual farming, mining, and trading systems accessible via an in-game 
menu. Built on the **PocketUICore** framework for polished procedural UI with controller 
support, sound effects, screen shake, and haptic feedback.

## Core Systems

### 1. Farming System (Farm Tab)
- **6 crop plots** in a 3×2 grid
- **8 crop types**: Wheat, Carrot, Potato, Beetroot, Melon, Pumpkin, Cocoa, Sugar Cane
- **Actions**: Plant (costs gold), Water (+growth speed), Harvest (earns gold + resources)
- **Season cycle**: Spring → Summer → Autumn → Winter (affects growth rates)
- **Upgrades**: Soil Quality, Irrigation, Fertilizer, Lucky Harvest
- **Auto-features**: Auto-replant, Auto-water (unlockable)
- **Crop Bank**: Harvested crops stored, can be exported as real Minecraft items

### 2. Mining System (Mine Tab)
- **4 mine shafts** with progress bars
- **6 ore types**: Coal, Iron, Copper, Gold, Diamond, Emerald
- **Mining expeditions**: Cost gold, take time, produce ores
- **Depth levels**: Deeper = rarer ores, higher cost
- **Upgrades**: Pickaxe Quality (speed), Mine Depth (ore access), Ore Finder (bonus yields)
- **Special events**: Rare vein discoveries, cave-in risks

### 3. Trading System (Trade Tab)
- **6 virtual villagers** with names and specialties:
  - Farmer (crops ↔ gold), Blacksmith (ores ↔ tools), Librarian (enchantments),
    Merchant (bulk goods), Alchemist (potions), Jeweler (gems ↔ rare items)
- **Trade offers**: 3-4 per villager, rotating periodically
- **Reputation system**: Better trades with higher reputation
- **Special deals**: Limited-time offers at discounts

### 4. Economy
- **Gold** is the universal currency
- **Earning gold**: Harvesting crops, mining ores, trading
- **Spending gold**: Seeds, mining expeditions, trade purchases, upgrades
- **Prestige system**: Reset for permanent multiplier bonuses

## Technical Architecture

### Dependencies
- Minecraft 1.21.11
- Fabric Loader 0.18.4
- Fabric API 0.141.3+1.21.11
- PocketUICore >= 1.5.0 (v1.9.0 used)

### File Structure
```
src/main/java/com/goldengrounds/
├── GoldenGroundsClient.java     — Client entrypoint, keybind, tick handler
├── GoldenGroundsScreen.java     — Main screen with Farm/Mine/Trade tabs
└── (all UI rendered procedurally via PocketUICore)

src/main/resources/
└── fabric.mod.json              — Mod metadata
```

### PocketUICore APIs Used
- **ProceduralRenderer** — All rendering (rects, gradients, shadows, text)
- **DarkPanel** — Scrollable container panels
- **HoverButton** — Interactive buttons with focus ring
- **TextLabel** — Text display with alignment
- **PercentageBar** — Animated progress bars
- **FocusManager** — Keyboard/gamepad navigation with context stacking
- **AnimationTicker** — Smooth eased animations
- **ControllerHandler** — Gamepad input + rumble/haptic feedback
- **UISoundManager** — Click, success, error, celebration sounds
- **ScreenShakeHelper** — Screen shake effects
- **FloatingText** — Toast notifications
- **ObservableState** — Reactive data binding

### Controller Support (Controlify Compatible)
- D-pad navigation between plots/buttons/tabs
- A/X button to confirm actions
- B button to cancel/close
- Haptic rumble on harvest, mine completion, trade
- Focus ring highlights for all interactive elements

### Persistence
- JSON save file (`goldengrounds_save.json`) in Minecraft run directory
- Offline growth catch-up on load
- Background tick for crop growth while menu is closed

## UI Design
- Dark theme matching PocketUICore's GitHub-inspired palette
- Gold accent color for currency displays
- Green for farming, Blue for mining, Purple for trading
- Animated progress bars with easing
- Floating text rewards on harvest/mine completion
- Screen shake on big rewards
- Tab-based navigation with smooth transitions
