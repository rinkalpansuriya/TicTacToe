# Implementation Plan - Add Player Names

This plan outlines the changes needed to allow players to enter their names before starting a Tic-Tac-Toe game.

## User Review Required

> [!IMPORTANT]
> The player names will be entered directly on the Home Screen. If a name is not entered, it will default to "Player X" and "Player O" (or "Computer").

## Proposed Changes

### [Component] UI Layouts

#### [MODIFY] [activity_home.xml](file:///C:/Users/admin/AndroidStudioProjects/TicTacToe/app/src/main/res/layout/activity_home.xml)
- Add two `EditText` fields for Player 1 and Player 2 names.
- Style them to match the existing design (CardView or simple background).

### [Component] App Logic

#### [MODIFY] [HomeActivity.kt](file:///C:/Users/admin/AndroidStudioProjects/TicTacToe/app/src/main/java/com/example/tictactoe/HomeActivity.kt)
- Retrieve names from the `EditText` fields.
- Pass names to `MainActivity` via `Intent` extras (`player1Name`, `player2Name`).

#### [MODIFY] [MainActivity.kt](file:///C:/Users/admin/AndroidStudioProjects/TicTacToe/app/src/main/java/com/example/tictactoe/MainActivity.kt)
- Receive names from the `Intent`.
- Update `txtTurn` to display the current player's name.
- Update `showWinnerDialog` to display the winner's name.
- Update score labels to use player names if possible (or keep X/O for clarity).

## Verification Plan

### Manual Verification
1. Open the app.
2. Enter "Alice" in Player 1 and "Bob" in Player 2.
3. Click "Play With Friend".
4. Verify that the turn text says "Alice Turn".
5. Play the game and verify the winner dialog says "Alice Wins!" or "Bob Wins!".
6. Repeat for "Play With Computer" and verify Player 1's name is used.
