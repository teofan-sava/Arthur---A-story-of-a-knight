package PaooGame;

import PaooGame.Entities.*;
import PaooGame.Graphics.FogOfWar;

import java.io.*;
import java.util.ArrayList;
import java.util.Properties;

public class SaveManager {
    private static final String SAVE_FILE = "savegame.properties";

    public static void save(float pX, float pY, int pHealth, int level, ArrayList<Enemy> enemies, FogOfWar fow) {
        Properties props = new Properties();

        // Date Jucător
        props.setProperty("playerX", String.valueOf(pX));
        props.setProperty("playerY", String.valueOf(pY));
        props.setProperty("playerHealth", String.valueOf(pHealth));
        props.setProperty("currentLevel", String.valueOf(level));

        // Date Inamici
        props.setProperty("enemyCount", String.valueOf(enemies.size()));
        for (int i = 0; i < enemies.size(); i++) {
            Enemy e = enemies.get(i);
            // Salvăm tipul (folosim instanceof pentru a ști ce să recreăm la load)
            String type = (e instanceof Orc1) ? "ORC1" : "ORC2";

            props.setProperty("enemy_" + i + "_type", type);
            props.setProperty("enemy_" + i + "_x", String.valueOf(e.getX()));
            props.setProperty("enemy_" + i + "_y", String.valueOf(e.getY()));
        }

        if (fow != null) {
            StringBuilder fogBuilder = new StringBuilder();
            int[][] state = fow.getFogState();

            for (int y = 0; y < fow.getRows(); y++) {
                for (int x = 0; x < fow.getColumns(); x++) {
                    fogBuilder.append(state[x][y]);
                }
            }
            props.setProperty("fogData", fogBuilder.toString());
        }

        try (OutputStream out = new FileOutputStream(SAVE_FILE)) {
            props.store(out, "Game Save Data");
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static Properties load() {
        Properties props = new Properties();
        File file = new File(SAVE_FILE);
        if (!file.exists()) return null;
        try (InputStream in = new FileInputStream(file)) {
            props.load(in);
        } catch (IOException e) { e.printStackTrace(); }
        return props;
    }
}