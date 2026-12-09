package com.tictactoe.service;

import com.tictactoe.entity.Game;
import com.tictactoe.entity.GameMove;
import com.tictactoe.repository.GameMoveRepository;
import com.tictactoe.repository.GameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameService {

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameMoveRepository gameMoveRepository;

    public Game newGame() {
        Game game = new Game();
        game.setStatus("IN_PROGRESS");
        game.setCurrentPlayer("X"); // Player 1 (X) always starts
        return gameRepository.save(game);
    }

    public Game getGame(Long id) {
        return gameRepository.findById(id).orElse(null);
    }

    public List<GameMove> getMoves(Long gameId) {
        return gameMoveRepository.findMovesOfGame(gameId);
    }

    public Game makeMove(Long gameId, int x, int y) {
        Game game = gameRepository.findById(gameId).orElse(null);
        if (game == null) {
            throw new RuntimeException("Game not found");
        }
        if (!game.getStatus().equals("IN_PROGRESS")) {
            throw new RuntimeException("This game is already over. Start a new game.");
        }
        if (x < 0 || x > 2 || y < 0 || y > 2) {
            throw new RuntimeException("x and y must be between 0 and 2");
        }

        List<GameMove> moves = gameMoveRepository.findMovesOfGame(gameId);
        for (GameMove m : moves) {
            if (m.getX() == x && m.getY() == y) {
                throw new RuntimeException("That square is already taken");
            }
        }

        // save the move as a row with its x and y coordinates
        String player = game.getCurrentPlayer();
        GameMove move = new GameMove();
        move.setGameId(gameId);
        move.setX(x);
        move.setY(y);
        move.setPlayer(player);
        gameMoveRepository.save(move);
        moves.add(move);

        // put every saved move on a 3x3 board, then look for three in a row
        String[][] board = new String[3][3];
        for (GameMove m : moves) {
            board[m.getX()][m.getY()] = m.getPlayer();
        }

        if (hasWon(board, player)) {
            game.setStatus(player + "_WON"); // X_WON or O_WON
        } else if (moves.size() == 9) {
            game.setStatus("DRAW");
        } else {
            game.setCurrentPlayer(player.equals("X") ? "O" : "X");
        }
        return gameRepository.save(game);
    }

    // Three squares in a row for one player.
    // The coordinates are written as xy, for example 00 01 02 is the top row.
    private boolean hasWon(String[][] b, String p) {
        for (int i = 0; i < 3; i++) {
            // row: i0 i1 i2   (00 01 02, 10 11 12, 20 21 22)
            if (p.equals(b[i][0]) && p.equals(b[i][1]) && p.equals(b[i][2])) {
                return true;
            }
            // column: 0i 1i 2i   (00 10 20, 01 11 21, 02 12 22)
            if (p.equals(b[0][i]) && p.equals(b[1][i]) && p.equals(b[2][i])) {
                return true;
            }
        }
        // diagonal: 00 11 22
        if (p.equals(b[0][0]) && p.equals(b[1][1]) && p.equals(b[2][2])) {
            return true;
        }
        // diagonal: 20 11 02
        if (p.equals(b[2][0]) && p.equals(b[1][1]) && p.equals(b[0][2])) {
            return true;
        }
        return false;
    }
}
