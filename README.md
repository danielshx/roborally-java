# RoboRally – Multiplayer Board Game in Java

A full-featured networked implementation of the board game *RoboRally* for 2–6 players, built with Java 24, JavaFX, and TCP sockets. Players program their robots with movement cards, navigate a factory floor with conveyor belts, lasers, pits, and checkpoints — and try to avoid getting pushed off the board by other robots.

Developed as a team project at LMU Munich.

## Highlights

- **Full RoboRally rules** — programming phase, activation phase, board elements, damage cards, upgrades, checkpoints, and win conditions
- **Client-server multiplayer** over TCP with JSON-based protocol supporting 2–6 concurrent players
- **JavaFX GUI** with interactive board rendering, card selection, lobby, chat, and end-game screen
- **AI opponent** with multiple switchable heuristic models (Random, Greedy, Non-Greedy, Future Planning)
- **Board engine** with 12+ tile types: conveyor belts, gears, lasers, walls, pits, push panels, checkpoints, energy spaces, and antennas
- **20 card types** including programming cards (Move 1/2/3, Turn, U-Turn, BackUp), damage cards (Spam, Trojan, Virus, Worm), and upgrade cards (Speed, SpamFolder, RearLaser, AdminPrivilege, SandboxRoutine)
- **Collision system** with wall checking, robot pushing, boundary detection, and reboot mechanics
- **170+ Java source files**, ~800KB of source code

## Architecture

```
┌──────────────────────────────────────────────────────┐
│                   Game Server                        │
│  ┌─────────┐  ┌───────────┐  ┌────────────────────┐  │
│  │ Server  │  │  Lobby    │  │       Game          │  │
│  │ (TCP)   │──│ (waiting, │──│ • Board + Tiles     │  │
│  └────┬────┘  │  ready)   │  │ • Deck management   │  │
│       │       └───────────┘  │ • Turn execution     │  │
│  ┌────┴──────┐               │ • Card effects       │  │
│  │  Client   │               │ • Collision/pushing   │  │
│  │  Handler  │──per player── │ • Checkpoint tracking │  │
│  └───────────┘               └────────────────────┘  │
└──────────┬───────────────────────────────────────────┘
           │ TCP (JSON messages)
┌──────────┴───────────────────────────────────────────┐
│              Game Client (JavaFX)                     │
│  ┌──────────────┐  ┌─────────────────────────────┐    │
│  │  Networking  │  │      UI Controllers         │    │
│  │  (Socket +   │  │ • Board rendering           │    │
│  │   Listener)  │  │ • Card selection (drag/drop) │    │
│  └──────────────┘  │ • Lobby + Robot selection    │    │
│                    │ • Chat system                │    │
│  ┌──────────────┐  │ • Damage card selection      │    │
│  │  AI Module   │  │ • Reboot direction chooser   │    │
│  │ (switchable  │  │ • End screen (podium)        │    │
│  │  heuristics) │  └─────────────────────────────┘    │
│  └──────────────┘                                     │
└───────────────────────────────────────────────────────┘
```

## Game Flow

1. **Lobby** — Players connect, choose a robot and username, mark themselves as ready
2. **Map Selection** — Host selects a board map
3. **Setup Phase** — Players choose starting positions on the board
4. **Programming Phase** — Each player draws 9 cards and programs 5 registers by selecting cards
5. **Activation Phase** — Registers are revealed one by one; robots execute their programmed moves in priority order (based on antenna distance)
6. **Board Elements** — Conveyor belts move robots, gears rotate them, lasers deal damage, checkpoints are tracked
7. **Victory** — First player to reach all checkpoints in order wins

## AI System

The AI module supports multiple switchable strategies:

| Model | Strategy |
|-------|----------|
| Random | Picks cards randomly |
| GreedyHeuristic | Evaluates immediate board position |
| NonGreedyHeuristic | Considers broader strategic factors |
| GreedyFuture | Simulates one step ahead greedily |
| Future | Multi-step lookahead planning |

The AI can be switched between models at runtime via the UI.

## Build & Run

### Prerequisites

- Java 24
- Maven

### Build

```bash
mvn clean package
```

### Run

**Start the server:**
```bash
java -jar server.jar
```

**Start a client** (repeat for each player):
```bash
java -jar client.jar
```

The server accepts optional arguments: `java -jar server.jar [minPlayers] [port]`

## Project Structure

```
src/main/java/de/lmu/roborally/
├── server/              Server entry point
├── client/              JavaFX client application
│   ├── ui/              UI controllers (lobby, board, cards, chat, end screen)
│   ├── lib/             Observable values, sound manager, UI framework
│   └── Launcher.java    Client entry point
├── ai/                  AI opponent module
│   ├── models/          Heuristic implementations
│   └── utils/           AI utility functions
├── game/                Core game logic
│   ├── board/           Board, tiles, and map parsing
│   │   ├── Layers/      Tile types (conveyor, laser, wall, pit, gear, ...)
│   │   └── parser/      JSON map file parser
│   ├── cards/           All card implementations (20 types)
│   ├── Game.java        Main game loop and phase management
│   ├── Robot.java       Robot movement, collision, checkpoints
│   ├── Player.java      Player state and deck management
│   └── Deck.java        Card deck with draw/discard/shuffle
├── network/             Networking layer
│   ├── client/          Client-side socket and message dispatch
│   ├── server/          Server-side handlers, lobby, session management
│   └── message/         Protocol definition (30+ message types, payloads)
└── common/              Shared utilities (JSON, directions, positions)
```

## Tech Stack

- **Language**: Java 24
- **GUI**: JavaFX 24 with FXML
- **Build**: Maven
- **Networking**: TCP sockets with JSON (Gson)
- **Logging**: Log4j2
- **Code Generation**: Lombok

## What I Learned

- Designing and implementing a complex multiplayer game protocol with 30+ message types
- Managing shared mutable game state across networked clients
- Building AI heuristics for board game strategy evaluation
- Collision detection and resolution in grid-based environments
- Large-scale Java project architecture with clean separation of concerns
- Team collaboration on a 170+ file codebase with multiple contributors

## License

MIT
