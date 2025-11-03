package main;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Player extends Entity {

    GamePanel gp;
    KeyHandler keyH;

    public final int screenX;
    public final int screenY;

    public Player(GamePanel gp, KeyHandler keyH) {
        this.gp = gp;
        this.keyH = keyH;

        // Player stays in the center of the screen
        screenX = gp.screenWidth/2 - (gp.tileSize/2);
        screenY = gp.screenHeight/2 - (gp.tileSize/2);

        // Collision box
        solidArea = new Rectangle();
        solidArea.x = 8;
        solidArea.y = 16;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 32;
        solidArea.height = 32;

        setDefaultValues();
    }

    public void setDefaultValues() {
        worldX = gp.tileSize * 23;
        worldY = gp.tileSize * 21;
        speed = 4;
        direction = "down";
    }

    public void update() {

        if(keyH.upPressed || keyH.downPressed || keyH.leftPressed || keyH.rightPressed) {

            if(keyH.upPressed) {
                direction = "up";
            }
            else if(keyH.downPressed) {
                direction = "down";
            }
            else if(keyH.leftPressed) {
                direction = "left";
            }
            else if(keyH.rightPressed) {
                direction = "right";
            }

            // CHECK TILE COLLISION
            collisionOn = false;
            gp.cChecker.checkTile(this);

            // IF COLLISION IS FALSE, PLAYER CAN MOVE
            if(!collisionOn) {
                switch(direction) {
                    case "up": worldY -= speed; break;
                    case "down": worldY += speed; break;
                    case "left": worldX -= speed; break;
                    case "right": worldX += speed; break;
                }
            }

            spriteCounter++;
            if(spriteCounter > 12) {
                if(spriteNum == 1) {
                    spriteNum = 2;
                }
                else if(spriteNum == 2) {
                    spriteNum = 1;
                }
                spriteCounter = 0;
            }
        }
    }

    public void draw(Graphics2D g2) {

        BufferedImage image = null;
        
        // Draw a simple colored rectangle as the player
        int size = gp.tileSize - 8;
        
        switch(direction) {
            case "up":
                g2.setColor(new Color(100, 150, 255));
                break;
            case "down":
                g2.setColor(new Color(100, 150, 255));
                break;
            case "left":
                g2.setColor(new Color(80, 130, 235));
                break;
            case "right":
                g2.setColor(new Color(80, 130, 235));
                break;
        }
        
        // Draw player body
        g2.fillRoundRect(screenX + 4, screenY + 4, size, size, 10, 10);
        
        // Draw player outline
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(screenX + 4, screenY + 4, size, size, 10, 10);
        
        // Draw direction indicator
        g2.setColor(Color.YELLOW);
        int indicatorSize = 6;
        switch(direction) {
            case "up":
                g2.fillOval(screenX + gp.tileSize/2 - indicatorSize/2, screenY + 8, indicatorSize, indicatorSize);
                break;
            case "down":
                g2.fillOval(screenX + gp.tileSize/2 - indicatorSize/2, screenY + size - 4, indicatorSize, indicatorSize);
                break;
            case "left":
                g2.fillOval(screenX + 8, screenY + gp.tileSize/2 - indicatorSize/2, indicatorSize, indicatorSize);
                break;
            case "right":
                g2.fillOval(screenX + size - 4, screenY + gp.tileSize/2 - indicatorSize/2, indicatorSize, indicatorSize);
                break;
        }
    }
}
