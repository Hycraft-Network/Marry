package rip.snake.marry.data;

import com.google.common.collect.Maps;
import dev.morphia.annotations.*;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.bukkit.Location;
import rip.snake.marry.utils.StringUtils;

import java.util.Date;
import java.util.Map;

@Entity(value = "marriages", useDiscriminator = false)
@Setter
@Getter
public class Marriage {

    @Indexed(options = @IndexOptions(unique = true))
    @Id
    private ObjectId id;

    @Reference
    @Property("player_one")
    private MarryPlayer player1;

    @Reference
    @Property("player_two")
    private MarryPlayer player2;

    @Property("home_names")
    private Map<String, String> homeNames = Maps.newHashMap();

    @Property("start_date")
    private Date startDate;

    public void addHome(String name, Location location) {
        this.homeNames.put(name, StringUtils.locationToString(location));
    }

    public void removeHome(String name) {
        this.homeNames.remove(name);
    }

    public Location getHome(String name) {
        String location = this.homeNames.get(name);
        if (location == null) return null;
        return StringUtils.stringToLocation(location);
    }
}
