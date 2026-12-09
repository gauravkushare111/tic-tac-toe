package com.tictactoe.repository;

import com.tictactoe.entity.GameMove;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GameMoveRepository extends JpaRepository<GameMove, Long> {

    // JPQL: all moves of one game, in the order they were played
    @Query("SELECT m FROM GameMove m WHERE m.gameId = ?1 ORDER BY m.id")
    List<GameMove> findMovesOfGame(Long gameId);
}
