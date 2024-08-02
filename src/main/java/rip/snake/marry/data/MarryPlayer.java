package rip.snake.marry.data;

import dev.morphia.annotations.*;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;

import java.util.UUID;

@Entity(value = "marry_players", useDiscriminator = false)
@Setter
@Getter
public class MarryPlayer {

    @Indexed(options = @IndexOptions(unique = true))
    @Id
    private UUID uniqueId;

    @Indexed
    private String username;

    @Property("marriage_id")
    private ObjectId marriageId;

    private String genre = "none";

}
