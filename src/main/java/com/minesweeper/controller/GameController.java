package com.minesweeper.controller;

import com.pandateam.minesweeper.data.SysData;
import com.pandateam.minesweeper.model.board.BoardPosition;
import com.pandateam.minesweeper.model.board.Difficulty;
import com.pandateam.minesweeper.model.board.FlagSummary;
import com.pandateam.minesweeper.model.board.GameBoard;
import com.pandateam.minesweeper.model.board.RevealSummary;
import com.pandateam.minesweeper.model.history.GameHistoryEntry;
import com.pandateam.minesweeper.model.player.Player;
import com.pandateam.minesweeper.model.question.QuestionDifficulty;
import com.pandateam.minesweeper.model.tile.QuestionTile;
import com.pandateam.minesweeper.model.tile.SurpriseTile;
import com.pandateam.minesweeper.model.tile.Tile;
import com.pandateam.minesweeper.score.ScoreLifeManager;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Controller class for handling game logic and user interactions
 */
    public class GameController {
        private final Difficulty difficulty;
        private final ScoreLifeManager economy;
        private final List<Player> players;
        private final Random random;
        private final SysData sysData;
        private int activePlayerIndex;
        private boolean gameOver;

        private GameController(Difficulty difficulty, List<Player> players, ScoreLifeManager economy, Random random,
                               SysData sysData) {
            this.difficulty = difficulty;
            this.players = players;
            this.economy = economy;
            this.random = random;
            this.sysData = sysData;
        }

        public static Builder builder() {
            return new Builder();
        }

        public Player getActivePlayer() {
            return players.get(activePlayerIndex);
        }

        public Player getPlayer(int index) {
            return players.get(index);
        }

        public int getPlayerCount() {
            return players.size();
        }

        public Difficulty getDifficulty() {
            return difficulty;
        }

        public ScoreLifeManager getEconomy() {
            return economy;
        }

        public Random random() {
            return random;
        }

        public int activationCost() {
            return difficulty.activationCost();
        }

        public boolean canAffordActivation() {
            return economy.score() >= activationCost();
        }

        public boolean isGameOver() {
            return gameOver;
        }

        public int getActivePlayerIndex() {
            return activePlayerIndex;
        }

        public RevealSummary revealTile(BoardPosition position) {
            ensureGameRunning();
            RevealSummary summary = getActivePlayer().board().reveal(position, economy);
            if (!summary.revealedTiles().isEmpty()) {
                evaluateEndConditions();
                if (!gameOver) {
                    advanceTurn();
                }
            }
            return summary;
        }

        public FlagSummary toggleFlag(BoardPosition position) {
            ensureGameRunning();
            FlagSummary summary = getActivePlayer().board().toggleFlag(position, economy);
            if (summary.changed()) {
                evaluateEndConditions();
                if (!gameOver) {
                    advanceTurn();
                }
            }
            return summary;
        }

        public String activateQuestionTile(int playerIndex, BoardPosition position, QuestionDifficulty questionDifficulty,
                                           boolean correctAnswer) {
            Objects.requireNonNull(position, "position");
            Objects.requireNonNull(questionDifficulty, "questionDifficulty");
            ensureGameRunning();
            ensureActivePlayer(playerIndex);
            Player player = requirePlayer(playerIndex);
            QuestionTile tile = requireQuestionTile(player, position);
            ensureTileReady(tile);
            if (!economy.trySpendPoints(activationCost())) {
                throw new IllegalStateException("Not enough points to activate question tile");
            }
            String outcome = applyQuestionOutcome(player.board(), questionDifficulty, correctAnswer);
            tile.consumeActivation();
            evaluateEndConditions();
            if (!gameOver) {
                advanceTurn();
            }
            return outcome;
        }

        public String activateSurpriseTile(int playerIndex, BoardPosition position) {
            Objects.requireNonNull(position, "position");
            ensureGameRunning();
            ensureActivePlayer(playerIndex);
            Player player = requirePlayer(playerIndex);
            SurpriseTile tile = requireSurpriseTile(player, position);
            ensureTileReady(tile);
            if (!economy.trySpendPoints(activationCost())) {
                throw new IllegalStateException("Not enough points to activate surprise tile");
            }
            boolean good = random.nextBoolean();
            int pointsDelta = switch (difficulty) {
                case EASY -> 8;
                case MEDIUM -> 12;
                case HARD -> 16;
            };
            String message;
            if (good) {
                economy.addPoints(pointsDelta);
                economy.addHearts(1);
                message = String.format("Good surprise! +%d points and +1 life.", pointsDelta);
            } else {
                economy.addPoints(-pointsDelta);
                economy.removeHearts(1);
                message = String.format("Bad surprise. -%d points and -1 life.", pointsDelta);
            }
            tile.consumeActivation();
            evaluateEndConditions();
            if (!gameOver) {
                advanceTurn();
            }
            return message;
        }

        private void evaluateEndConditions() {
            if (gameOver) {
                return;
            }
            if (economy.isOutOfHearts()) {
                gameOver = true;
            } else {
                for (Player player : players) {
                    if (player.board().isSolved()) {
                        gameOver = true;
                        break;
                    }
                }
            }
            if (gameOver) {
                handleGameOver();
            }
        }

        private void advanceTurn() {
            activePlayerIndex = (activePlayerIndex + 1) % players.size();
        }

        private void ensureGameRunning() {
            if (gameOver) {
                throw new IllegalStateException("Game is already finished");
            }
        }

        private Player requirePlayer(int index) {
            if (index < 0 || index >= players.size()) {
                throw new IllegalArgumentException("Invalid player index: " + index);
            }
            return players.get(index);
        }

        private void ensureActivePlayer(int playerIndex) {
            if (playerIndex != activePlayerIndex) {
                throw new IllegalStateException("It is not this player's turn");
            }
        }

        private QuestionTile requireQuestionTile(Player player, BoardPosition position) {
            Tile tile = player.board().tileAt(position);
            if (!(tile instanceof QuestionTile questionTile)) {
                throw new IllegalStateException("Tile at " + position + " is not a question tile");
            }
            return questionTile;
        }

        private SurpriseTile requireSurpriseTile(Player player, BoardPosition position) {
            Tile tile = player.board().tileAt(position);
            if (!(tile instanceof SurpriseTile surpriseTile)) {
                throw new IllegalStateException("Tile at " + position + " is not a surprise tile");
            }
            return surpriseTile;
        }

        private void ensureTileReady(Tile tile) {
            if (!tile.isRevealed()) {
                throw new IllegalStateException("Tile must be revealed before activation");
            }
            if (!tile.canActivate()) {
                throw new IllegalStateException("Tile activation was already consumed");
            }
        }

        private String applyQuestionOutcome(GameBoard board, QuestionDifficulty questionDifficulty, boolean correct) {
            return switch (difficulty) {
                case EASY -> applyEasyQuestionOutcome(board, questionDifficulty, correct);
                case MEDIUM -> applyMediumQuestionOutcome(questionDifficulty, correct);
                case HARD -> applyHardQuestionOutcome(questionDifficulty, correct);
            };
        }

        private String applyEasyQuestionOutcome(GameBoard board, QuestionDifficulty questionDifficulty, boolean correct) {
            return switch (questionDifficulty) {
                case EASY -> {
                    if (correct) {
                        economy.addPoints(3);
                        economy.addHearts(1);
                        yield "+3 points and +1 life.";
                    }
                    if (random.nextBoolean()) {
                        economy.addPoints(-3);
                        yield "-3 points.";
                    }
                    yield "No penalty.";
                }
                case INTERMEDIATE -> {
                    if (correct) {
                        economy.addPoints(6);
                        boolean flagged = board.flagRandomHiddenMine(random);
                        if (flagged) {
                            yield "+6 points and a mine was flagged for you.";
                        }
                        yield "+6 points.";
                    }
                    if (random.nextBoolean()) {
                        economy.addPoints(-6);
                        yield "-6 points.";
                    }
                    yield "No penalty.";
                }
                case HARD -> {
                    if (correct) {
                        economy.addPoints(10);
                        boolean revealed = board.revealRandomAreaWithoutScoring(1, random);
                        if (revealed) {
                            yield "+10 points and a 3x3 area was revealed.";
                        }
                        yield "+10 points.";
                    }
                    economy.addPoints(-10);
                    yield "-10 points.";
                }
                case EXPERT -> {
                    if (correct) {
                        economy.addPoints(15);
                        economy.addHearts(2);
                        yield "+15 points and +2 lives.";
                    }
                    economy.addPoints(-15);
                    economy.removeHearts(1);
                    yield "-15 points and -1 life.";
                }
            };
        }

        private String applyMediumQuestionOutcome(QuestionDifficulty questionDifficulty, boolean correct) {
            return switch (questionDifficulty) {
                case EASY -> {
                    if (correct) {
                        economy.addPoints(8);
                        economy.addHearts(1);
                        yield "+8 points and +1 life.";
                    }
                    economy.addPoints(-8);
                    yield "-8 points.";
                }
                case INTERMEDIATE -> {
                    if (correct) {
                        economy.addPoints(10);
                        economy.addHearts(1);
                        yield "+10 points and +1 life.";
                    }
                    if (random.nextBoolean()) {
                        economy.addPoints(-10);
                        economy.removeHearts(1);
                        yield "-10 points and -1 life.";
                    }
                    yield "No penalty.";
                }
                case HARD -> {
                    if (correct) {
                        economy.addPoints(15);
                        economy.addHearts(1);
                        yield "+15 points and +1 life.";
                    }
                    economy.addPoints(-15);
                    economy.removeHearts(1);
                    yield "-15 points and -1 life.";
                }
                case EXPERT -> {
                    if (correct) {
                        economy.addPoints(20);
                        economy.addHearts(2);
                        yield "+20 points and +2 lives.";
                    }
                    economy.addPoints(-20);
                    if (random.nextBoolean()) {
                        economy.removeHearts(1);
                        yield "-20 points and -1 life.";
                    }
                    economy.removeHearts(2);
                    yield "-20 points and -2 lives.";
                }
            };
        }

        private String applyHardQuestionOutcome(QuestionDifficulty questionDifficulty, boolean correct) {
            return switch (questionDifficulty) {
                case EASY -> {
                    if (correct) {
                        economy.addPoints(10);
                        economy.addHearts(1);
                        yield "+10 points and +1 life.";
                    }
                    economy.addPoints(-10);
                    economy.removeHearts(1);
                    yield "-10 points and -1 life.";
                }
                case INTERMEDIATE -> {
                    if (correct) {
                        economy.addPoints(15);
                        if (random.nextBoolean()) {
                            economy.addHearts(1);
                            yield "+15 points and +1 life.";
                        }
                        economy.addHearts(2);
                        yield "+15 points and +2 lives.";
                    }
                    economy.addPoints(-15);
                    if (random.nextBoolean()) {
                        economy.removeHearts(1);
                        yield "-15 points and -1 life.";
                    }
                    economy.removeHearts(2);
                    yield "-15 points and -2 lives.";
                }
                case HARD -> {
                    if (correct) {
                        economy.addPoints(20);
                        economy.addHearts(2);
                        yield "+20 points and +2 lives.";
                    }
                    economy.addPoints(-20);
                    economy.removeHearts(2);
                    yield "-20 points and -2 lives.";
                }
                case EXPERT -> {
                    if (correct) {
                        economy.addPoints(40);
                        economy.addHearts(3);
                        yield "+40 points and +3 lives.";
                    }
                    economy.addPoints(-40);
                    economy.removeHearts(3);
                    yield "-40 points and -3 lives.";
                }
            };
        }

        private void handleGameOver() {
            for (Player player : players) {
                player.board().revealAll();
            }
            if (sysData == null || players.isEmpty()) {
                return;
            }
            String playerOne = players.get(0).name();
            String playerTwo = players.size() > 1 ? players.get(1).name() : "";
            GameHistoryEntry entry = new GameHistoryEntry(
                    LocalDateTime.now(),
                    difficulty,
                    playerOne,
                    playerTwo,
                    economy.score(),
                    economy.hearts());
            try {
                sysData.appendHistory(entry);
            } catch (IOException ex) {
                throw new GamePersistenceException("Failed to save game history", ex);
            }
        }

        public static final class Builder {
            private Difficulty difficulty = Difficulty.EASY;
            private String playerOne = "Player 1";
            private String playerTwo = "Player 2";
            private Random random = new Random();
            private SysData sysData;

            private Builder() {
            }

            public Builder withDifficulty(Difficulty difficulty) {
                this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
                return this;
            }

            public Builder withPlayerNames(String first, String second) {
                this.playerOne = Objects.requireNonNull(first, "first");
                this.playerTwo = Objects.requireNonNull(second, "second");
                return this;
            }

            public Builder withRandom(Random random) {
                this.random = Objects.requireNonNull(random, "random");
                return this;
            }

            public Builder withSysData(SysData sysData) {
                this.sysData = sysData;
                return this;
            }

            public GameManager build() {
                ScoreLifeManager economy = new ScoreLifeManager(difficulty);
                GameBoard boardOne = new GameBoard(difficulty, random);
                GameBoard boardTwo = new GameBoard(difficulty, new Random(random.nextLong()));
                List<Player> players = new ArrayList<>(2);
                players.add(new Player(playerOne, boardOne));
                players.add(new Player(playerTwo, boardTwo));
                return new GameController(difficulty, players, economy, random, sysData);
            }
        }
    }

}

