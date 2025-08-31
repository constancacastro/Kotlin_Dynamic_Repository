package pt.isel

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import pt.isel.chat.User
import pt.isel.chat.UserBaseLine
import java.sql.Connection
import java.sql.Date
import java.sql.DriverManager
import java.sql.Statement.RETURN_GENERATED_KEYS
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame

class UserRepositoryTest {
    companion object {
        val connection: Connection = DriverManager.getConnection(DB_URL)

        @JvmStatic
        fun repositories() =
            listOf<Repository<Long, User>>(
                RepositoryReflect(connection, User::class),
                loadDynamicRepo(connection, User::class),
                UserBaseLine(connection, User::class),
            )
    }

    @ParameterizedTest
    @MethodSource("repositories")
    fun `getAll should return all users`(repository: Repository<Long, User>) {
        val users: List<User> = repository.getAll()
        assertEquals(3, users.size)
    }

    @ParameterizedTest
    @MethodSource("repositories")
    fun `retrieve a user`(repository: Repository<Long, User>) {
        val alice = repository.getAll().first { it.name.contains("Alice") }
        val otherAlice = repository.getById(alice.id)
        assertNotNull(otherAlice)
        assertEquals(alice, otherAlice)
        assertNotSame(alice, otherAlice)
    }

    @ParameterizedTest
    @MethodSource("repositories")
    fun `update a user`(repository: Repository<Long, User>) {
        val bob = repository.getAll().first { it.name.contains("Bob") }
        val updatedBob = bob.copy(email = "bob@marley.dev")
        repository.update(updatedBob)
        val retrieved = repository.getById(bob.id)
        assertNotNull(retrieved)
        assertEquals(updatedBob, retrieved)
    }

    @ParameterizedTest
    @MethodSource("repositories")
    fun `delete a user`(repository: Repository<Long, User>) {
        val sql =
            """
             INSERT INTO users (name, email, birthdate)
             VALUES (?, ?, ?)
             """
        val tarantino =
            connection.prepareStatement(sql, RETURN_GENERATED_KEYS).use { stmt ->
                stmt.setString(1, "Tarantino")
                stmt.setString(2, "pulp@fiction.com")
                stmt.setDate(3, Date.valueOf(LocalDate.of(1994, 1, 1)))
                stmt.executeUpdate() // Executes the INSERT
                val pk =
                    stmt.generatedKeys.use { rs ->
                        rs.next()
                        rs.getLong(1)
                    }
                User(pk, "Tarantino", "pulp@fiction.com", Date.valueOf(LocalDate.of(1994, 1, 1)))
            }
        assertEquals(4, repository.getAll().size)
        repository.deleteById(tarantino.id)
        assertEquals(3, repository.getAll().size)
    }

    @ParameterizedTest
    @MethodSource("repositories")
    fun `findAll`(repository: Repository<Long, User>) {
        val users =
            repository
                .findAll()
                .whereEquals(User::birthdate, Date.valueOf(LocalDate.of(1988, 9, 25)))
                .iterator()

        val sql =
            """
             INSERT INTO users (name, email, birthdate)
             VALUES (?, ?, ?)
             """
        val leao =
            connection.prepareStatement(sql, RETURN_GENERATED_KEYS).use { stmt ->
                stmt.setString(1, "Leao")
                stmt.setString(2, "leao@example.com")
                stmt.setDate(3, Date.valueOf(LocalDate.of(1988, 9, 25)))
                stmt.executeUpdate() // Executes the INSERT
                val pk =
                    stmt.generatedKeys.use { rs ->
                        rs.next()
                        rs.getLong(1)
                    }
                User(pk, "Leao", "leao@example.com", Date.valueOf(LocalDate.of(1988, 9, 25)))
            }

        try {
            val first = users.next()
            val second = users.next()

            assertEquals("Bob Smith", first.name)
            assertEquals("Leao", second.name)

            assertFalse(users.hasNext())
        } finally {
            repository.deleteById(leao.id)
        }
    }

    @ParameterizedTest
    @MethodSource("repositories")
    fun `findAll with Sequence`(repository: Repository<Long, User>) {
        val users =
            repository
                .findAllWithSequence()
                .whereEquals(User::birthdate, Date.valueOf(LocalDate.of(1988, 9, 25)))
                .iterator()

        val sql =
            """
             INSERT INTO users (name, email, birthdate)
             VALUES (?, ?, ?)
             """
        val leao =
            connection.prepareStatement(sql, RETURN_GENERATED_KEYS).use { stmt ->
                stmt.setString(1, "Leao")
                stmt.setString(2, "leao@example.com")
                stmt.setDate(3, Date.valueOf(LocalDate.of(1988, 9, 25)))
                stmt.executeUpdate() // Executes the INSERT
                val pk =
                    stmt.generatedKeys.use { rs ->
                        rs.next()
                        rs.getLong(1)
                    }
                User(pk, "Leao", "leao@example.com", Date.valueOf(LocalDate.of(1988, 9, 25)))
            }

        try {
            val first = users.next()
            val second = users.next()

            assertEquals("Bob Smith", first.name)
            assertEquals("Leao", second.name)

            assertFalse(users.hasNext())
        } finally {
            repository.deleteById(leao.id)
        }
    }
}
