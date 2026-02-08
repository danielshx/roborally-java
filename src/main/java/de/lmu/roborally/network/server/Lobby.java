package de.lmu.roborally.network.server;

import de.lmu.roborally.game.Game;
import de.lmu.roborally.network.message.MapType;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.log4j.Log4j2;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages lobby and player state.
 * <p>
 * This class oversees all players that joined the lobby and ensures that the {@link Game} is correctly started.<br>
 * It keeps track of the ready statuses of all players and whether a player is AI-controlled or not, while making
 * sure that only the non-AI player that readied up first can select the map to be played on.
 * */
@Log4j2
public class Lobby {

    @Getter
    private final int minPlayer;
    @Getter
    private final int maxPlayer = 6;
    private final Map<Integer, Player> players = new LinkedHashMap<>();
    private final Queue<Integer> readyQueue = new ArrayDeque<>();
    private final SessionRegistry sessionRegistry;
    private final Game game;
    @Getter
    private final List<String> availableMaps = List.of("Dizzy Highway", "Lost Bearings", "Death Trap", "Extra Crispy", "Twister");
    // Used for thread-safe incrementation
    private final AtomicInteger nextClientID = new AtomicInteger(1);
    @Getter
    private int currentPlayerAmount = 0;
    @Setter
    @Getter
    private MapType currentChosenMap;
    @Setter
    @Getter
    private State currentState = State.OPEN;
    @Setter
    @Getter
    private Integer currentMapChooser;

    public Lobby(int minPlayer, SessionRegistry sessionRegistry, Game game) {
        this.minPlayer = minPlayer;
        this.sessionRegistry = sessionRegistry;
        this.game = game;
        this.game.setOnReset(this::resetLobby);
    }

    /**
     * Used by {@link ClientHandler} thread to generate a unique client ID for the newly connected client.
     *
     * @return the uniquely generated client ID
     * */
    public int generateUniqueID() {
        return nextClientID.getAndIncrement(); // thread-safe; guarantees unique clientID's
    }

    /**
     * Adds a player with the specified client ID to the lobby.
     *
     * @param clientID the client ID to be associated with the player
     * @param username the chosen username of the client
     * @param figure the chosen figure of the client
     * @param isAI whether the client is AI-controlled or not
     *
     * @return {@code true} if the player has been successfully added, {@code false} otherwise.
     * */
    public synchronized boolean addPlayer(int clientID, String username, int figure, boolean isAI) {
        if (isFigureChosen(figure) || players.containsKey(clientID)) {
            return false;
        }

        Player newPlayer = new Player(clientID, username, figure, isAI, false);
        players.put(clientID, newPlayer);
        incrementPlayerAmount();
        return true;
    }

    /**
     * Checks if a provided figure has already been chosen by another player.
     *
     * @param figureToCheck the figure to check
     * @return {@code true} if the figure has already been chosen, otherwise {@code false}
     * */
    private boolean isFigureChosen(int figureToCheck) {
        return players.values().stream().anyMatch(player -> player.getFigure() == figureToCheck);
    }

    /**
     * Updates the current map chooser.
     * <p>
     * This method computes the player that is currently allowed the choose the map that the game will be played on.
     * */
    private void updateCurrentMapChooser() {

        if (readyQueue.isEmpty()) {
            currentMapChooser = null;
            return;
        }

        Integer currentHead = readyQueue.peek();

        if (!Objects.equals(currentMapChooser, currentHead)) {
            currentMapChooser = currentHead;
        }
    }

    /**
     * Selects a random {@link MapType} as the game map.
     * <p>
     * This method is used for lobbies that only contain AI players.
     *
     * @return the randomly selected {@link MapType}
     * */
    public MapType selectRandomMap() {
        Random random = new Random();
        MapType[] values = MapType.values();
        return values[random.nextInt(values.length)];
    }

    /**
     * Removes the player with the specified client ID from the lobby.
     *
     * @return {@code true} if the associated player has been successfully removed, {@code false} otherwise.
     * */
    public synchronized boolean removePlayer(int clientID) {
        final Player removedPlayer = players.remove(clientID);

        if (removedPlayer == null) {
            return false;
        }

        decrementPlayerAmount();
        readyQueue.remove(clientID);
        updateCurrentMapChooser();

        // Player has left lobby, so the player that readied up next can choose map
        if (!readyQueue.isEmpty()) {
            sessionRegistry.getSession(readyQueue.peek()).sendMessage(ServerMessageFactory.
                    createSelectMapMessage(availableMaps));
        }

        return true;
    }

    /**
     * Sets the ready status of the player with the specified client ID to true.
     *
     * @param clientID the client ID of the Player
     * @return {@code true} if the status change was successful, otherwise {@code false}
     * */
    public synchronized boolean playerReady(int clientID) {
        if (!readyQueue.contains(clientID)) {
            if (!players.get(clientID).isAI) {
                readyQueue.add(clientID);
                updateCurrentMapChooser();
            }
            players.get(clientID).setReady(true);
            return true;
        } else {
            return false;
        }
    }

