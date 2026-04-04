package PaooGame.Graphics;

import java.awt.image.BufferedImage;
import java.nio.Buffer;

/*! \class public class Assets
    \brief Clasa incarca fiecare element grafic necesar jocului.

    Game assets include tot ce este folosit intr-un joc: imagini, sunete, harti etc.
 */
public class Assets {
    /// Referinte catre elementele grafice utilizate in joc.

    //Jucătorul
    public static BufferedImage[][] playerWalk;
    public static BufferedImage[][] playerIdle;
    public static BufferedImage[][] playerRun;
    public static BufferedImage[][] playerAttack;
    public static BufferedImage[][] playerWalkAndAttack;
    public static BufferedImage[][] playerRunAndAttack;
    public static BufferedImage[][] playerHurt;
    public static BufferedImage[][] playerDie;

    //Inamicii
    public static BufferedImage[][] orc1Walk;
    public static BufferedImage[][] orc1Idle;
    public static BufferedImage[][] orc1Run;
    public static BufferedImage[][] orc1Attack;
    public static BufferedImage[][] orc1WalkAndAttack;
    public static BufferedImage[][] orc1RunAndAttack;
    public static BufferedImage[][] orc1Hurt;
    public static BufferedImage[][] orc1Die;

    public static BufferedImage[][] orc2Walk;
    public static BufferedImage[][] orc2Idle;
    public static BufferedImage[][] orc2Run;
    public static BufferedImage[][] orc2Attack;
    public static BufferedImage[][] orc2WalkAndAttack;
    public static BufferedImage[][] orc2RunAndAttack;
    public static BufferedImage[][] orc2Hurt;
    public static BufferedImage[][] orc2Die;

    //pereți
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
    //colturi pereți exteriori
    public static BufferedImage wallCornerNW;
    public static BufferedImage wallCornerNE;
    public static BufferedImage wallCornerSW;
    public static BufferedImage wallCornerSE;
    public static BufferedImage wallNE;
    public static BufferedImage wallNW;

    public static BufferedImage RoundedCornerWallLeft;
    public static BufferedImage RoundedCornerWallLeftUp;
    public static BufferedImage RoundedCornerWallRight;
    public static BufferedImage RoundedCornerWallRightUp;

    public static BufferedImage openedGate;
    public static BufferedImage closedGate;
    public static BufferedImage closedSteelGate;

    public static BufferedImage floor_s;
    public static BufferedImage stairs;

    public static BufferedImage Stairs_CornerSW;
    public static BufferedImage Stairs_CornerSE;
    public static BufferedImage Stairs_CornerNW;
    public static BufferedImage Stairs_CornerNE;
    public static BufferedImage Stairs_SideUp;
    public static BufferedImage Stairs_SideDown;
    public static BufferedImage Stairs_SideLeft;
    public static BufferedImage Stairs_SideRight;

    public static BufferedImage btnStart;
    public static BufferedImage btnExit;

    public static BufferedImage unusedWineBarrel;
    public static BufferedImage usedWineBarrel;

    public static BufferedImage chestClosed;
    public static BufferedImage chestOpen;
    public static BufferedImage key;


    // Metodă ajutătoare pentru a extrage un șir de cadre de pe un anumit rând
    private static BufferedImage[] getAnimationRow(SpriteSheet sheet, int row, int count) {
        BufferedImage[] frames = new BufferedImage[count];
        for (int i = 0; i < count; i++) {
            frames[i] = sheet.crop(i, row);
        }
        return frames;
    }

