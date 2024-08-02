package rip.snake.marry.database.impl;

import dev.morphia.Datastore;
import rip.snake.marry.data.MarryPlayer;
import rip.snake.marry.database.AbstractDAO;

public class MarryPlayerDAO extends AbstractDAO<MarryPlayer> {

    public MarryPlayerDAO(Datastore datastore) {
        super(datastore);
    }

    @Override
    protected Class<MarryPlayer> getEntityClass() {
        return MarryPlayer.class;
    }

}