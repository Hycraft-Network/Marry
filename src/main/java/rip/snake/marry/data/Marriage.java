package rip.snake.marry.data;

import dev.morphia.annotations.*;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;

import java.util.Date;

@Entity(value = "marriages", useDiscriminator = false)
@Setter
@Getter
public class Marriage {

    @Indexed(options = @IndexOptions(unique = true))
    @Id
    private ObjectId id;

    @Reference(idOnly = true)
    private MarryPlayer player1;

    @Reference(idOnly = true)
    private MarryPlayer player2;

    private Date startDate;

}
