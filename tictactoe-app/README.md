# Tic Tac Toe (Spring Boot + MySQL + React)

Player 1 is X and Player 2 is O. Every move is saved as a row with x and y coordinates.

## Run the backend
1. Install Java 17 or newer and MySQL, and start MySQL.
2. Open `backend/src/main/resources/application.properties` and set your MySQL username and password.
3. In the `backend` folder run `mvn spring-boot:run`, or open the folder in IntelliJ and run `TicTacToeApplication`.
   The `tictactoedb` database and the `game` and `game_move` tables are created automatically.
   The API runs on http://localhost:8080

## Run the frontend
1. Install Node.js 18 or newer.
2. In the `frontend` folder run `npm install` and then `npm run dev`.
3. Open http://localhost:5173

## How to play
1. Click a square to select it. A faded X or O shows where it would go.
2. Press **Commit move** to save it. You can pick a different square before committing.
3. The turn passes to the other player. The game ends with a win or draw message.
4. Press **New game** to start again.

## Coordinates
x is the row and y is the column, both 0 to 2. The squares are written as xy:

    00 01 02
    10 11 12
    20 21 22

A player wins with a full row (00 01 02), a full column (00 10 20),
or a diagonal (00 11 22 or 20 11 02). If all 9 squares are filled with no winner, it is a draw.

## Database tables
- `game`: id, status (IN_PROGRESS, X_WON, O_WON, DRAW), current_player
- `game_move`: id, game_id, x, y, player

## API
| Method | URL | What it does |
|---|---|---|
| POST | /api/game/new | start a new game |
| GET | /api/game/{id} | get status and whose turn it is |
| GET | /api/game/{id}/moves | list the saved moves |
| POST | /api/game/{id}/move | commit a move, body `{ "x": 0, "y": 2 }` |
