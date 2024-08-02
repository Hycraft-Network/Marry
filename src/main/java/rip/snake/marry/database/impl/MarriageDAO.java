package rip.snake.marry.database.impl;

public class MarriageDAO extends AbstractDAO<PlayerData> {

    public PlayerDataDAO(Datastore datastore) {
        super(datastore);
    }

    @Override
    protected Class<PlayerData> getEntityClass() {
        return PlayerData.class;
    }

}