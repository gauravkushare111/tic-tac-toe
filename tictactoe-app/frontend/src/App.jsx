import { useEffect, useState } from "react";
import { api } from "./api";

// Used only to highlight the winning squares. The backend decides who really won.
const LINES = [
  [[0, 0], [0, 1], [0, 2]],
  [[1, 0], [1, 1], [1, 2]],
  [[2, 0], [2, 1], [2, 2]],
  [[0, 0], [1, 0], [2, 0]],
  [[0, 1], [1, 1], [2, 1]],
  [[0, 2], [1, 2], [2, 2]],
  [[0, 0], [1, 1], [2, 2]],
  [[2, 0], [1, 1], [0, 2]],
];

function findWinningLine(board) {
  for (const line of LINES) {
    const [a, b, c] = line;
    const p = board[a[0]][a[1]];
    if (p && p === board[b[0]][b[1]] && p === board[c[0]][c[1]]) return line;
  }
  return null;
}

const playerName = (symbol) => (symbol === "X" ? "Player 1 (X)" : "Player 2 (O)");

function statusText(game) {
  if (game.status === "X_WON") return "Player 1 (X) wins!";
  if (game.status === "O_WON") return "Player 2 (O) wins!";
  if (game.status === "DRAW") return "It is a draw!";
  return playerName(game.currentPlayer) + " to move";
}

export default function App() {
  const [game, setGame] = useState(null);
  const [moves, setMoves] = useState([]);
  const [selected, setSelected] = useState(null); // { x, y } chosen but not committed yet
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const loadState = async (id) => {
    const [g, m] = await Promise.all([api.getGame(id), api.getMoves(id)]);
    setGame(g);
    setMoves(m);
  };

  const startNewGame = async () => {
    try {
      setError("");
      setSelected(null);
      const g = await api.newGame();
      await loadState(g.id);
    } catch {
      setError("Cannot reach the server. Check that the backend is running on port 8080.");
    }
  };

  useEffect(() => {
    startNewGame();
  }, []);

  const commitMove = async () => {
    if (!selected) return;
    setBusy(true);
    try {
      await api.makeMove(game.id, selected.x, selected.y);
      setSelected(null);
      setError("");
      await loadState(game.id);
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };

  // build the 3x3 board from the saved moves: board[x][y]
  const board = [[null, null, null], [null, null, null], [null, null, null]];
  moves.forEach((m) => {
    board[m.x][m.y] = m.player;
  });

  const over = game ? game.status !== "IN_PROGRESS" : true;
  const winLine = game && (game.status === "X_WON" || game.status === "O_WON") ? findWinningLine(board) : null;

  return (
    <main className="page">
      <h1>Tic Tac Toe</h1>

      {game && (
        <p className={"status " + (over ? "over " + game.status : "turn " + game.currentPlayer)} role="status">
          {statusText(game)}
        </p>
      )}
      {error && <p className="error">{error}</p>}

      <div className="board">
        {[0, 1, 2].map((x) =>
          [0, 1, 2].map((y) => {
            const value = board[x][y];
            const isSelected = selected && selected.x === x && selected.y === y;
            const isWin = winLine && winLine.some((c) => c[0] === x && c[1] === y);
            return (
              <button
                key={x + "-" + y}
                className={"cell" + (isSelected ? " selected" : "") + (isWin ? " win" : "")}
                disabled={!game || !!value || over}
                onClick={() => setSelected({ x, y })}
                aria-label={"Row " + x + ", column " + y}
              >
                {value ? (
                  <span className={"mark " + value}>{value}</span>
                ) : isSelected ? (
                  <span className={"mark ghost " + game.currentPlayer}>{game.currentPlayer}</span>
                ) : (
                  <span className="coord">{x}{y}</span>
                )}
              </button>
            );
          })
        )}
      </div>

      <div className="actions">
        <button className="btn primary" onClick={commitMove} disabled={!selected || over || busy}>
          Commit move
        </button>
        <button className="btn" onClick={startNewGame}>New game</button>
      </div>

      {game && !over && (
        <p className="hint">
          {selected
            ? "Square " + selected.x + selected.y + " selected. Press Commit move to place " + game.currentPlayer + "."
            : "Pick a square, then press Commit move."}
        </p>
      )}

      <section className="history">
        <h2>Moves saved in the database</h2>
        {moves.length === 0 ? (
          <p className="hint">No moves yet.</p>
        ) : (
          <ol>
            {moves.map((m) => (
              <li key={m.id}>
                {playerName(m.player)} at x={m.x}, y={m.y}
              </li>
            ))}
          </ol>
        )}
      </section>
    </main>
  );
}
