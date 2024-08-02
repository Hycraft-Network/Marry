package rip.snake.marry.database;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.ServerApi;
import com.mongodb.ServerApiVersion;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.mapping.DateStorage;
import dev.morphia.mapping.MapperOptions;
import lombok.Getter;
import org.bson.UuidRepresentation;
import rip.snake.marry.Marry;
import rip.snake.marry.data.Marriage;
import rip.snake.marry.data.MarryPlayer;
import rip.snake.marry.database.impl.MarriageDAO;
import rip.snake.marry.database.impl.MarryPlayerDAO;

public class Database {

    private final Marry plugin;

    private MongoClient client;
    private Datastore datastore;

    @Getter
    private MarriageDAO marriageDAO;
    @Getter
    private MarryPlayerDAO playerDAO;

    public Database(Marry plugin) {
        this.plugin = plugin;
    }

    public void register() {
        String mongoUrl = this.plugin.getConfig().getString("mongo-url", "mongodb://localhost:27017");
        this.connect(mongoUrl, Marriage.class, MarryPlayer.class);

        if (this.datastore == null) {
            plugin.getLogger().severe("Failed to connect to database! Please check your config.yml!");
            return;
        }

        this.marriageDAO = new MarriageDAO(datastore);
        this.playerDAO = new MarryPlayerDAO(datastore);
    }

    public void unregister() {
        this.client.close();
    }

    private void connect(String host, Class<?>... entities) {
        ConnectionString connectionString = new ConnectionString(host); //Mongo connection string object

        MongoClientSettings settings = MongoClientSettings.builder() //Settings building
                .uuidRepresentation(UuidRepresentation.STANDARD) //How to store UUIDs?
                .applyConnectionString(connectionString) //Where we are connecting
                .serverApi(ServerApi.builder() //ServerAPI building
                        .version(ServerApiVersion.V1).build()) //What the ServerAPI version is
                .build();

        client = MongoClients.create(settings); //Actually start the connection
        datastore = Morphia.createDatastore(client, "marries", MapperOptions.builder() // Create the datastore in client, set the datastore name to "minecraft"
                .discriminatorKey("") //Removes discriminator keys
                .dateStorage(DateStorage.SYSTEM_DEFAULT) //Set dateStorage format
                .build());

        datastore.ensureIndexes(); //Make sure indexes are kept, errors when they are not
        datastore.getMapper().map(entities); // Map all provided entities, so Morphia can understand them
    }

}

