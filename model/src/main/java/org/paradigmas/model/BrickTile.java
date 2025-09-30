package org.paradigmas.model;

public class BrickTile extends Tile implements Killable {
    private final Killable.Component killableComponent;

    BrickTile(Position position) {
        super(position,20, 20);
        this.killableComponent = new Component(3);
    }


    @Override
    public Component getKillable() {
        return killableComponent;
    }
}
