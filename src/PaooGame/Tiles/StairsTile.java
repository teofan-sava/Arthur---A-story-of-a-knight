package PaooGame.Tiles;
import PaooGame.Graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;

public class StairsTile extends Tile {
    public StairsTile(BufferedImage texture, int id) {
        super(texture, id);
    }

    @Override
    public boolean IsStairs() {
        return true;
    }

    @Override
    public boolean IsSolidAt(float relativeX, float relativeY) {
    int margin = 5;


    if (relativeX < margin || relativeX > (TILE_WIDTH - margin)) {
        return true;
    }
    return false;
}


    @Override
    public void Draw(Graphics g, int x, int y) {

        super.Draw(g, x, y);
        //verificam daca avem coliziunea cum trebuie
        int margin = 9;

        g.setColor(new Color(255, 0, 0, 127));

        g.fillRect(x, y, margin, Tile.TILE_HEIGHT);

        g.fillRect(x + Tile.TILE_WIDTH - margin, y, margin, Tile.TILE_HEIGHT);
    }
}