# RoboRally AI Heuristic

This document describes the heuristic algorithm used by the RoboRally AI to make intelligent decisions during gameplay.

## Overview

The `Heuristic` class implements the `IHeuristic` interface and provides strategic decision-making capabilities for the
RoboRally AI. The primary goal is to guide the robot through checkpoints in the correct sequence while avoiding
obstacles and hazards.

## Core Features

### 1. Dynamic Checkpoint Targeting

The heuristic now supports **dynamic checkpoint progression** during card sequence simulation:

- Starts by targeting the next unvisited checkpoint
- When a checkpoint is reached during simulation, **automatically switches** to target the following checkpoint
- Continues this process for multi-checkpoint sequences within a single turn

### 2. Collision Detection

Comprehensive collision checking that accounts for:

- **Walls**: Checks both current and target tiles for blocking walls
- **Pits**: Prevents movement into pit tiles
- **Board boundaries**: Ensures the robot stays within the game board
- **Directional movement**: Handles both forward and backward movement

### 3. Board Element Simulation

The heuristic simulates the effects of various board elements:

- **Conveyor Belts**: Simulates automatic movement
- **Gears**: Accounts for clockwise/counterclockwise rotation
- **Corner Conveyors**: Handles direction changes on curved conveyor belts

### 4. Graceful Again Card Handling

Suppresses again as a first card and allows it only after other cards have been played.

## Main Methods

### `selectAndRankCards()`

The primary method with two variants:

#### Variant 1: Greedy Branching Algorithm (Recommended)

```java
public List<CardType> selectAndRankCards(List<CardType> availableCards, Board board,
                                         Position position, Direction direction,
                                         int targetNumber, int reachedCheckpoints, int depth)
```

- Uses a **greedy branching approach** with configurable depth
- Recursively finds optimal card combinations
- Updates virtual position after each card selection
- More efficient for complex scenarios

#### Variant 2: Exhaustive Permutation Search

```java
public List<CardType> selectAndRankCards(List<CardType> availableCards, Board board,
                                         Position position, Direction direction,
                                         int targetNumber, int reachedCheckpoints)
```

- Generates all possible permutations up to a limit
- Simulates each permutation completely
- **Key Enhancement**: Dynamic checkpoint targeting during simulation

## Key Improvements

### Dynamic Checkpoint Progression

The major enhancement allows the AI to:

1. **Track checkpoint progress** during card sequence simulation
2. **Automatically update targets** when checkpoints are reached
3. **Score combinations** that reach multiple checkpoints in one turn
4. **Prioritize sequences** that make meaningful progress

### Scoring System

The heuristic uses an adjusted distance calculation:

```java
int adjustedDistance = newDistance - bonusForCheckpoints;
int bonusForCheckpoints = (currentReachedCheckpoints - reachedCheckpoints) * 1000;
```

- Base score: Manhattan distance to current target checkpoint
- **Massive bonus** (1000 points per checkpoint) for reaching checkpoints
- Ensures checkpoint-reaching sequences are highly prioritized

### Checkpoint Detection Logic

The algorithm checks for checkpoints at two critical points:

1. **After movement cards**: Direct movement to checkpoint tiles
2. **After board elements**: Conveyor belts or gears that move the robot to checkpoints

## Algorithm Flow

### 1. Initial Setup

- Find the next unvisited checkpoint
- Calculate initial distance to target
- Generate card permutations (limited for performance)

### 2. Simulation Loop

For each card permutation:

```
For each card in permutation:
  1. Apply card effect (movement/rotation)
  2. Check if checkpoint reached → Update target if so
  3. Apply board elements (conveyors, gears)
  4. Check again if checkpoint reached → Update target if so
  5. Continue with next card
```

### 3. Scoring and Selection

- Calculate final distance to current target
- Apply checkpoint bonus for any checkpoints reached
- Select the permutation with the best adjusted score

## Usage Examples

### Basic Usage (via Robot interface)

```java
Heuristic heuristic = new Heuristic();
List<CardType> selectedCards = heuristic.selectAndRankCards(
        availableCards, board, robot, numberOfCards
);
```

### Advanced Usage with Custom Parameters

```java
List<CardType> selectedCards = heuristic.selectAndRankCards(
        availableCards, board, position, direction,
        targetNumber, reachedCheckpoints, searchDepth
);
```

## Performance Considerations

- **Permutation Limit**: Maximum 5 permutations to avoid exponential complexity
- **Depth Control**: Configurable search depth for the greedy algorithm
- **Early Termination**: Falls back to random selection if heuristic fails
- **Exception Handling**: Robust error handling with fallback mechanisms

## Spawn Point Selection

The heuristic also provides spawn point selection:

```java
public Position selectBestAvailableSpawnPoint(Board board, List<Position> availablePositions)
```

- Selects the spawn point closest to the first checkpoint
- Minimizes initial distance to start the race efficiently

## Future Enhancements

Potential areas for improvement:

1. **Multi-turn planning**: Look ahead beyond current turn
2. **Opponent consideration**: Account for other robots' positions
3. **Risk assessment**: Evaluate probability of successful moves
4. **Path optimization**: Find optimal routes considering board layout

## Error Handling

The heuristic includes comprehensive error handling:

- **Null checks** for missing checkpoints or positions
- **Bounds checking** for board boundaries
- **Fallback mechanisms** to random selection when heuristic fails
- **Exception catching** with logging for debugging

## Dependencies

The heuristic depends on:

- `CardHeuristicMap`: Maps card types to movement/rotation values
- `Board` and related classes: Game board representation
- `Position` and `Direction`: Coordinate and orientation system
- Various `Layer` classes: Board element representations (walls, pits, etc.)
