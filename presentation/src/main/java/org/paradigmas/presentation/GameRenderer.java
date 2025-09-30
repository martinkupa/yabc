package org.paradigmas.presentation;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import org.paradigmas.model.*;

import java.util.*;

public class GameRenderer {
    private static final Image nullSprite;
    static {
        var img = new WritableImage(20, 20);
        var writer = img.getPixelWriter();
        for (int i = 0; i < img.getWidth(); i++)
            for (int j = 0; j < img.getHeight(); j++)
                writer.setColor(i,j, Color.PURPLE);
        nullSprite = img;
    }

    private int frameCount;

    private final Map<Class<? extends Entity>, EntityRenderer> jumpTable;

    public GameRenderer(PlayerTank... players) {
        jumpTable = new HashMap<>();
        frameCount = 0;

        if (players.length > 2)
            throw new IllegalArgumentException("Only two players are supported");

        initPlayerTankRenderer(players);
        initEnemyTankRenderer();
        initBulletRenderer();
        initPowerupRenderer();
        initTileRenderer();
    }

    private void initPlayerTankRenderer(PlayerTank... players) {
        class PlayerSprites {
            final Map<PlayerTank, List<Image>> walkingSprites;
            final Image invulnerableSprite = loadImg("sprites/invulnerableRing20x20.png");
            PlayerSprites() {
                Map<PlayerTank, List<Image>> map = new HashMap<>();
                if (players.length > 0) {
                    map.put(players[0], List.of(
                            loadImg("sprites/Player1Tank0_20x20.png"),
                            loadImg("sprites/Player1Tank1_20x20.png")));
                }
                if (players.length > 1) {
                    map.put(players[1], List.of(
                            loadImg("sprites/Player2Tank0_20x20.png"),
                            loadImg("sprites/Player2Tank1_20x20.png")));
                }
                walkingSprites = map;
            }
        }
        final var sprites = new PlayerSprites();
        jumpTable.put(PlayerTank.class, (document, e) -> {
            PlayerTank player = (PlayerTank) e;
            List<Image> imgs = sprites.walkingSprites.get(player);
            Image sprite = imgs == null ? loadImg("sprites/Player1Tank0_20x20.png") : imgs.get(frameCount % imgs.size());
            ImageView view = constructView(sprite, player);
            switch (player.getFacing()) {
                case UP -> view.setRotate(0);
                case DOWN -> view.setRotate(180);
                case LEFT -> view.setRotate(-90);
                case RIGHT -> view.setRotate(90);
            }
            document.getChildren().add(view);
            if(player.hasEffect(PlayerEffect.INVINCIBILITY)){
                var invulnerableView = constructView(sprites.invulnerableSprite, player);
                invulnerableView.toFront();
                document.getChildren().add(invulnerableView);
            }
        });

    }

    private void initEnemyTankRenderer() {
        class EnemyTankSprites {
            final Map<Class<? extends EnemyTank>, List<Image>> walkingSprites;

            EnemyTankSprites() {
                walkingSprites = Map.of(
                        ArmoredEnemyTank.class, List.of(loadImg("sprites/EnemyTankHeavy0_20x20.png"), loadImg("sprites/EnemyTankHeavy1_20x20.png")),
                        BasicEnemyTank.class, List.of(loadImg("sprites/EnemyTankRegular0_20x20.png"), loadImg("sprites/EnemyTankRegular1_20x20.png")),
                        FastEnemyTank.class, List.of(loadImg("sprites/EnemyTankFast0_20x20.png"), loadImg("sprites/EnemyTankFast1_20x20.png")),
                        PowerfulEnemyTank.class, List.of(loadImg("sprites/EnemyTankPowerful0_20x20.png"), loadImg("sprites/EnemyTankPowerful1_20x20.png"))
                );
            }
        }
        final var sprites = new EnemyTankSprites();
        jumpTable.put(EnemyTank.class, (document, e) -> {
            EnemyTank tank = (EnemyTank) e;
            Image sprite = sprites.walkingSprites.get(tank.getClass()).get(frameCount % 2);
            ImageView view = constructView(sprite, tank);
            // rotar el tanque
            switch (tank.getFacing()) {
                case UP:
                    view.setRotate(0);
                    break;
                case DOWN:
                    view.setRotate(180);
                    break;
                case LEFT:
                    view.setRotate(-90);
                    break;
                case RIGHT:
                    view.setRotate(90);
                    break;
            }

            document.getChildren().addFirst(view);
        });
    }

