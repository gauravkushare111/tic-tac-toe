package com.tictactoe.controller;

import com.tictactoe.dto.MoveRequest;
import com.tictactoe.entity.Game;
import com.tictactoe.entity.GameMove;
import com.tictactoe.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "http://localhost:5173")
public class GameController {

    @Autowired
    private GameService gameService;

    // start a new game
    @PostMapping("/new")
    public Game newGame() {
        return gameService.newGame();
    }

    // get the game status and whose turn it is
    @GetMapping("/{id}")
    public ResponseEntity<Game> getGame(@PathVariable Long id) {
        Game game = gameService.getGame(id);
        if (game == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(game, HttpStatus.OK);
    }

    // get all moves of the game (the rows with x and y)
    @GetMapping("/{id}/moves")
    public List<GameMove> getMoves(@PathVariable Long id) {
        return gameService.getMoves(id);
    }

    // commit a move: { "x": 0, "y": 2 }
    @PostMapping("/{id}/move")
    public ResponseEntity<?> makeMove(@PathVariable Long id, @RequestBody MoveRequest request) {
        try {
            Game game = gameService.makeMove(id, request.getX(), request.getY());
            return new ResponseEntity<>(game, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
