package PaooGame.Graphics;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class Assets {
    public static final Map<String, BufferedImage[][]> anims = new HashMap<>();

    public static BufferedImage black_wall;
    public static BufferedImage wallBotLeft, wallBotMid, wallBotRight;
    public static BufferedImage wallMidLeft, wallMidMid, wallMidRight;
    public static BufferedImage wallTopLeft, wallTopMid, wallTopRight;
    public static BufferedImage wallLeft, wallRight;
    public static BufferedImage wallBackLeft, wallBackMid, wallBackRight;
    public static BufferedImage wallCornerNW, wallCornerNE, wallCornerSW, wallCornerSE, wallNE, wallNW;
    public static BufferedImage RoundedCornerWallLeft, RoundedCornerWallLeftUp, RoundedCornerWallRight, RoundedCornerWallRightUp;

    public static BufferedImage openedGate, closedGate, closedSteelGate;
    public static BufferedImage floor_s, stairs;
    public static BufferedImage Stairs_CornerSW, Stairs_CornerSE, Stairs_CornerNW, Stairs_CornerNE;
    public static BufferedImage Stairs_SideUp, Stairs_SideDown, Stairs_SideLeft, Stairs_SideRight;

    public static BufferedImage menuBackground;
    public static BufferedImage unusedWineBarrel, usedWineBarrel, chestClosed, chestOpen, key;

    public static void Init() {
        loadPlayerAnims();
        loadOrc1Anims();
        loadOrc2Anims();
        loadEnvironment();
    }

    private static void loadPlayerAnims() {
        anims.put("PLAYER_WALK", loadAnim("/textures/HeroTexture/Swordsman_lvl3_Walk_with_shadow.png", 4, 6));
        anims.put("PLAYER_RUN", loadAnim("/textures/HeroTexture/Swordsman_lvl3_Run_with_shadow.png", 4, 8));
        anims.put("PLAYER_IDLE", loadCustomAnim("/textures/HeroTexture/Swordsman_lvl3_Idle_with_shadow.png", new int[]{12, 12, 12, 4}));
        anims.put("PLAYER_ATTACK", loadAnim("/textures/HeroTexture/Swordsman_lvl3_attack_with_shadow.png", 4, 8));
        anims.put("PLAYER_WALK_ATTACK", loadAnim("/textures/HeroTexture/Swordsman_lvl3_Walk_Attack_with_shadow.png", 4, 6));
        anims.put("PLAYER_RUN_ATTACK", loadAnim("/textures/HeroTexture/Swordsman_lvl3_Run_Attack_with_shadow.png", 4, 8));
        anims.put("PLAYER_HURT", loadAnim("/textures/HeroTexture/Swordsman_lvl3_Hurt_with_shadow.png", 4, 5));
        anims.put("PLAYER_DIE", loadAnim("/textures/HeroTexture/Swordsman_lvl3_Death_with_shadow.png", 4, 7));
    }

    private static void loadOrc1Anims() {
        anims.put("ORC1_WALK", loadAnim("/textures/OrcsTexture/Orc1/orc1_walk_with_shadow.png", 4, 6));
        anims.put("ORC1_RUN", loadAnim("/textures/OrcsTexture/Orc1/orc1_run_with_shadow.png", 4, 8));
        anims.put("ORC1_IDLE", loadAnim("/textures/OrcsTexture/Orc1/orc1_idle_with_shadow.png", 4, 4));
        anims.put("ORC1_ATTACK", loadAnim("/textures/OrcsTexture/Orc1/orc1_attack_with_shadow.png", 4, 8));
        anims.put("ORC1_WALK_ATTACK", loadAnim("/textures/OrcsTexture/Orc1/orc1_walk_attack_front _with_shadow.png", 4, 6));
        anims.put("ORC1_RUN_ATTACK", loadAnim("/textures/OrcsTexture/Orc1/orc1_run_attack_front_with_shadow.png", 4, 8));
        anims.put("ORC1_HURT", loadAnim("/textures/OrcsTexture/Orc1/orc1_hurt_with_shadow.png", 4, 6));
        anims.put("ORC1_DIE", loadAnim("/textures/OrcsTexture/Orc1/orc1_death_with_shadow.png", 4, 8));
    }

    private static void loadOrc2Anims() {
        anims.put("ORC2_WALK", loadAnim("/textures/OrcsTexture/Orc2/orc2_walk_with_shadow.png", 4, 6));
        anims.put("ORC2_RUN", loadAnim("/textures/OrcsTexture/Orc2/orc2_run_with_shadow.png", 4, 8));
        anims.put("ORC2_IDLE", loadAnim("/textures/OrcsTexture/Orc2/orc2_idle_with_shadow.png", 4, 4));
        anims.put("ORC2_ATTACK", loadAnim("/textures/OrcsTexture/Orc2/orc2_attack_with_shadow.png", 4, 8));
        anims.put("ORC2_WALK_ATTACK", loadAnim("/textures/OrcsTexture/Orc2/orc2_walk_attack_with_shadow.png", 4, 6));
        anims.put("ORC2_RUN_ATTACK", loadAnim("/textures/OrcsTexture/Orc2/orc2_run_attack_with_shadow.png", 4, 8));
        anims.put("ORC2_HURT", loadAnim("/textures/OrcsTexture/Orc2/orc2_hurt_with_shadow.png", 4, 6));
        anims.put("ORC2_DIE", loadAnim("/textures/OrcsTexture/Orc2/orc2_death_with_shadow.png", 4, 8));
    }

    private static void loadEnvironment() {
        SpriteSheet walls_floor = new SpriteSheet(ImageLoader.LoadImage("/textures/DungeonTexture/walls_floor.png"), 16, 16);
        SpriteSheet objects = new SpriteSheet(ImageLoader.LoadImage("/textures/DungeonTexture/Objects.png"), 16, 16);
        SpriteSheet other_object = new SpriteSheet(ImageLoader.LoadImage("/textures/TrapsAndObjectsTexture/Other_objects.png"), 16, 16);

        floor_s = walls_floor.crop(1, 6);
        stairs = walls_floor.crop(10, 8);
        black_wall = walls_floor.crop(1, 1);

        wallBotLeft = walls_floor.crop(0, 4);
        wallBotMid = walls_floor.crop(1, 4);
        wallBotRight = walls_floor.crop(2, 4);
        wallMidLeft = walls_floor.crop(0, 3);
        wallMidMid = walls_floor.crop(1, 3);
        wallMidRight = walls_floor.crop(2, 3);
        wallTopLeft = walls_floor.crop(0, 2);
        wallTopMid = walls_floor.crop(1, 2);
        wallTopRight = walls_floor.crop(2, 2);
        wallLeft = walls_floor.crop(0, 1);
        wallRight = walls_floor.crop(2, 1);
        wallBackLeft = walls_floor.crop(0, 0);
        wallBackMid = walls_floor.crop(1, 0);
        wallBackRight = walls_floor.crop(2, 0);

        wallCornerNW = walls_floor.crop(3, 0);
        wallCornerNE = walls_floor.crop(5, 0);
        wallCornerSW = walls_floor.crop(3, 3);
        wallCornerSE = walls_floor.crop(5, 3);
        wallNW = walls_floor.crop(3, 1);
        wallNE = walls_floor.crop(5, 1);

        RoundedCornerWallLeft = walls_floor.crop(6, 2);
        RoundedCornerWallLeftUp = walls_floor.crop(6, 1);
        RoundedCornerWallRight = walls_floor.crop(8, 2);
        RoundedCornerWallRightUp = walls_floor.crop(8, 1);

        Stairs_CornerNW = walls_floor.crop(0, 5);
        Stairs_CornerNE = walls_floor.crop(2, 5);
        Stairs_CornerSW = walls_floor.crop(0, 7);
        Stairs_CornerSE = walls_floor.crop(2, 7);
        Stairs_SideLeft = walls_floor.crop(0, 6);
        Stairs_SideUp = walls_floor.crop(1, 5);
        Stairs_SideRight = walls_floor.crop(2, 6);
        Stairs_SideDown = walls_floor.crop(1, 7);

        openedGate = walls_floor.crop(3, 21, 2, 2);
        closedGate = walls_floor.crop(7, 21, 2, 2);
        closedSteelGate = walls_floor.crop(5, 21, 2, 2);

        menuBackground = ImageLoader.LoadImage("/textures/BackgroundImageMenu/menu_background.png");

        unusedWineBarrel = other_object.crop(0, 3, 2, 3);
        usedWineBarrel = other_object.crop(2, 3, 2, 3);
        key = objects.crop(3, 0);
        chestClosed = objects.crop(8, 0, 2, 2);
        chestOpen = objects.crop(10, 0, 2, 2);
    }

    // Încarcă o matrice perfect uniformă
    private static BufferedImage[][] loadAnim(String path, int rows, int framesPerRow) {
        SpriteSheet sheet = new SpriteSheet(ImageLoader.LoadImage(path), 64, 64);
        BufferedImage[][] anim = new BufferedImage[rows][framesPerRow];
        for (int r = 0; r < rows; r++) {
            for (int f = 0; f < framesPerRow; f++) {
                anim[r][f] = sheet.crop(f, r);
            }
        }
        return anim;
    }

    // Încarcă o matrice unde rândurile au număr diferit de cadre (ex: IDLE la jucător)
    private static BufferedImage[][] loadCustomAnim(String path, int[] framesPerRow) {
        SpriteSheet sheet = new SpriteSheet(ImageLoader.LoadImage(path), 64, 64);
        BufferedImage[][] anim = new BufferedImage[framesPerRow.length][];
        for (int r = 0; r < framesPerRow.length; r++) {
            anim[r] = new BufferedImage[framesPerRow[r]];
            for (int f = 0; f < framesPerRow[r]; f++) {
                anim[r][f] = sheet.crop(f, r);
            }
        }
        return anim;
    }
}