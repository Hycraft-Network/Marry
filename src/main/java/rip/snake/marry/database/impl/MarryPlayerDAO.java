package rip.snake.marry.database.impl;

import dev.morphia.Datastore;
import rip.snake.marry.database.AbstractDAO;
import rip.snake.marry.players.Marriage;

public class MarriageDAO extends AbstractDAO<Marriage> {

    public MarriageDAO(Datastore datastore) {
        super(datastore);
    }

    @Override
    protected Class<Marriage> getEntityClass() {
        return Marriage.class;
    }

}