package de.lmu.roborally.client.lib;

/**
 * GameStage is an enum that represents the different stages of the game.
 * It is used to manage the flow of the game and to determine which UI should be displayed.
 */
public enum GameStage {
    Connect, // Initial stage where the client connects to the server
    Login, // Stage for user login
    Select, // Stage for selecting robots
    Lobby, // Lobby stage where players wait for the game to start
    Game, // Main game stage where the game is played
    End, // End stage where the game concludes
    AI // AI stage for AI-controlled games
}
