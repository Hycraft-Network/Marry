package rip.snake.marry.players;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.IndexOptions;
import dev.morphia.annotations.Indexed;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity(value = "marry_players", useDiscriminator = false)
@Setter
@Getter
public class MarryPlayer {

    @Indexed(options = @IndexOptions(unique = true))
    @Id //Id is a unique field that Mongo uses to store objects
    private UUID uniqueId;

    @Indexed
    private String username;

    private String genre;

}
