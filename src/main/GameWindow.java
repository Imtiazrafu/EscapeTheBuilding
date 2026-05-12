package main;

import floor.*;
import game.GameState;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {

    private GameState gameState = new GameState();
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    private MenuPanel menuPanel;
    private ThirdFloorPanel thirdFloorPanel;
    private SecondFloorPanel secondFloorPanel;
    private FirstFloorPanel firstFloorPanel;
    private GameOverPanel gameOverPanel;
    private WinPanel winPanel;

    private static final String MENU      = "MENU";
    private static final String FLOOR3    = "FLOOR3";
    private static final String FLOOR2    = "FLOOR2";
    private static final String FLOOR1    = "FLOOR1";
    private static final String GAME_OVER = "GAMEOVER";
    private static final String WIN       = "WIN";

    public GameWindow() {
        setTitle("Escape the Building");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        buildPanels();

        add(mainPanel);
        pack();
        setLocationRelativeTo(null);
        showMenu();
    }

    private void buildPanels() {
        menuPanel = new MenuPanel(this::startGame);

        thirdFloorPanel = new ThirdFloorPanel(gameState, new ThirdFloorPanel.FloorListener() {
            public void onLoseLife(String reason) { handleLoseLife(reason); }
            public void onFloorComplete() { goToFloor2(); }
        });

        secondFloorPanel = new SecondFloorPanel(gameState, new SecondFloorPanel.FloorListener() {
            public void onLoseLife(String reason) { handleLoseLife(reason); }
            public void onFloorComplete() { goToFloor1(); }
        });

        firstFloorPanel = new FirstFloorPanel(gameState, this::handleWin);

        gameOverPanel = new GameOverPanel(this::restartGame);
        winPanel      = new WinPanel(this::restartGame);

        mainPanel.add(menuPanel,        MENU);
        mainPanel.add(thirdFloorPanel,  FLOOR3);
        mainPanel.add(secondFloorPanel, FLOOR2);
        mainPanel.add(firstFloorPanel,  FLOOR1);
        mainPanel.add(gameOverPanel,    GAME_OVER);
        mainPanel.add(winPanel,         WIN);
    }

    private void showMenu() {
        cardLayout.show(mainPanel, MENU);
        menuPanel.requestFocusInWindow();
    }

    private void startGame() {
        gameState.reset();
        thirdFloorPanel.restart(gameState);
        cardLayout.show(mainPanel, FLOOR3);
        thirdFloorPanel.requestFocusInWindow();
    }

    private void handleLoseLife(String reason) {
        gameState.loseLife();
        if (!gameState.isAlive()) {
            cardLayout.show(mainPanel, GAME_OVER);
        } else {
            // Restart same floor
            GameState.Floor floor = gameState.getCurrentFloor();
            if (floor == GameState.Floor.THIRD) {
                thirdFloorPanel.restart(gameState);
                cardLayout.show(mainPanel, FLOOR3);
                thirdFloorPanel.requestFocusInWindow();
            } else if (floor == GameState.Floor.SECOND) {
                secondFloorPanel.restart(gameState);
                cardLayout.show(mainPanel, FLOOR2);
                secondFloorPanel.requestFocusInWindow();
            }
        }
    }

    private void goToFloor2() {
        gameState.setCurrentFloor(GameState.Floor.SECOND);
        secondFloorPanel.restart(gameState);
        cardLayout.show(mainPanel, FLOOR2);
        secondFloorPanel.requestFocusInWindow();
    }

    private void goToFloor1() {
        gameState.setCurrentFloor(GameState.Floor.FIRST);
        cardLayout.show(mainPanel, FLOOR1);
        firstFloorPanel.requestFocusInWindow();
    }

    private void handleWin() {
        cardLayout.show(mainPanel, WIN);
    }

    private void restartGame() {
        startGame();
    }
}