    public static void Init() {
        SpriteSheet walls_floor = new SpriteSheet(ImageLoader.LoadImage("/textures/DungeonTexture/walls_floor.png"), 16, 16);
        SpriteSheet objects = new SpriteSheet(ImageLoader.LoadImage("/textures/DungeonTexture/Objects.png"), 16, 16);
        SpriteSheet other_object = new SpriteSheet(ImageLoader.LoadImage("/textures/TrapsAndObjectsTexture/Other_objects.png"), 16, 16);

        SpriteSheet walkSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Walk_with_shadow.png"), 64, 64);
        SpriteSheet idleSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Idle_with_shadow.png"), 64, 64);
        SpriteSheet runSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Run_with_shadow.png"), 64, 64);
        SpriteSheet attackSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_attack_with_shadow.png"), 64, 64);
        SpriteSheet walkAndAttackSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Walk_Attack_with_shadow.png"), 64, 64);
        SpriteSheet runAndAttackSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Run_Attack_with_shadow.png"), 64, 64);
        SpriteSheet hurtSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Hurt_with_shadow.png"), 64, 64);
        SpriteSheet dieSheet = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroTexture/Swordsman_lvl3_Death_with_shadow.png"), 64, 64);

        SpriteSheet walkOrc1Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc1/orc1_walk_with_shadow.png"), 64, 64);
        SpriteSheet idleOrc1Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc1/orc1_idle_with_shadow.png"), 64, 64);
        SpriteSheet runOrc1Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc1/orc1_run_with_shadow.png"), 64, 64);
        SpriteSheet attackOrc1Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc1/orc1_attack_with_shadow.png"), 64, 64);
        SpriteSheet walkAndAttackOrc1Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc1/orc1_walk_attack_front _with_shadow.png"), 64, 64);
        SpriteSheet runAndAttackOrc1Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc1/orc1_run_attack_front_with_shadow.png"), 64, 64);
        SpriteSheet hurtOrc1Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc1/orc1_hurt_with_shadow.png"), 64, 64);
        SpriteSheet dieOrc1Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc1/orc1_death_with_shadow.png"), 64, 64);

        SpriteSheet walkOrc2Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc2/orc2_walk_with_shadow.png"), 64, 64);
        SpriteSheet idleOrc2Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc2/orc2_idle_with_shadow.png"), 64, 64);
        SpriteSheet runOrc2Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc2/orc2_run_with_shadow.png"), 64, 64);
        SpriteSheet attackOrc2Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc2/orc2_attack_with_shadow.png"), 64, 64);
        SpriteSheet walkAndAttackOrc2Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc2/orc2_walk_attack_with_shadow.png"), 64, 64);
        SpriteSheet runAndAttackOrc2Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc2/orc2_run_attack_with_shadow.png"), 64, 64);
        SpriteSheet hurtOrc2Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc2/orc2_hurt_with_shadow.png"), 64, 64);
        SpriteSheet dieOrc2Sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/OrcsTexture/Orc2/orc2_death_with_shadow.png"), 64, 64);

        /// PLAYER
        playerWalk = new BufferedImage[4][];
        playerWalk[0] = getAnimationRow(walkSheet, 0, 6);   // Jos - 6 cadre
        playerWalk[1] = getAnimationRow(walkSheet, 1, 6);   // Stânga - 6 cadre
        playerWalk[2] = getAnimationRow(walkSheet, 2, 6);   // Dreapta - 6 cadre
        playerWalk[3] = getAnimationRow(walkSheet, 3, 6);   // Sus - 6 cadre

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

        /// ORCS

        /// ORC 1
        orc1Walk = new BufferedImage[4][];
        orc1Walk[0] = getAnimationRow(walkOrc1Sheet, 0, 6); // Jos
        orc1Walk[1] = getAnimationRow(walkOrc1Sheet, 1, 6); // Sus
        orc1Walk[2] = getAnimationRow(walkOrc1Sheet, 2, 6); // Stânga
        orc1Walk[3] = getAnimationRow(walkOrc1Sheet, 3, 6); //Dreapta

        orc1Run = new BufferedImage[4][];
        orc1Run[0] = getAnimationRow(runOrc1Sheet, 0, 8);
        orc1Run[1] = getAnimationRow(runOrc1Sheet, 1, 8);
        orc1Run[2] = getAnimationRow(runOrc1Sheet, 2, 8);
        orc1Run[3] = getAnimationRow(runOrc1Sheet, 3, 8);

        orc1Idle = new BufferedImage[4][];
        orc1Idle[0] = getAnimationRow(idleOrc1Sheet, 0, 4);
        orc1Idle[1] = getAnimationRow(idleOrc1Sheet, 1, 4);
        orc1Idle[2] = getAnimationRow(idleOrc1Sheet, 2, 4);
        orc1Idle[3] = getAnimationRow(idleOrc1Sheet, 3, 4);

        orc1Attack = new BufferedImage[4][];
        orc1Attack[0] = getAnimationRow(attackOrc1Sheet, 0, 8);
        orc1Attack[1] = getAnimationRow(attackOrc1Sheet, 1, 8);
        orc1Attack[2] = getAnimationRow(attackOrc1Sheet, 2, 8);
        orc1Attack[3] = getAnimationRow(attackOrc1Sheet, 3, 8);

        orc1WalkAndAttack = new BufferedImage[4][];
        orc1WalkAndAttack[0] = getAnimationRow(walkAndAttackOrc1Sheet, 0, 6);
        orc1WalkAndAttack[1] = getAnimationRow(walkAndAttackOrc1Sheet, 1, 6);
        orc1WalkAndAttack[2] = getAnimationRow(walkAndAttackOrc1Sheet, 2, 6);
        orc1WalkAndAttack[3] = getAnimationRow(walkAndAttackOrc1Sheet, 3, 6);

        orc1RunAndAttack = new BufferedImage[4][];
        orc1RunAndAttack[0] = getAnimationRow(runAndAttackOrc1Sheet, 0, 8);
        orc1RunAndAttack[1] = getAnimationRow(runAndAttackOrc1Sheet, 1, 8);
        orc1RunAndAttack[2] = getAnimationRow(runAndAttackOrc1Sheet, 2, 8);
        orc1RunAndAttack[3] = getAnimationRow(runAndAttackOrc1Sheet, 3, 8);

        orc1Hurt = new BufferedImage[4][];
        orc1Hurt[0] = getAnimationRow(hurtOrc1Sheet, 0, 6);
        orc1Hurt[1] = getAnimationRow(hurtOrc1Sheet, 1, 6);
        orc1Hurt[2] = getAnimationRow(hurtOrc1Sheet, 2, 6);
        orc1Hurt[3] = getAnimationRow(hurtOrc1Sheet, 3, 6);

        orc1Die = new BufferedImage[4][];
        orc1Die[0] = getAnimationRow(dieOrc1Sheet, 0, 8);
        orc1Die[1] = getAnimationRow(dieOrc1Sheet, 1, 8);
        orc1Die[2] = getAnimationRow(dieOrc1Sheet, 2, 8);
        orc1Die[3] = getAnimationRow(dieOrc1Sheet, 3, 8);

        /// ORC 2
        orc2Walk = new BufferedImage[4][];
        orc2Walk[0] = getAnimationRow(walkOrc2Sheet, 0, 6); // Jos
        orc2Walk[1] = getAnimationRow(walkOrc2Sheet, 1, 6); // Sus
        orc2Walk[2] = getAnimationRow(walkOrc2Sheet, 2, 6); // Stânga
        orc2Walk[3] = getAnimationRow(walkOrc2Sheet, 3, 6); //Dreapta

        orc2Run = new BufferedImage[4][];
        orc2Run[0] = getAnimationRow(runOrc2Sheet, 0, 8);
        orc2Run[1] = getAnimationRow(runOrc2Sheet, 1, 8);
        orc2Run[2] = getAnimationRow(runOrc2Sheet, 2, 8);
        orc2Run[3] = getAnimationRow(runOrc2Sheet, 3, 8);

        orc2Idle = new BufferedImage[4][];
        orc2Idle[0] = getAnimationRow(idleOrc2Sheet, 0, 4);
        orc2Idle[1] = getAnimationRow(idleOrc2Sheet, 1, 4);
        orc2Idle[2] = getAnimationRow(idleOrc2Sheet, 2, 4);
        orc2Idle[3] = getAnimationRow(idleOrc2Sheet, 3, 4);

        orc2Attack = new BufferedImage[4][];
        orc2Attack[0] = getAnimationRow(attackOrc2Sheet, 0, 8);
        orc2Attack[1] = getAnimationRow(attackOrc2Sheet, 1, 8);
        orc2Attack[2] = getAnimationRow(attackOrc2Sheet, 2, 8);
        orc2Attack[3] = getAnimationRow(attackOrc2Sheet, 3, 8);

        orc2WalkAndAttack = new BufferedImage[4][];
        orc2WalkAndAttack[0] = getAnimationRow(walkAndAttackOrc2Sheet, 0, 6);
        orc2WalkAndAttack[1] = getAnimationRow(walkAndAttackOrc2Sheet, 1, 6);
        orc2WalkAndAttack[2] = getAnimationRow(walkAndAttackOrc2Sheet, 2, 6);
        orc2WalkAndAttack[3] = getAnimationRow(walkAndAttackOrc2Sheet, 3, 6);

        orc2RunAndAttack = new BufferedImage[4][];
        orc2RunAndAttack[0] = getAnimationRow(runAndAttackOrc2Sheet, 0, 8);
        orc2RunAndAttack[1] = getAnimationRow(runAndAttackOrc2Sheet, 1, 8);
        orc2RunAndAttack[2] = getAnimationRow(runAndAttackOrc2Sheet, 2, 8);
        orc2RunAndAttack[3] = getAnimationRow(runAndAttackOrc2Sheet, 3, 8);

        orc2Hurt = new BufferedImage[4][];
        orc2Hurt[0] = getAnimationRow(hurtOrc2Sheet, 0, 6);
        orc2Hurt[1] = getAnimationRow(hurtOrc2Sheet, 1, 6);
        orc2Hurt[2] = getAnimationRow(hurtOrc2Sheet, 2, 6);
        orc2Hurt[3] = getAnimationRow(hurtOrc2Sheet, 3, 6);

        orc2Die = new BufferedImage[4][];
        orc2Die[0] = getAnimationRow(dieOrc2Sheet, 0, 8);
        orc2Die[1] = getAnimationRow(dieOrc2Sheet, 1, 8);
        orc2Die[2] = getAnimationRow(dieOrc2Sheet, 2, 8);
        orc2Die[3] = getAnimationRow(dieOrc2Sheet, 3, 8);

        /// OBJECTS
        floor_s = walls_floor.crop(1, 6);
        stairs = walls_floor.crop(10, 8);


        //pereți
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

        closedGate = walls_floor.crop(7, 21, 2, 2);
        openedGate = walls_floor.crop(3, 21, 2, 2);
        closedSteelGate = walls_floor.crop(5, 21, 2, 2);

        btnStart = ImageLoader.LoadImage("/textures/Buttons/PlayButton.png");
        btnExit = ImageLoader.LoadImage("/textures/Buttons/ExitButton.png");

        unusedWineBarrel = other_object.crop(0, 3, 2, 3);
        usedWineBarrel = other_object.crop(2, 3, 2, 3);

        key = objects.crop(3, 0);
        chestClosed = objects.crop(8, 0, 2, 2);
        chestOpen = objects.crop(10, 0, 2, 2);


    }
}
