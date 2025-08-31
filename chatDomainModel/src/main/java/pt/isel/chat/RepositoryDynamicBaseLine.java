package pt.isel.chat;

import kotlin.Pair;
import kotlin.jvm.JvmClassMappingKt;
import kotlin.reflect.KClass;
import org.jetbrains.annotations.Nullable;
import pt.isel.RepositoryReflect;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static java.util.Map.entry;

public class RepositoryDynamicBaseLine<K, T> extends RepositoryReflect<K, T> {

    // Armazena a conexão localmente
    private final Connection localConnection;

    // Mapa de funções criadoras de repositórios
    private static final Map<Class<?>, Function<Connection, RepositoryReflect<?, ?>>> repoLoaders = Map.ofEntries(
            entry(User.class, conn -> new User2BaseLine<Long, User>(conn, JvmClassMappingKt.getKotlinClass(User.class))),
            entry(Channel.class, conn -> new Channel2BaseLine<String, Channel>(conn, JvmClassMappingKt.getKotlinClass(Channel.class)))
    );

    private static <K, R> RepositoryReflect<K, R> loadRepo(Connection connection, Class<R> klass) {
        Function<Connection, RepositoryReflect<?, ?>> creator = repoLoaders.get(klass);
        return (RepositoryReflect<K, R>) creator.apply(connection);
    }

    // Construtor com repositório
    public RepositoryDynamicBaseLine(Connection connection, KClass<T> domainKClass) {
        super(connection, domainKClass);
        this.localConnection = connection;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T mapResultSetToEntity(ResultSet rs) throws SQLException {
        return (T) new Message(
                rs.getLong("id"),
                rs.getString("content"),
                rs.getLong("timestamp"),
                loadRepo(localConnection, User.class).getById(rs.getLong("user_id")),
                loadRepo(localConnection, Channel.class).getById(rs.getString("channel_name"))
        );
    }
}

class User2BaseLine<K, T> extends RepositoryReflect<K, T> {

    public User2BaseLine(Connection connection, KClass<T> domainKClass) {
        super(connection, domainKClass);
    }

    @Override
    @SuppressWarnings("unchecked")
    public T mapResultSetToEntity(ResultSet rs) throws SQLException {
        return (T) new User(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getDate("birthdate")
        );
    }
}

class Channel2BaseLine<K, T> extends RepositoryReflect<K, T> {

    public Channel2BaseLine(Connection connection, KClass<T> domainKClass) {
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