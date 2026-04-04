package PaooGame.Tiles;

import PaooGame.Graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;

/*! \class public class Tile
    \brief Retine toate dalele intr-un vector si ofera posibilitatea regasirii dupa un id.
 */
public class Tile
{
    private static final int NO_TILES   = 500;
    public static Tile[] tiles          = new Tile[NO_TILES];       /*!< Vector de referinte de tipuri de dale.*/

    public static Tile floor_s_tile = new PodeaTile(79);

    //pereti
    public static Tile black_wall = new WallTile(Assets.black_wall, 14);
    //perete din fata
    public static Tile wallBotLeft = new WallTile(Assets.wallBotLeft,52);
    public static Tile wallBotMid = new WallTile(Assets.wallBotMid,53);
    public static Tile wallBotRight = new WallTile(Assets.wallBotRight,54);
    public static Tile wallMidLeft = new WallTile(Assets.wallMidLeft,39);
    public static Tile wallMidMid = new WallTile(Assets.wallMidMid,40);
    public static Tile wallMidRight = new WallTile(Assets.wallMidRight,41);
    public static Tile wallTopLeft = new WallTile(Assets.wallTopLeft,26);
    public static Tile wallTopMid  = new WallTile(Assets.wallTopMid,27);
    public static Tile wallTopRight  = new WallTile(Assets.wallTopRight,28);
    //perete laterala
    public static Tile wallLeft  = new WallTile(Assets.wallLeft,13);
    public static Tile wallRight  = new WallTile(Assets.wallRight,15);
    //perete spate
    public static Tile wallBackLeft = new WallTile(Assets.wallBackLeft,0);
    public static Tile wallBackMid = new WallTile(Assets.wallBackMid,1);
    public static Tile wallBackRight = new WallTile(Assets.wallBackRight,2);
    //colturi pereti exteriori
    public static Tile wallCornerNW = new WallTile(Assets.wallCornerNW, 3);
    public static Tile wallCornerNE = new WallTile(Assets.wallCornerNE, 5);
    public static Tile wallCornerSW = new WallTile(Assets.wallCornerSW, 42);
    public static Tile wallCornerSE = new WallTile(Assets.wallCornerSE, 44);
    public static Tile walLNW = new WallTile(Assets.wallNW, 16);
    public static Tile walLNE = new WallTile(Assets.wallNE, 18);

    public static Tile RoundedCornerWallLeft = new WallTile(Assets.RoundedCornerWallLeft, 32);
    public static Tile RoundedCornerWallRight = new WallTile(Assets.RoundedCornerWallRight,34);
    public static Tile RoundedCornerWallLeftUp = new WallTile(Assets.RoundedCornerWallLeftUp,19);
    public static Tile RoundedCornerWallRightUp = new WallTile(Assets.RoundedCornerWallRightUp, 21);

    public static Tile Stairs_CornerNW = new HigherFloorTile(Assets.Stairs_CornerNW, 65);
    public static Tile Stairs_CornerNE = new HigherFloorTile(Assets.Stairs_CornerNE, 67);
    public static Tile Stairs_CornerSW = new HigherFloorTile(Assets.Stairs_CornerSW, 91);
    public static Tile Stairs_CornerSE = new HigherFloorTile(Assets.Stairs_CornerSE, 93);
    public static Tile Stairs_SideLeft = new HigherFloorTile(Assets.Stairs_SideLeft, 78);
    public static Tile Stairs_SideRight = new HigherFloorTile(Assets.Stairs_SideRight, 80);
    public static Tile Stairs_SideUp = new HigherFloorTile(Assets.Stairs_SideUp, 66);
    public static Tile Stairs_SideDown = new HigherFloorTile(Assets.Stairs_SideDown, 92);


    public static Tile stairs = new StairsTile(114);

    public static final int TILE_WIDTH  = 48;                       /*!< Latimea unei dale.*/
    public static final int TILE_HEIGHT = 48;                       /*!< Inaltimea unei dale.*/

    protected BufferedImage img;                                    /*!< Imaginea aferenta tipului de dala.*/
    protected final int id;                                         /*!< Id-ul unic aferent tipului de dala.*/

    /*! \fn public Tile(BufferedImage texture, int id)
        \brief Constructorul aferent clasei.

        \param image Imaginea corespunzatoare dalei.
        \param id Id-ul dalei.
     */
    public Tile(BufferedImage image, int idd)
    {
        img = image;
        id = idd;

        tiles[id] = this;
    }

    /*! \fn public void Update()
        \brief Actualizeaza proprietatile dalei.
     */
    public void Update()
    {

    }

    /*! \fn public void Draw(Graphics g, int x, int y)
        \brief Deseneaza in fereastra dala.

        \param g Contextul grafic in care sa se realizeze desenarea
        \param x Coordonata x in cadrul ferestrei unde sa fie desenata dala
        \param y Coordonata y in cadrul ferestrei unde sa fie desenata dala
     */
    public void Draw(Graphics g, int x, int y)
    {
            /// Desenare dala
        g.drawImage(img, x, y, TILE_WIDTH, TILE_HEIGHT, null);
    }

    /*! \fn public boolean IsSolid()
        \brief Returneaza proprietatea de dala solida (supusa coliziunilor) sau nu.
     */
    public boolean IsSolid()
    {
        return false;
    }
    public boolean IsStairs() { return false; }
    public boolean IsSolidAt(float relativeX, float relativeY) {
        return IsSolid();
    }

    /*! \fn public int GetId()
        \brief Returneaza id-ul dalei.
     */
    public int GetId()
    {
        return id;
    }
}
