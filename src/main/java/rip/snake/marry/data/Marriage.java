package rip.snake.marry.data;

import com.google.common.collect.Lists;
import dev.morphia.annotations.*;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;

import java.util.Date;
import java.util.List;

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
    private List<String> homeNames = Lists.newArrayList();

    @Property("start_date")
    private Date startDate;

}
