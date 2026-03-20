package PaooGame.Graphics;

import java.awt.image.BufferedImage;
import java.nio.Buffer;

/*! \class public class Assets
    \brief Clasa incarca fiecare element grafic necesar jocului.

    Game assets include tot ce este folosit intr-un joc: imagini, sunete, harti etc.
 */
public class Assets
{
    /// Referinte catre elementele grafice (dale) utilizate in joc.
    public static BufferedImage[][] playerWalk;
    public static BufferedImage[][] playerIdle;
    public static BufferedImage[][] playerRun;
    public static BufferedImage[][] playerAttack;
    public static BufferedImage[][] playerWalkAndAttack;
    public static BufferedImage[][] playerRunAndAttack;
    public static BufferedImage[][] playerHurt;
    public static BufferedImage[][] playerDie;


    //pereti
    public static BufferedImage black_wall;
    //perete din fata
    public static BufferedImage wallBotLeft;
    public static BufferedImage wallBotMid;
    public static BufferedImage wallBotRight;
    public static BufferedImage wallMidLeft;
    public static BufferedImage wallMidMid;
    public static BufferedImage wallMidRight;
    public static BufferedImage wallTopLeft;
    public static BufferedImage wallTopMid;
    public static BufferedImage wallTopRight;
    //perete laterala
    public static BufferedImage wallLeft;
    public static BufferedImage wallRight;
    //perete spate
    public static BufferedImage wallBackLeft;
    public static BufferedImage wallBackMid;
    public static BufferedImage wallBackRight;
    //colturi pereti exteriori
    public static BufferedImage wallCornerNW;
    public static BufferedImage wallCornerNE;
    public static BufferedImage wallCornerSW;
    public static BufferedImage wallCornerSE;
    public static BufferedImage wallNE;
    public static BufferedImage wallNW;


    public static BufferedImage openedGate;
    public static BufferedImage closedGate;
    public static BufferedImage floor_s;
    public static BufferedImage stairs;
    public static BufferedImage stairsR;


    // Metodă ajutătoare pentru a extrage un șir de cadre de pe un anumit rând
    private static BufferedImage[] getAnimationRow(SpriteSheet sheet, int row, int count) {
        BufferedImage[] frames = new BufferedImage[count];
        for(int i = 0; i < count; i++) {
            frames[i] = sheet.crop(i, row);
        }
        return frames;


    }

