package main;

import java.awt.*;
import java.io.*;

public class TileManager {

    GamePanel gp;
    public Tile[] tile;
    public int mapTileNum[][];

    public TileManager(GamePanel gp) {
        this.gp = gp;

        tile = new Tile[10];
        mapTileNum = new int[gp.maxWorldCol][gp.maxWorldRow];

        getTileImage();
        loadMap();
    }

    public void getTileImage() {
        // Grass tile
        tile[0] = new Tile();
        tile[0].color = new Color(100, 180, 100);
        tile[0].collision = false;

        // Wall/Building tile
        tile[1] = new Tile();
        tile[1].color = new Color(150, 150, 150);
        tile[1].collision = true;

        // Road tile
        tile[2] = new Tile();
        tile[2].color = new Color(80, 80, 80);
        tile[2].collision = false;

        // Water tile
        tile[3] = new Tile();
        tile[3].color = new Color(80, 120, 200);
        tile[3].collision = true;

        // Sidewalk tile
        tile[4] = new Tile();
        tile[4].color = new Color(200, 200, 200);
        tile[4].collision = false;

        // Building roof tile
        tile[5] = new Tile();
        tile[5].color = new Color(180, 100, 100);
        tile[5].collision = true;
    }

    public void loadMap() {
        // Create a city-like map procedurally
        // 0 = grass, 1 = wall, 2 = road, 3 = water, 4 = sidewalk, 5 = building
        
        // Fill with grass first
        for(int col = 0; col < gp.maxWorldCol; col++) {
            for(int row = 0; row < gp.maxWorldRow; row++) {
                mapTileNum[col][row] = 0;
            }
        }

        // Create buildings (gray blocks)
        createBuilding(5, 5, 8, 6);
        createBuilding(15, 5, 8, 6);
        createBuilding(28, 5, 8, 6);
        createBuilding(5, 15, 8, 6);
        createBuilding(15, 15, 8, 6);
        createBuilding(28, 15, 8, 6);
        createBuilding(5, 25, 8, 6);
        createBuilding(15, 25, 8, 6);
        createBuilding(28, 25, 8, 6);
        createBuilding(28, 35, 8, 6);

        // Create horizontal roads
        createHorizontalRoad(12, 0, gp.maxWorldCol);
        createHorizontalRoad(22, 0, gp.maxWorldCol);
        createHorizontalRoad(32, 0, gp.maxWorldCol);

        // Create vertical roads
        createVerticalRoad(13, 0, gp.maxWorldRow);
        createVerticalRoad(25, 0, gp.maxWorldRow);

        // Create a small water feature (pond/fountain)
        createWater(38, 10, 5, 5);

        // Add some sidewalks around buildings
        addSidewalks();
    }

    private void createBuilding(int startX, int startY, int width, int height) {
        for(int col = startX; col < startX + width && col < gp.maxWorldCol; col++) {
            for(int row = startY; row < startY + height && row < gp.maxWorldRow; row++) {
                if(row == startY) {
                    mapTileNum[col][row] = 5; // Roof
                } else {
                    mapTileNum[col][row] = 1; // Wall
                }
            }
        }
    }

    private void createHorizontalRoad(int row, int startCol, int endCol) {
        for(int col = startCol; col < endCol; col++) {
            mapTileNum[col][row] = 2;
            if(row + 1 < gp.maxWorldRow) mapTileNum[col][row + 1] = 2;
        }
    }

    private void createVerticalRoad(int col, int startRow, int endRow) {
        for(int row = startRow; row < endRow; row++) {
            mapTileNum[col][row] = 2;
            if(col + 1 < gp.maxWorldCol) mapTileNum[col + 1][row] = 2;
        }
    }

    private void createWater(int startX, int startY, int width, int height) {
        for(int col = startX; col < startX + width && col < gp.maxWorldCol; col++) {
            for(int row = startY; row < startY + height && row < gp.maxWorldRow; row++) {
                mapTileNum[col][row] = 3;
            }
        }
    }

    private void addSidewalks() {
        // Add sidewalks next to roads
        for(int col = 0; col < gp.maxWorldCol; col++) {
            for(int row = 0; row < gp.maxWorldRow; row++) {
                if(mapTileNum[col][row] == 2) { // If it's a road
                    // Check adjacent tiles
                    if(col > 0 && mapTileNum[col-1][row] == 0) mapTileNum[col-1][row] = 4;
                    if(col < gp.maxWorldCol-1 && mapTileNum[col+1][row] == 0) mapTileNum[col+1][row] = 4;
                    if(row > 0 && mapTileNum[col][row-1] == 0) mapTileNum[col][row-1] = 4;
                    if(row < gp.maxWorldRow-1 && mapTileNum[col][row+1] == 0) mapTileNum[col][row+1] = 4;
                }
            }
        }
    }

    public void draw(Graphics2D g2) {

        int worldCol = 0;
        int worldRow = 0;

        while(worldCol < gp.maxWorldCol && worldRow < gp.maxWorldRow) {

            int tileNum = mapTileNum[worldCol][worldRow];

            int worldX = worldCol * gp.tileSize;
            int worldY = worldRow * gp.tileSize;
            int screenX = worldX - gp.player.worldX + gp.player.screenX;
            int screenY = worldY - gp.player.worldY + gp.player.screenY;

            // Only draw tiles that are visible on screen (optimization)
            if(worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
               worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
               worldY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
               worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

                g2.setColor(tile[tileNum].color);
                g2.fillRect(screenX, screenY, gp.tileSize, gp.tileSize);

                // Add some detail to tiles
                g2.setColor(new Color(0, 0, 0, 30));
                g2.drawRect(screenX, screenY, gp.tileSize, gp.tileSize);

                // Add extra details for specific tiles
                if(tileNum == 2) { // Road markings
                    g2.setColor(new Color(255, 255, 100, 100));
                    g2.fillRect(screenX + gp.tileSize/2 - 2, screenY, 4, gp.tileSize);
                }
                else if(tileNum == 5) { // Building roof details
                    g2.setColor(new Color(140, 80, 80));
                    g2.fillRect(screenX + 5, screenY + 5, gp.tileSize - 10, gp.tileSize - 10);
                }
            }

            worldCol++;

            if(worldCol == gp.maxWorldCol) {
                worldCol = 0;
                worldRow++;
            }
        }
    }
}
