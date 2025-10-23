package org.paradigmas.presentation;

import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.jetbrains.annotations.CheckReturnValue;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.paradigmas.model.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles the loading and rendering of game sprites to a JavaFX {@link Group}.
 */
@NotNullByDefault
class GameRenderer {
    /**
     * Fallback sprite for fault tolerance
     */
    private static final Image nullSprite = constructNullSprite();
    private final Map<String, Image> spriteCache;
    private int frameCounter;

    public GameRenderer() {
        spriteCache = new HashMap<>();
        frameCounter = 0;
    }

    /**
     * Loads all assets ahead of time.
     */
    @SuppressWarnings("ResultOfMethodCallIgnored")
    public void preloadAssets() {
        loadImg("sprites/Player1Tank0_20x20.png");
        loadImg("sprites/Player1Tank1_20x20.png");
        loadImg("sprites/Player2Tank0_20x20.png");
        loadImg("sprites/Player2Tank1_20x20.png");
        loadImg("sprites/invulnerableRing20x20.png");
        loadImg("sprites/EnemyTankFast0_20x20.png");
        loadImg("sprites/EnemyTankFast1_20x20.png");
        loadImg("sprites/EnemyTankRegular0_20x20.png");
        loadImg("sprites/EnemyTankRegular1_20x20.png");
        loadImg("sprites/EnemyTankPowerful0_20x20.png");
        loadImg("sprites/EnemyTankPowerful1_20x20.png");
        loadImg("sprites/EnemyTankHeavy0_20x20.png");
        loadImg("sprites/EnemyTankHeavy1_20x20.png");
        loadImg("sprites/PowerUp-Star20x20.png");
        loadImg("sprites/PowerUp-Grenade20x20.png");
        loadImg("sprites/PowerUp-Helmet20x20.png");
        loadImg("sprites/TankDestroyed_20x20.png");
        loadImg("sprites/Forest20x20.png");
        loadImg("sprites/SteelBlock20x20.png");
        loadImg("sprites/BrickBlock20x20.png");
        loadImg("sprites/Water20x20.png");
        loadImg("sprites/base20x20.png");
        loadImg("sprites/Shot.png");
    }

    /**
     * A helper method to programmatically generate a fallback sprite.
     */
    @Contract(pure = true)
    private static Image constructNullSprite() {
        var img = new WritableImage(20, 20);
        var writer = img.getPixelWriter();
        for (int i = 0; i < img.getWidth(); i++)
            for (int j = 0; j < img.getHeight(); j++)
                writer.setColor(i, j, Color.PURPLE);
        return img;
    }

    /**
     * Renders the state of the world to the group.
     *
     * @param group The group on which to render the world.
     * @param world The world that will be rendered.
     */
    public void render(Group group, GameWorld world) {
        for (Entity entity : world.getEntities())
            entity.accept(constructRenderer(group, world));
        frameCounter++;
    }

    /**
     * Loads the specified image file and caches it for future use.
     *
     * @param url The path to the image file.
     * @return An Image instance of the specified file or a default sprite if the loading failed.
     */
    @CheckReturnValue
    private Image loadImg(String url) {
        var img = spriteCache.get(url);
        if (img != null)
            return img;

        try {
            img = new Image(GameRenderer.class.getResourceAsStream(url));
        } catch (NullPointerException e) {
            img = nullSprite;
        }
        spriteCache.put(url, img);
        return img;
    }

