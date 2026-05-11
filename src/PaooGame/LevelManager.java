package PaooGame;

import PaooGame.Entities.*;
import PaooGame.Entities.Objects.InteractableObjects.Chest;
import PaooGame.Entities.Objects.InteractableObjects.Gate;
import PaooGame.Entities.Objects.InteractableObjects.WineBarrel;
import PaooGame.Graphics.FogOfWar;

import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class LevelManager {
    private Game game;

    private boolean isTransitioning = false;
    private float transitionAlpha = 0.0f;
    private boolean fadingOut = true;
    private int level;

    public LevelManager(Game game) {
        this.game = game;
    }

    public void startTransition(int levelIndex) {
        isTransitioning = true;
        fadingOut = true;
        transitionAlpha = 0.0f;
        level = levelIndex;
        game.getEntityManager().getEnemies().clear();
        if (levelIndex!=0)
            game.getStaticObjects().clear();
        game.resetWine();
        game.setChest(null);
        game.setGate(null);

    }

    public void Update() {
        if (!isTransitioning) return;
        float transitionSpeed = 0.02f;
        if (fadingOut) {
            transitionAlpha += transitionSpeed;
            if (transitionAlpha >= 1.0f) {
                transitionAlpha = 1.0f;
                fadingOut = false;
                loadLevel();
            }
        } else {
            transitionAlpha -= transitionSpeed;
            if (transitionAlpha <= 0.0f) {
                transitionAlpha = 0.0f;
                isTransitioning = false;
            }
        }
    }

    private void loadLevel() {
        game.setCurrentState(Game.GameState.PLAYING);
        game.setCurrentMap(game.getMaps()[level]);
        game.setFogOfWar(new FogOfWar(game.getMap().getWidthInPixels() / 48, game.getMap().getHeightInPixels() / 48));
        Player player = game.getPlayer();

        switch (level) {
            case 0:
                setupLevel_1(player);
                break;
            case 1:
                setupLevel_2(player);
                break;
            case 2:
                setupLevel_3(player);
                break;
        }
    }

    public void loadLevelDirect(int levelIndex) {
        this.level = levelIndex;

        game.setCurrentMap(game.getMaps()[levelIndex]);
        game.setCurrentState(Game.GameState.PLAYING);
        game.getEntityManager().getEnemies().clear();
    }

    private void setupLevel_1(Player player) {
        player.setY(200);
        player.setX(200);
        player.setHealth(10);
        player.setDead(false);
        player.setCurrentKey("IDLE_DOWN");

        ArrayList<ObjectCoordinate> chestAndWine = new ArrayList<>();
        loadCoodinates1(chestAndWine);
        game.resetWine();
        game.getEntityManager().getEnemies().clear();

        Random random = new Random();
        int randomPositionIndex = random.nextInt(chestAndWine.size());
        ObjectCoordinate randomPosition = chestAndWine.remove(randomPositionIndex);

        game.setChest(new Chest(game, (int) randomPosition.x, (int) randomPosition.y));
        game.setGate(new Gate(game, 2832, 96, false));

        for (int i = 0; i < 2; i++) {
            randomPositionIndex = random.nextInt(chestAndWine.size());
            randomPosition = chestAndWine.remove(randomPositionIndex);
            game.setWine(new WineBarrel(game, (int) randomPosition.x, (int) randomPosition.y));
        }

        EntityManager entityManager = game.getEntityManager();
        int numarInamici = 10;
        int inamiciSpawnati = 0;
        EnemyType[] availableTypes = {EnemyType.ORC_WARRIOR, EnemyType.ORC_BRUTE};

        while (inamiciSpawnati < numarInamici) {
            float randomX = 200 + (float) (Math.random() * 1000);
            float randomY = 200 + (float) (Math.random() * 800);

            // Alegem un inamic la întâmplare din lista de mai sus
            int randomIndex = (int) (Math.random() * availableTypes.length);
            EnemyType typeToSpawn = availableTypes[randomIndex];

            // AICI FOLOSIM FACTORY-UL
            Enemy newEnemy = EnemyFactory.createEnemy(typeToSpawn, game, randomX, randomY);

            // Verificăm coliziunile o singură dată pentru inamicul generat
            if (newEnemy.canMove(randomX, randomY) && !game.isLocationOccupied(newEnemy.getCollisionBounds(0, 0))) {
                entityManager.addEnemy(newEnemy);
                inamiciSpawnati++;
            }
        }
    }
    public void setupLevel_2(Player player)
    {
        player.setY(2000);
        player.setX(200);
        game.setGate(new Gate(game, 144,96, true));
    }

    public void setupLevel_3(Player player)
    {
        player.setY(200);
        player.setX(1000);
        player.setHealth(10);

        game.getEntityManager().getEnemies().clear();
        EntityManager entityManager = game.getEntityManager();

        float bossX = 1135f;
        float bossY = 1150f;
        Enemy boss = EnemyFactory.createEnemy(EnemyType.ORC_BOSS, game, bossX, bossY);

        if (boss != null) {
            entityManager.addEnemy(boss);
        }
    }

    public void Draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        if (isTransitioning) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, transitionAlpha));
            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, screenWidth, screenHeight);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }

    private void loadCoodinates1(ArrayList<ObjectCoordinate> chestAndWine) {
        chestAndWine.add(new ObjectCoordinate(112, 1532));
        chestAndWine.add(new ObjectCoordinate(888, 2998));
        chestAndWine.add(new ObjectCoordinate(3168, 2298));
        chestAndWine.add(new ObjectCoordinate(3192, 1800));
        chestAndWine.add(new ObjectCoordinate(1340, 184));
        chestAndWine.add(new ObjectCoordinate(1358, 1478));
        chestAndWine.add(new ObjectCoordinate(3194, 2052));
        chestAndWine.add(new ObjectCoordinate(2348, 1784));
        chestAndWine.add(new ObjectCoordinate(3178, 180));
        chestAndWine.add(new ObjectCoordinate(1300, 2286));
    }

    public int getCurrentLevelIndex() {
        return level;
    }
}

