package com.cvc.batalla_naval.util;

import com.cvc.batalla_naval.model.Board;
import com.cvc.batalla_naval.model.GameModel;
import com.cvc.batalla_naval.model.Player;

public class DebugUtil {

    public static void printBoardState(Player player, String playerName) {
        System.out.println("\n=== " + playerName.toUpperCase() + " BOARD ===");
        Board board = player.getBoard();

        // Imprimir barcos
        System.out.println("Total ships: " + board.getShips().size());
        for (int i = 0; i < board.getShips().size(); i++) {
            System.out.println("Ship " + (i+1) + ": " +
                    board.getShips().get(i).getType() + " at " +
                    board.getShips().get(i).getStart());
        }

        // Imprimir tablero ASCII
        System.out.println("\nBoard layout:");
        for (int y = 0; y < Board.SIZE; y++) {
            for (int x = 0; x < Board.SIZE; x++) {
                com.cvc.batalla_naval.model.Position pos =
                        new com.cvc.batalla_naval.model.Position(x, y);
                if (board.getShipAt(pos) != null) {
                    System.out.print("S ");
                } else {
                    System.out.print(". ");
                }
            }
            System.out.println();
        }
    }

    public static void checkGameState(GameModel gameModel) {
        System.out.println("\n=== GAME STATE CHECK ===");
        System.out.println("Human ships: " +
                gameModel.getHumanPlayer().getBoard().getShips().size());
        System.out.println("Computer ships: " +
                gameModel.getComputerPlayer().getBoard().getShips().size());
        System.out.println("Game over: " + gameModel.isGameOver());
        System.out.println("Human turn: " + gameModel.isHumanTurn());
    }
}