package pt.isel.chat;

import kotlin.reflect.KClass;
import pt.isel.RepositoryReflect;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ChannelBaseLine <K, T> extends RepositoryReflect<K, T> {

    public ChannelBaseLine(Connection connection, KClass<T> domainKClass) {
        super(connection, domainKClass);
    }

    @Override
    @SuppressWarnings("unchecked")
    public T mapResultSetToEntity(ResultSet rs) throws SQLException {
        return (T) new Channel(
                rs.getString("name"),
                ChannelType.valueOf(rs.getString("type")),
                rs.getLong("created_at"),
                rs.getBoolean("is_archived"),
                rs.getInt("max_message_length"),
                rs.getInt("max_members"),
                rs.getBoolean("is_read_only"),
                rs.getLong("last_message_timestamp")
        );
    }
}
