package org.paradigmas.model;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * Represents an axis-aligned rectangular collision box used for detecting
 * and resolving collisions between entities that support them.
 * <p>
 * Provides geometric utilities for overlap detection, displacement
 * calculation, and spatial queries (center, corners, containment, etc.).
 */
@NotNullByDefault
public class CollisionBox {
    final int width;
    final int height;
    /**
     * Top left corner
     */
    Vector2 position;

    CollisionBox(Vector2 position, int width, int height) {
        this.position = position;
        this.width = width;
        this.height = height;
    }

    /**
     * Computes the midpoint of the segment connecting the center of the two boxes.
     *
     * @return the position of the midpoint as a Vector2
     */
    @Contract(pure = true)
    static Vector2 computeMidpoint(final CollisionBox box1, final CollisionBox box2) {
        return box1.getCenter().add(box2.getCenter()).scale(1 / 2f);
    }

    /**
     * Computes the top-left and bottom-right corners of the overlapping area between the two boxes.
     *
     * @return an array of two vectors. The first is Top-left, the second is bottom-right.
     */
    @Contract(pure = true)
    private static Vector2[] computeOverlap(final CollisionBox box1, final CollisionBox box2) {
        if (!box1.isColliding(box2))
            return new Vector2[]{Vector2.ZERO, Vector2.ZERO};

        var cornersBox1 = box1.getCorners();
        var cornersBox2 = box2.getCorners();

        var topLeftOverlap = new Vector2(Math.max(cornersBox1[0].x(), cornersBox2[0].x()), Math.max(cornersBox1[0].y(), cornersBox2[0].y()));
        var bottomRightOverlap = new Vector2(Math.min(cornersBox1[1].x(), cornersBox2[1].x()), Math.min(cornersBox1[2].y(), cornersBox2[2].y()));

        return new Vector2[]{topLeftOverlap, bottomRightOverlap};
    }

    /**
     * Computes the displacement along the specified direction required for the two boxes to no longer overlap.
     *
     * @return an array of two Vector2, the first element corresponds to box1's displacement, the second to box2's.
     */
    @Contract(pure = true)
    static Vector2[] computeDisplacements(final CollisionBox box1, final CollisionBox box2, DisplacementDirection direction) {
        if (!box1.isColliding(box2)) {
            return new Vector2[]{Vector2.ZERO, Vector2.ZERO};
        }

        var overlapCorners = computeOverlap(box1, box2);
        var topLeft = overlapCorners[0];
        var bottomRight = overlapCorners[1];

        var overlapDiagonal = bottomRight.subtract(topLeft);

        var displacement = Vector2.ZERO;
        switch (direction) {
            case HORIZONTAL -> displacement = overlapDiagonal.setY(0);
            case VERTICAL -> displacement = overlapDiagonal.setX(0);
            case SHORTEST -> displacement = overlapDiagonal.projectOntoMajorAxis();
        }
        var center1 = box1.getCenter();
        var center2 = box2.getCenter();
        var centerDiff = center1.subtract(center2);

        int signX = (int) Math.signum(centerDiff.x());
        int signY = (int) Math.signum(centerDiff.y());

        var box1Disp = new Vector2(signX * (displacement.x() / 2), signY * (displacement.y() / 2));
        var box2Disp = new Vector2(-box1Disp.x(), -box1Disp.y());

        return new Vector2[]{box1Disp, box2Disp};
    }

    @Contract(pure = true)
    boolean contains(Vector2 point) {
        return this.position.x() < point.x() && point.x() < this.position.x() + this.width &&
                this.position.y() < point.y() && point.y() < this.position.y() + this.height;
    }

    @Contract(pure = true)
    boolean isColliding(final CollisionBox other) {
        return this.position.x() < other.position.x() + other.width &&
                this.position.x() + this.width > other.position.x() &&
                this.position.y() < other.position.y() + other.height &&
                this.position.y() + this.height > other.position.y();
    }

    @Contract(pure = true)
    Vector2 getCenter() {
        return position.add(new Vector2(width / 2, height / 2));
    }

    @Contract(pure = true)
    Vector2[] getCorners() {
        return new Vector2[]{position, position.add(width, 0), position.add(0, height), position.add(width, height)};
    }

    /**
     * Displaces this box away from an immovable box if they overlap,
     * modifying its position to resolve the collision.
     *
     * @param inmovable the immovable collision box
     * @return this box after displacement
     */
    @Contract(mutates = "this")
    CollisionBox displaceIfOverlapping(final CollisionBox inmovable) {
        if (!this.isColliding(inmovable)) return this;
        Vector2[] disps = computeDisplacements(this, inmovable, DisplacementDirection.SHORTEST);
        this.position = this.position.add(disps[0].scale(2));
        return this;
    }

    enum DisplacementDirection {
        HORIZONTAL,
        VERTICAL,
        SHORTEST;
    }

}