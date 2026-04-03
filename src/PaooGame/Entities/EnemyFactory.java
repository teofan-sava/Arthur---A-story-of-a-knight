package PaooGame.Entities;

import PaooGame.Game;

public class EnemyFactory {

    public static Enemy createEnemy(EnemyType type, Game game, float x, float y) {
        switch (type) {
            case ORC_WARRIOR:
                return new Orc1(game, x, y);
            case ORC_BRUTE:
                return new Orc2(game, x, y);
            default:
                throw new IllegalArgumentException("Tip de inamic necunoscut: " + type);
        }
    }
}