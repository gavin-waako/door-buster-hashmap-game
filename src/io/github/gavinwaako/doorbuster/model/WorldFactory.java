package io.github.gavinwaako.doorbuster.model;

import io.github.gavinwaako.doorbuster.config.GameSettings;

public final class WorldFactory {
     private WorldFactory() { }

     public static World createDefaultWorld() {

         // Create object to store default world
         World world = new World();

         world.addRoom(new Chamber("Start Room"));
         world.addRoom(new Chamber("Gold Room"));
         world.addRoom(new Chamber("Food Room"));
         world.addRoom(new Chamber("Fire Hall"));
         world.addRoom(new Chamber("Treasury"));
         world.addRoom(new Chamber("Garden"));
         world.connect("Start Room", Direction.WEST, "Gold Room");
         world.connect("Gold Room", Direction.WEST, "Food Room");
         world.connect("Start Room", Direction.SOUTH, "Treasury");
         world.connect("Gold Room", Direction.SOUTH, "Fire Hall");
         world.connect("Food Room", Direction.SOUTH, "Garden");
         world.connect("Garden", Direction.EAST, "Fire Hall");
         world.connect("Fire Hall", Direction.EAST, "Treasury");

         // Inside gold room, place coins only
         Chamber gold = world.getChamber("Gold Room");
         gold.placeItem(2, 2, Item.COIN);
         gold.placeItem(7, 7, Item.COIN);
         gold.placeItem(2, 7, Item.COIN);

         world.setCurrentRoom(GameSettings.START_ROOM);

         // Inside start room, place one coin to get going
         Chamber start = world.getChamber("Start Room");
         start.placeItem(6, 2, Item.COIN);

         // Inside food room, place food only
         Chamber food = world.getChamber("Food Room");
         food.placeItem(3, 3, Item.FOOD);
         food.placeItem(6, 6, Item.FOOD);

         // Inside fire room
         // Place hazards guarding one coin
         // Player can only reach it safely from below
         Chamber fire = world.getChamber("Fire Hall");
         fire.placeItem(5, 5, Item.COIN);
         fire.placeItem(4, 5, Item.HAZARD);
         fire.placeItem(6, 5, Item.HAZARD);
         fire.placeItem(5, 4, Item.HAZARD);
         fire.placeItem(2, 2, Item.HAZARD);
         fire.placeItem(7, 7, Item.HAZARD);

         // Inside treasury, place lots of coins, but also fire
         Chamber treasury = world.getChamber("Treasury");
         treasury.placeItem(2, 2, Item.COIN);
         treasury.placeItem(7, 2, Item.COIN);
         treasury.placeItem(7, 7, Item.COIN);
         treasury.placeItem(4, 6, Item.HAZARD);
         treasury.placeItem(5, 6, Item.HAZARD);
         treasury.placeItem(2, 5, Item.HAZARD);

         // Inside the garden, place a bit of both food and coins
         Chamber garden = world.getChamber("Garden");
         garden.placeItem(3, 6, Item.FOOD);
         garden.placeItem(6, 3, Item.COIN);

         // return world
         return world;
     }
 }










