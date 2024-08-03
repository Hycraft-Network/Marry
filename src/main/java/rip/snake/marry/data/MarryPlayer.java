package rip.snake.marry.data;

import dev.morphia.annotations.*;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Date;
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

    @Property("last_online")
    private Date lastOnline;

    public int getElapsedTimeSinceOffline() {
        if (lastOnline == null) return 0;
        if (Bukkit.getPlayer(uniqueId) != null) return 0;
        return (int) ((System.currentTimeMillis() - lastOnline.getTime()) / 1000);
    }

    public boolean isOnline() {
        return Bukkit.getPlayer(uniqueId) != null;
    }

    public Player getBukkitPlayer() {
        return Bukkit.getPlayer(uniqueId);
    }

}
