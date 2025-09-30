package org.paradigmas.model;

public class CoreTile extends Tile implements Killable {
    private final Killable.Component killableComponent;

    CoreTile(Position position) {
        super(position, 20, 20);
        this.killableComponent = new Component(1);
    }

    @Override
    public Component getKillable() {
        return killableComponent;
    }
}
