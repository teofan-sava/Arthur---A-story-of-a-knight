package PaooGame;
import PaooGame.Entities.*;

import java.awt.*;

public class LevelManager {
    private Game game;

    private boolean isTransitioning = false;
    private float transitionAlpha = 0.0f;
    private boolean fadingOut = true;
    private int level;

    public LevelManager(Game game)
    {
        this.game = game;
    }

    public void startTransition(int levelIndex)
    {
        isTransitioning = true;
        fadingOut = true;
        transitionAlpha = 0.0f;
        level = levelIndex;
    }

    public void Update()
    {
        if(!isTransitioning) return;
        float transitionSpeed = 0.02f;

        if(fadingOut)
        {
            transitionAlpha+=transitionSpeed;
            if(transitionAlpha >= 1.0f)
            {
                transitionAlpha = 1.0f;
                fadingOut = false;
                loadLevel();
            }
        }
        else{
            transitionAlpha -=transitionSpeed;
            if(transitionAlpha<=0.0f)
            {
                transitionAlpha = 0.0f;
                isTransitioning = false;
            }
        }
    }
    private void loadLevel()
    {
        game.setCurrentState(Game.GameState.PLAYING);
        game.setCurrentMap(game.getMaps()[level]);

        Player player = game.getPlayer();
        player.setX(200);
        player.setY(200);
        EntityManager entityManager = game.getEntityManager();


        int numarInamici = 10;
        int orciSpawnati = 0;
        while (orciSpawnati < numarInamici) {
            float randomX = (float) (Math.random() * 1000 + 200);
            float randomY = (float) (Math.random() * 800 + 200);
            float randomX2 = (float) (Math.random() * 1000 + 200);
            float randomY2 = (float) (Math.random() * 800 + 200);

            Orc1 testOrc = new Orc1(game, randomX, randomY);
            Orc2 testOrc2 = new Orc2(game, randomX2, randomY2);

            if (testOrc.canMove(randomX, randomY) && !game.isLocationOccupied(testOrc.getCollisionBounds(0, 0))) {
                entityManager.addEnemy(testOrc);
                orciSpawnati++;
            }
            if (testOrc2.canMove(randomX2, randomY2) && !game.isLocationOccupied(testOrc2.getCollisionBounds(0, 0))) {
                entityManager.addEnemy(testOrc2);
                orciSpawnati++;
            }
        }


        game.setGate(new Gate(300, 300));
    }
    public void Draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        if (isTransitioning) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, transitionAlpha));
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, screenWidth, screenHeight);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }
    }