    public static void Init()
    {


        SpriteSheet walls_floor = new SpriteSheet(ImageLoader.LoadImage("/textures/DungeonTexture/walls_floor.png"), 16 ,16 );

        SpriteSheet walkSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Walk_with_shadow.png"),64,64);
        SpriteSheet idleSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Idle_with_shadow.png"),64,64);
        SpriteSheet runSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Run_with_shadow.png"),64,64);
        SpriteSheet attackSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_attack_with_shadow.png"),64,64);
        SpriteSheet walkAndAttackSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Walk_Attack_with_shadow.png"),64,64);
        SpriteSheet runAndAttackSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Run_Attack_with_shadow.png"),64,64);
        SpriteSheet hurtSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Hurt_with_shadow.png"),64,64);
        SpriteSheet dieSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Death_with_shadow.png"),64,64);

        // Fiecare animație are 6 cadre
        playerWalk = new BufferedImage[4][];
        playerWalk[0] = getAnimationRow(walkSheet, 0, 6);  // Jos - 6 cadre
        playerWalk[1] = getAnimationRow(walkSheet, 1, 6);  // Stânga - 6 cadre
        playerWalk[2] = getAnimationRow(walkSheet, 2, 6); // Dreapta - 6 cadre
        playerWalk[3] = getAnimationRow(walkSheet, 3, 6); // Sus - 6 cadre

        playerRun = new BufferedImage[4][];
        playerRun[0] = getAnimationRow(runSheet, 0, 8);
        playerRun[1] = getAnimationRow(runSheet, 1, 8);
        playerRun[2] = getAnimationRow(runSheet, 2, 8);
        playerRun[3] = getAnimationRow(runSheet, 3, 8);

        playerIdle = new BufferedImage[4][];
        playerIdle[0] = getAnimationRow(idleSheet, 0, 12);
        playerIdle[1] = getAnimationRow(idleSheet, 1, 12);
        playerIdle[2] = getAnimationRow(idleSheet, 2, 12);
        playerIdle[3] = getAnimationRow(idleSheet, 3, 4);

        playerAttack = new BufferedImage[4][];
        playerAttack[0] = getAnimationRow(attackSheet, 0, 8);
        playerAttack[1] = getAnimationRow(attackSheet, 1, 8);
        playerAttack[2] = getAnimationRow(attackSheet, 2, 8);
        playerAttack[3] = getAnimationRow(attackSheet, 3, 8);

        playerWalkAndAttack = new BufferedImage[4][];
        playerWalkAndAttack[0] = getAnimationRow(walkAndAttackSheet, 0, 6);
        playerWalkAndAttack[1] = getAnimationRow(walkAndAttackSheet, 1, 6);
        playerWalkAndAttack[2] = getAnimationRow(walkAndAttackSheet, 2, 6);
        playerWalkAndAttack[3] = getAnimationRow(walkAndAttackSheet, 3, 6);

        playerRunAndAttack = new BufferedImage[4][];
        playerRunAndAttack[0] = getAnimationRow(runAndAttackSheet, 0, 8);
        playerRunAndAttack[1] = getAnimationRow(runAndAttackSheet, 1, 8);
        playerRunAndAttack[2] = getAnimationRow(runAndAttackSheet, 2, 8);
        playerRunAndAttack[3] = getAnimationRow(runAndAttackSheet, 3, 8);

        playerHurt = new BufferedImage[4][];
        playerHurt[0] = getAnimationRow(hurtSheet, 0, 5);
        playerHurt[1] = getAnimationRow(hurtSheet, 1, 5);
        playerHurt[2] = getAnimationRow(hurtSheet, 2, 5);
        playerHurt[3] = getAnimationRow(hurtSheet, 3, 5);

        playerDie = new BufferedImage[4][];
        playerDie[0] = getAnimationRow(dieSheet, 0, 7);
        playerDie[1] = getAnimationRow(dieSheet, 1, 7);
        playerDie[2] = getAnimationRow(dieSheet, 2, 7);
        playerDie[3] = getAnimationRow(dieSheet, 3, 7);


        floor_s = walls_floor.crop(1,6);
        stairs = walls_floor.crop(10,8);
        stairsR = walls_floor.crop(12,8);

        //pereti
        black_wall = walls_floor.crop(1,1);

        wallBotLeft = walls_floor.crop(0,4);
        wallBotMid = walls_floor.crop(1,4);
        wallBotRight = walls_floor.crop(2,4);

        wallMidLeft = walls_floor.crop(0, 3);
        wallMidMid = walls_floor.crop(1, 3);
        wallMidRight = walls_floor.crop(2, 3);

        wallTopLeft = walls_floor.crop (0,2);
        wallTopMid = walls_floor.crop (1,2);
        wallTopRight = walls_floor.crop (2,2);

        wallLeft = walls_floor.crop(0,1);
        wallRight = walls_floor.crop(2,1);

        wallBackLeft = walls_floor.crop(0,0);
        wallBackMid = walls_floor.crop(1,0);
        wallBackRight = walls_floor.crop(2,0);

        wallCornerNW = walls_floor.crop(3,0);
        wallCornerNE = walls_floor.crop(5,0);
        wallCornerSW = walls_floor.crop(3,3);
        wallCornerSE = walls_floor.crop(5,3);
        wallNW = walls_floor.crop(3,1);
        wallNE = walls_floor.crop(5,1);






        closedGate = walls_floor.crop(7,21,2,2);
        openedGate = walls_floor.crop(3,21,2,2);
    }
}