    /**
     * Constructs an EntityVisitor capable of rendering entities to the given node.
     */
    @CheckReturnValue
    private EntityVisitor constructRenderer(Group node, GameWorld world) {
        return new EntityVisitor() {
            final StackPane spriteStack = new StackPane();
            @Nullable List<Image> tankAnimation;

            @Override
            public void visit(Entity entity) {
                // FIXME actually figure out why theres a 10px offset instead of this hack
                var pos = entity.getPosition().add(10, 10);
                spriteStack.setLayoutX(pos.x());
                spriteStack.setLayoutY(pos.y());
                node.getChildren().add(spriteStack);
            }

            @Override
            public void visit(Tank tank) {
                assert tankAnimation != null;
                var sprite = tankAnimation.get((frameCounter / 4) % tankAnimation.size());
                var view = new ImageView(sprite);
                switch (tank.getFacing()) {
                    case UP -> view.setRotate(0);
                    case DOWN -> view.setRotate(180);
                    case LEFT -> view.setRotate(-90);
                    case RIGHT -> view.setRotate(90);
                }
                spriteStack.getChildren().add(view);
                visit((Entity) tank);
            }

            @Override
            public void visit(PlayerTank playerTank) {
                var playerAnimations = List.of(
                        List.of(
                                loadImg("sprites/Player1Tank0_20x20.png"),
                                loadImg("sprites/Player1Tank1_20x20.png")
                        ),
                        List.of(
                                loadImg("sprites/Player2Tank0_20x20.png"),
                                loadImg("sprites/Player2Tank1_20x20.png")
                        )
                );
                tankAnimation = playerAnimations.get(world.getPlayerId(playerTank));
                visit((Tank) playerTank);
                if (playerTank.hasEffect(PlayerEffect.INVINCIBILITY))
                    spriteStack.getChildren().add(new ImageView(loadImg("sprites/invulnerableRing20x20.png")));
            }

            @Override
            public void visit(EnemyTank.Fast fastEnemyTank) {
                tankAnimation = List.of(loadImg("sprites/EnemyTankFast0_20x20.png"), loadImg("sprites/EnemyTankFast1_20x20.png"));
                visit((EnemyTank) fastEnemyTank);
            }

            @Override
            public void visit(EnemyTank.Basic basicEnemyTank) {
                tankAnimation = List.of(loadImg("sprites/EnemyTankRegular0_20x20.png"), loadImg("sprites/EnemyTankRegular1_20x20.png"));
                visit((EnemyTank) basicEnemyTank);
            }

            @Override
            public void visit(EnemyTank.Powerful powerfulEnemyTank) {
                tankAnimation = List.of(loadImg("sprites/EnemyTankPowerful0_20x20.png"), loadImg("sprites/EnemyTankPowerful1_20x20.png"));
                visit((EnemyTank) powerfulEnemyTank);
            }

            @Override
            public void visit(EnemyTank.Armored armoredEnemyTank) {
                tankAnimation = List.of(loadImg("sprites/EnemyTankHeavy0_20x20.png"), loadImg("sprites/EnemyTankHeavy1_20x20.png"));
                visit((EnemyTank) armoredEnemyTank);
            }

            @Override
            public void visit(PowerupStar powerupStar) {
                spriteStack.getChildren().add(new ImageView(loadImg("sprites/PowerUp-Star20x20.png")));
                visit((Powerup) powerupStar);
            }

            @Override
            public void visit(PowerupGrenade powerupGrenade) {
                spriteStack.getChildren().add(new ImageView(loadImg("sprites/PowerUp-Grenade20x20.png")));
                visit((Powerup) powerupGrenade);
            }

            @Override
            public void visit(PowerupHelmet powerupHelmet) {
                spriteStack.getChildren().add(new ImageView(loadImg("sprites/PowerUp-Helmet20x20.png")));
                visit((Powerup) powerupHelmet);
            }

            @Override
            public void visit(DestroyedTank destroyedTank) {
                spriteStack.getChildren().add(new ImageView(loadImg("sprites/TankDestroyed_20x20.png")));
                visit((Tile) destroyedTank);
            }

            @Override
            public void visit(Tile tile) {
                visit((Entity) tile);
            }

            @Override
            public void visit(ForestTile forestTile) {
                spriteStack.getChildren().add(new ImageView(loadImg("sprites/Forest20x20.png")));
                spriteStack.setViewOrder(-1);
                visit((Tile) forestTile);
            }

            @Override
            public void visit(SteelTile steelTile) {
                spriteStack.getChildren().add(new ImageView(loadImg("sprites/SteelBlock20x20.png")));
                visit((Tile) steelTile);
            }

            @Override
            public void visit(BrickTile brickTile) {
                spriteStack.getChildren().add(new ImageView(loadImg("sprites/BrickBlock20x20.png")));
                visit((Tile) brickTile);
            }

            @Override
            public void visit(WaterTile waterTile) {
                spriteStack.getChildren().add(new ImageView(loadImg("sprites/Water20x20.png")));
                visit((Tile) waterTile);
            }

            @Override
            public void visit(CoreTile coreTile) {
                spriteStack.getChildren().add(new ImageView(loadImg("sprites/base20x20.png")));
                visit((Tile) coreTile);
            }

            @Override
            public void visit(Bullet bullet) {
                spriteStack.getChildren().add(new ImageView(loadImg("sprites/Shot.png")));
                visit((Entity) bullet);
            }
        };
    }
}
