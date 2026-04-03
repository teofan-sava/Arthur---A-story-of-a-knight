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
        int inamiciSpawnati = 0;

        EnemyType[] availableTypes = {EnemyType.ORC_WARRIOR, EnemyType.ORC_BRUTE};

        while (inamiciSpawnati < numarInamici) {
            float randomX = 200 + (float) (Math.random() * 1000);
            float randomY = 200 + (float) (Math.random() * 800);

            // Alegem un inamic la întâmplare din lista de mai sus
            int randomIndex = (int)(Math.random() * availableTypes.length);
            EnemyType typeToSpawn = availableTypes[randomIndex];

            // AICI FOLOSIM FACTORY-UL
            Enemy newEnemy = EnemyFactory.createEnemy(typeToSpawn, game, randomX, randomY);

            // Verificăm coliziunile o singură dată pentru inamicul generat
            if (newEnemy.canMove(randomX, randomY) && !game.isLocationOccupied(newEnemy.getCollisionBounds(0, 0))) {
                entityManager.addEnemy(newEnemy);
                inamiciSpawnati++;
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

