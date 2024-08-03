package rip.snake.marry.data;

import com.google.common.collect.Maps;
import dev.morphia.annotations.*;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.bukkit.Location;
import rip.snake.marry.Marry;
import rip.snake.marry.utils.StringUtils;

import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Entity(value = "marriages", useDiscriminator = false)
@Setter
@Getter
public class Marriage {

    @Indexed(options = @IndexOptions(unique = true))
    @Id
    private ObjectId id;

    @Reference
    private MarryPlayer player_one;

    @Reference
    private MarryPlayer player_two;

    @Property("home_names")
    private Map<String, String> homeNames = Maps.newHashMap();

    @Property("start_date")
    private Date startDate;

    public void addHome(String name, Location location) {
        this.homeNames.put(name, StringUtils.locationToString(location));
        Marry.getInstance().getMarriages().saveAsyncMarriage(this.id, false);
    }

    public void removeHome(String name) {
        this.homeNames.remove(name);
        Marry.getInstance().getMarriages().saveAsyncMarriage(this.id, false);
    }

    public Location getHome(String name) {
        String location = this.homeNames.get(name);
        if (location == null) return null;
        return StringUtils.stringToLocation(location);
    }

    public MarryPlayer getOppositePlayer(UUID player) {
        Marry.getInstance().getLogger().info("player: " + player + " player_one: " + player_one.getUniqueId() + " player_two: " + player_two.getUniqueId() + " | " + (player == player_one.getUniqueId()));
        return player_one.getUniqueId().equals(player) ? player_two : player_one;
    }

}