    /**
     * Sets the ready status of the player with the specified client ID to false.
     *
     * @param clientID the client ID of the Player
     * @return {@code true} if the status change was successful, otherwise {@code false}
     * */
    public synchronized boolean playerUnready(int clientID) {
        // AI cannot set ready status to false
        if (readyQueue.contains(clientID) && !players.get(clientID).isAI) {

            // Check if player is the current map chooser;
            if (currentMapChooser == clientID) {
                // Reset chosen map
                currentChosenMap = null;
            }

            readyQueue.remove(clientID);
            updateCurrentMapChooser();
            players.get(clientID).setReady(false);

            return true;
        } else {
            return false;
        }
    }

    /**
     * Checks whether all non-AI players currently in the lobby have their ready status set to true.
     *
     * @return {@code true} if all non-Players are ready, {@code false} otherwise
     * */
    public synchronized boolean allPlayersReady() {
        int totalPlayers = players.size();
        int readyPlayers = (int) players.values().stream().filter(Player::isReady).count();

        return totalPlayers >= minPlayer && totalPlayers == readyPlayers;
    }

    /**
     * Checks whether all players currently in the lobby are AI-controlled.
     *
     * @return {@code true} if all non-Players are ready, {@code false} otherwise
     * */
    public synchronized boolean allPlayersAI() {
        return players.values().stream().allMatch(Player::isAI);
    }

    /**
     * Sends the current lobby state to the new player with the specified clientID.
     * <p>
     * This includes sending each player's client ID, username, figure and ready status to the newly joined player.
     *
     * @param clientID the client ID of the newly joined player
     * */
    public synchronized void sendLobbyStateToNewPlayer(int clientID) {
        // Set contain is much faster than Queue contain
        Collection<Player> allLobbyPlayers = players.values();

        for (Player player : allLobbyPlayers) {
            sessionRegistry.getSession(clientID).sendMessage(ServerMessageFactory.
                    createPlayerAddedMessage(player.getClientID(), player.getUsername(), player.getFigure()));

            sessionRegistry.getSession(clientID).sendMessage(ServerMessageFactory.
                    createPlayerStatusMessage(player.getClientID(), player.isReady()));
        }
    }

    /**
     * Sends the state of the new player to all other players currently in the lobby.
     * <p>
     * This includes sending the newly joined player's client ID, username, figure and ready status to all other players.
     *
     * @param clientID the client ID of the newly joined player
     * */
    public synchronized void sendNewPlayerToOtherPlayers(int clientID) {
        Collection<Player> allLobbyPlayers = players.values();
        String newPlayerUsername = players.get(clientID).getUsername();
        int newPlayerFigure = players.get(clientID).getFigure();
        for (Player player : allLobbyPlayers) {
            if (player.getClientID() != clientID) {
                sessionRegistry.getSession(player.getClientID()).sendMessage(ServerMessageFactory.
                        createPlayerAddedMessage(clientID, newPlayerUsername, newPlayerFigure));
                sessionRegistry.getSession(player.getClientID()).sendMessage(ServerMessageFactory.
                        createPlayerStatusMessage(clientID, players.get(clientID).isReady()));
            }
        }
    }


    private void incrementPlayerAmount() {
        this.currentPlayerAmount++;
    }

    private void decrementPlayerAmount() {
        this.currentPlayerAmount--;
    }

    /**
     * Checks whether a player instance has already been created for a client with the specified ID.
     *
     * @param clientID the client ID to check for
     *
     * @return {@code true} if a player with the specified client ID already exists, {@code false} otherwise
     * */
    public boolean playerExists(int clientID) {
        return players.containsKey(clientID);
    }

    /**
     * Resets the lobby state after a game has ended.
     * */
    public void resetLobby() {
        this.currentChosenMap = null;
        this.currentMapChooser = null;
        this.readyQueue.clear();
        // Remove non-AI players
        for (Player player: players.values()) {
            if (!player.isAI()) {
                players.remove(player.getClientID());
            }
        }
        setCurrentState(State.OPEN);
    }

    /**
     * Signals the {@link Game} thread to start the game.
     * */
    public void startGame() {

        this.currentState = State.CLOSED;

        // Add all players currently in the lobby to the game
        for (Player player: players.values()) {
            Game.PlayerAddedEvent event = new Game.PlayerAddedEvent(player.getClientID(), player.getUsername());
            game.submitEvent(event);
        }

        // Start the game
        Game.gameStartetEvent gameStartetEvent = new Game.gameStartetEvent();
        game.submitEvent(gameStartetEvent);

        log.debug("Game started with {} players", players.size());
    }

    // Used to prevent new players from joining the lobby once the game has started as well as starting the game twice
    public enum State {
        OPEN,
        CLOSED
    }

    // Used internally to represent a lobby participants data
    @AllArgsConstructor
    @Getter
    public static class Player {
        private int clientID;
        private String username;
        private int figure;
        private boolean isAI;
        @Setter
        private boolean isReady;
    }
}