    private void initBulletRenderer() {
        class BulletSprites {
            final Image sprite = loadImg("sprites/Shot.png");
        }

        final var sprites = new BulletSprites();
        jumpTable.put(Bullet.class, (document, e) -> {
            Bullet bullet = (Bullet) e;
            ImageView iv = constructView(sprites.sprite, bullet);
            iv.setFitWidth(6);
            iv.setFitHeight(6);
            document.getChildren().add(iv);
        });
    }

    private void initPowerupRenderer() {
        class PowerupSprites {
            final Map<Class<? extends Powerup>, Image> powerupSprites;
            PowerupSprites() {
                powerupSprites = Map.of(
                        PowerupHelmet.class, loadImg("sprites/PowerUp-Helmet20x20.png"),
                        PowerupStar.class, loadImg("sprites/PowerUp-Star20x20.png"),
                        PowerupGrenade.class, loadImg("sprites/PowerUp-Grenade20x20.png")
                );
            }
        }
        final PowerupSprites sprites = new PowerupSprites();
        jumpTable.put(Powerup.class, (document, e) -> {
            Powerup powerup = (Powerup) e;
            var img =  sprites.powerupSprites.get(powerup.getClass());
            document.getChildren().add(constructView(img, powerup));
        });
    }

    private void initTileRenderer() {
        class TileSprites {
            final Map<Class<? extends Tile>, Image> tileSprites;
            TileSprites() {
                tileSprites = Map.of(
                        WaterTile.class, loadImg("sprites/Water20x20.png"),
                        SteelTile.class, loadImg("sprites/SteelBlock20x20.png"),
                        ForestTile.class, loadImg("sprites/Forest20x20.png"),
                        BrickTile.class, loadImg("sprites/BrickBlock20x20.png"),
                        CoreTile.class, loadImg("sprites/base20x20.png"),
                        DestroyedTank.class, loadImg("sprites/TankDestroyed_20x20.png")
                );
            }
        }
        final TileSprites sprites = new TileSprites();
        jumpTable.put(Tile.class, (document, e) -> {
            Tile tile = (Tile) e;
            var img = sprites.tileSprites.get(tile.getClass());
            var tileView = constructView(img, tile);
            tileView.toFront();
            document.getChildren().add(tileView);
        });
    }

    public void render(GameDocument document, List<? extends Entity> entities) {
        for (Entity entity : entities) {
            Class<?> clazz = entity.getClass();
            // NOTE: We're traveling up the inheritance chain calling registered renderers,
            while (clazz != null && Entity.class.isAssignableFrom(clazz)) {
                var renderer = jumpTable.get(clazz);
                if (renderer != null)
                    renderer.draw(document, entity);
                clazz = clazz.getSuperclass();
            }
        }
        frameCount++;
    }

    private interface EntityRenderer {
        void draw(GameDocument document, Entity entity);
    }

    private static Image loadImg(String url) {
        try {
            return new Image(GameRenderer.class.getResourceAsStream(url));
        } catch (NullPointerException e) {
            System.out.println("Could not load image: " + url);
            return nullSprite;
        }
    }

    private static ImageView constructView(Image img, Entity entity) {
        if (img == null)
            img = nullSprite;
        ImageView view = new ImageView(img);
        view.setLayoutX(entity.getPosition().x());
        view.setLayoutY(entity.getPosition().y());
        return view;
    }

}
