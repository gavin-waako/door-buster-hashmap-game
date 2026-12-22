package io.github.gavinwaako.doorbuster.config;

public class GameSettings {

    // Instance variables
    public static final int PLAYER_START_X = 4;   // starting column
    public static final int PLAYER_START_Y = 4;   // starting row
    public static final String START_ROOM = "Start Room";

    // GAME RULES
    // Defines cells where door begins and ends
    public static final int DOOR_START = 5;
    public static final int DOOR_SPAN = 1;
    public static final int START_HEALTH = 3;
    public static final int MAX_HEALTH = 5;
    public static final int FOOD_HEAL = 1; // health gained per food
    public static final int HAZARD_DAMAGE = 1; // health lost per fire
    public static final int WIN_COINS = 7; // coins needed to win
    public static final int STEP_PRICE_COINS = 2; // cost for single step in coins ...
    public static final int STEPS_PER_PURCHASE = 3; // ... buy 3 steps
    public static final int BASE_STEPS = 40; // budget = BASE_STEPS
    public static final int STEPS_PER_CHAMBER = 15; // + 15 x (doors to the furthest chamber)
    public static final int HUD_HEIGHT = 64; // status bar under the room

    // Moving hazards
    public static final int GHOST_STEP_MS = 1200; // ghost moves 1 cell every 1.2 s
    public static final int FIRE_SPREAD_MS = 6000; // fire spreads 1 cell every 6 s
    public static final int MAX_FIRES_PER_ROOM = 12; // fire stops growing at 12 cells
    public static final int GHOST_NEAR_CELLS = 3; // ghost wails when this close to you

    // Game images
    public static final String IMG_PLAYER = "player";
    public static final String IMG_DOOR = "door";
    public static final String IMG_COIN = "coin";
    public static final String IMG_FOOD = "food";
    public static final String IMG_HAZARD = "hazard";
    public static final String IMG_GHOST = "hazard_ghost";

    // Intro, menu and screens
    public static final String INTRO_GIF = "/images/intro.gif";
    public static final int INTRO_MILLIS = 6000; // the intro GIF is 6 s long
    public static final String SCREEN_INTRO = "intro";
    public static final String SCREEN_MENU = "menu";
    public static final String SCREEN_GAME = "game";
    // Sound effects folder
    public static final String SOUND_FOLDER = "/sounds/";

    // Constructor
    private GameSettings() { }

    // Game window settings
    public static final String WINDOW_TITLE = "Door Buster - 2D Adventure Game";
    public static final int GRID_SIZE = 11; // cells per side (Model uses this)
    public static final int CELL_SIZE = 40; // pixels per cell (View uses this)
    public static final int WINDOW_PIXELS = GRID_SIZE * CELL_SIZE;
}

