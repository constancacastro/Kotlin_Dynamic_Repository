package pt.isel.chat;

import kotlin.Pair;
import kotlin.jvm.functions.Function1;
import kotlin.reflect.KClass;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
//import pt.isel.AbstractRepository;
import pt.isel.RepositoryReflect;

import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.function.Function;

public class UserBaseLine <K, T> extends RepositoryReflect<K, T> {

    public UserBaseLine(Connection connection, KClass<T> domainKClass) {
        super(connection, domainKClass);
    }

    @Override
    @SuppressWarnings("unchecked")
    public T mapResultSetToEntity(ResultSet rs) throws SQLException{
        return (T) new User(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getDate("birthdate")
        );
    }

}

