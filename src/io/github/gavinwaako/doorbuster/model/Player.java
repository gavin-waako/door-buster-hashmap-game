package io.github.gavinwaako.doorbuster.model;

import io.github.gavinwaako.doorbuster.config.GameSettings;

public class Player {

    // Instance variables
    private int x;
    private int y;
    // Start game with player facing the East (or the right)
    private Direction facing = Direction.EAST;
    private int health = GameSettings.START_HEALTH;
    private int coins = 0;
    private int foodEaten = 0;
    private int stepsLeft = 0;

    // Parameterized constructor
    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;
    }

    // Setters
    public void setPosition(int newX, int newY) {
        this.x = newX;
        this.y = newY;
    }

    // Set player position
    public void face(Direction direction) {
        this.facing = direction;
    }

    public void heal(int amount) {
        health = Math.min(GameSettings.MAX_HEALTH, health + amount); // never above max
    }

    public void damage(int amount) {
        health = Math.max(0, health - amount); // never below 0
    }

    public void addCoin() { coins++; }

    public void addFood() { foodEaten++; }

    public void setSteps(int steps) { stepsLeft = steps; }

    public void addSteps(int steps) { stepsLeft += steps; }

    public void useStep() { if (stepsLeft > 0) stepsLeft--; }

    // Getters
    // Return x coordinate of player position
    public int getX() {
        return x;
    }

    // Return y coordinate of player position
    public int getY() {
        return y;
    }

    // return current direction player is facing
    public Direction getFacing() {
        return facing;
    }

    public boolean spendCoins(int amount) {
        if (coins < amount) {
            return false;
        }
        coins -= amount;
        return true;
    }

    public int getHealth() { return health; }

    public int getCoins() { return coins; }

    public int getFoodEaten() { return foodEaten; }

    public int getStepsLeft() { return stepsLeft; }

}






















