# 2D Mini Escape Room (Java Swing)

A playable 2D single-player escape room built in pure standard Java (`javax.swing` / `java.awt`) with zero external dependencies or asset downloads. Ready to open in **VS Code** or push directly to **GitHub**.

## Current Playable Map
- **Small Airport (3 Linear Rooms)**
  1. **Room 1 — Check-In Lobby:** Inspect the dropped Check-In Memo, Check-In Desk Terminal, Baggage Scale Receipt, and Wall Departure Board to deduce your randomized 4-digit Security Checkpoint Code.
  2. **Room 2 — Security & Baggage Hall:** Read the Maintenance Shift Note, Baggage Routing Chart, and Wall Status Indicator Panel to flip Belt Levers `A`, `B`, `C`, and `D` into the unique valid `UP/DOWN` configuration and release the Concourse Gate mag-lock.
  3. **Room 3 — Boarding Gate & Jetway:** Combine the Wall Gate Sign, Dropped Boarding Pass, and Gate Agent Riddle Log, arm the Podium Override Switch, and enter the 4-character Jetway Override Code to board your plane (**"Flight Boarded — Escaped!"**).

> **Upcoming Maps:** The map menu and `MapDefinition` / `MapRegistry` architecture are prepared for **Police Station** (2 rooms) and **Firehouse** (1 room).

## Controls
- **Arrow Keys** (or `WASD`): Move smoothly around each room
- **Left-Click** or **`E` / `Space`** (when near an object): Inspect clues, read memos/signs, flip levers/switches, and unlock doors
- **Right-Hand HUD:** Live location header, Clue Journal (click any discovered note to re-read at any time), status feedback, and **New Run / Restart** button

## Project Structure
- `src/com/escaperoom/model` — Core entities (`GameState`, `Room`, `Player`, `InteractiveObject`, `ClueObject`, `LeverObject`, `SwitchObject`, `DoorObject`, `JournalEntry`)
- `src/com/escaperoom/puzzles` — Randomized, guaranteed-solvable puzzle generators and validators (`AirportPuzzleGenerator`, `AirportPuzzleConfig`, `KeypadPuzzle`, `LeverBankPuzzle`, `GateOverridePuzzle`, `PuzzleVerificationTest`)
- `src/com/escaperoom/world` — Map catalog & builders (`MapDefinition`, `MapRegistry`, `AirportMapBuilder`)
- `src/com/escaperoom/game` — Loop controller, movement collision, and input tracking (`GameController`, `CollisionSystem`, `InputHandler`)
- `src/com/escaperoom/ui` — Swing screens, 2D canvas renderer, HUD, and modal dialogs (`MainFrame`, `MapSelectPanel`, `GameCanvasPanel`, `HudPanel`, `ClueDialog`, `KeypadDialog`, `VictoryPanel`)

## Build & Run (Terminal)
Requires any standard **JDK 11+** (`javac` and `java` on your `PATH`).

### Windows PowerShell
```powershell
.\build-and-run.ps1
```

### Manual `javac` / `java`
```bash
mkdir -p bin
javac -d bin $(find src -name "*.java")   # macOS/Linux
java -cp bin com.escaperoom.Main
```

### Run Puzzle Verification Test (1,000 random seeds)
```bash
java -cp bin com.escaperoom.puzzles.PuzzleVerificationTest
```
