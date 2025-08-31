package pt.isel

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import pt.isel.chat.Chef
import pt.isel.chat.CuisineType
import pt.isel.chat.Dish
import pt.isel.chat.DishCategory
import java.sql.Connection
import java.sql.DriverManager
import java.sql.Statement.RETURN_GENERATED_KEYS
import java.util.stream.Stream
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.use

class NewDomainModelRepositoryTest {
    // private val connection: Connection = DriverManager.getConnection(DB_URL)
    // private val chefRepository: Repository<Long, Chef> =
    //  RepositoryReflect(connection, Chef::class)
    // private val dishesRepository: Repository<Long, Dish> =
    //  RepositoryReflect(connection, Dish::class)

    companion object {
        val connection: Connection = DriverManager.getConnection(DB_URL)

        @JvmStatic
        fun chefRepositories() =
            listOf<Repository<Long, Chef>>(
                RepositoryReflect(connection, Chef::class),
                loadDynamicRepo(connection, Chef::class),
            )

        @JvmStatic
        fun dishRepositories() =
            listOf<Repository<Long, Dish>>(
                RepositoryReflect(connection, Dish::class),
                loadDynamicRepo(connection, Dish::class),
            )

        @JvmStatic
        fun chefAndDishRepositories(): Stream<Arguments> {
            val chefRepos = chefRepositories()
            val dishRepos = dishRepositories()

            return chefRepos.zip(dishRepos).map { (chefRepo, dishRepo) ->
                Arguments.of(chefRepo, dishRepo)
            }.stream()
        }
    }

    @ParameterizedTest
    @MethodSource("chefRepositories")
    fun `getAll should return all chefs`(chefRepository: Repository<Long, Chef>) {
        val chefs: List<Chef> = chefRepository.getAll()
        assertEquals(5, chefs.size)
    }

    @ParameterizedTest
    @MethodSource("chefRepositories")
    fun `retrieve a chef`(chefRepository: Repository<Long, Chef>) {
        val gordon = chefRepository.getAll().first { it.name.contains("Gordon") }
        val otherGordon = chefRepository.getById(gordon.id)
        assertNotNull(otherGordon)
        assertEquals(gordon, otherGordon)
        assertNotSame(gordon, otherGordon)
    }

    @ParameterizedTest
    @MethodSource("chefRepositories")
    fun `update a chef`(chefRepository: Repository<Long, Chef>) {
        val gordon = chefRepository.getAll().first { it.name.contains("Gordon") }
        val updatedGordon =
            gordon.copy(
                specialty = "Modern British Cuisine",
                experienceYears = 31,
            )

        chefRepository.update(updatedGordon)
        val retrieved = chefRepository.getById(gordon.id)
        assertNotNull(retrieved)
        assertEquals(updatedGordon, retrieved)
    }

    @ParameterizedTest
    @MethodSource("chefRepositories")
    fun `delete a chef`(chefRepository: Repository<Long, Chef>) {
        val sql =
            """
            INSERT INTO chefs (name, specialty, experience_years, cuisine_type)
            VALUES (?, ?, ?, ?)
            """
        val avillez =
            connection.prepareStatement(sql, RETURN_GENERATED_KEYS).use { stmt ->
                stmt.setString(1, "José Avillez")
                stmt.setString(2, "Portuguese Food")
                stmt.setLong(3, 20)
                stmt.setObject(4, CuisineType.OTHER, java.sql.Types.OTHER)
                stmt.executeUpdate() // Executes the INSERT
                val pk =
                    stmt.generatedKeys.use { rs ->
                        rs.next()
                        rs.getLong(1)
                    }
                Chef(pk, "José Avillez", "Portuguese Food", 20, CuisineType.OTHER)
            }
        assertEquals(6, chefRepository.getAll().size)
        chefRepository.deleteById(avillez.id)
        assertEquals(5, chefRepository.getAll().size)
    }

    @ParameterizedTest
    @MethodSource("dishRepositories")
    fun `getAll should return all dishes`(dishesRepository: Repository<Long, Dish>) {
        val users: List<Dish> = dishesRepository.getAll()
        assertEquals(10, users.size)
    }

    @ParameterizedTest
    @MethodSource("dishRepositories")
    fun `retrieve a dish`(dishesRepository: Repository<Long, Dish>) {
        val chickenMsg = dishesRepository.getAll().first { it.name == "Butter Chicken" }
        val otherMsg = dishesRepository.getById(chickenMsg.id)
        assertNotNull(otherMsg)
        assertEquals(otherMsg, chickenMsg)
        assertNotSame(otherMsg, chickenMsg)
    }

    @ParameterizedTest
    @MethodSource("dishRepositories")
    fun `update a dish`(dishesRepository: Repository<Long, Dish>) {
        val chicken = dishesRepository.getAll().first { it.name.contains("Chicken") }
        val updatedChicken =
            chicken.copy(
                price = 12.50,
                category = DishCategory.APPETIZER,
            )

        dishesRepository.update(updatedChicken)
        val retrieved = dishesRepository.getById(chicken.id)
        assertNotNull(retrieved)
        assertEquals(updatedChicken, retrieved)
    }

    @ParameterizedTest
    @MethodSource("chefAndDishRepositories")
    fun `delete a dish`(
        chefRepository: Repository<Long, Chef>,
        dishesRepository: Repository<Long, Dish>,
    ) {
        val chef = chefRepository.getAll().first()

        val sql =
            """
        INSERT INTO dishes (name, description, price, category, chef_id)
        VALUES (?, ?, ?, ?::dish_category, ?)
        """
        val newDish =
            connection.prepareStatement(sql, RETURN_GENERATED_KEYS).use { stmt ->
                stmt.setString(1, "Bacalhau à Brás")
                stmt.setString(2, "Prato tradicional português com bacalhau, ovos e batata palha")
                stmt.setDouble(3, 15.90)
                stmt.setObject(4, DishCategory.MAIN_COURSE.toString(), java.sql.Types.OTHER)
                stmt.setLong(5, chef.id)
                stmt.executeUpdate()
                val pk =
                    stmt.generatedKeys.use { rs ->
                        rs.next()
                        rs.getLong(1)
                    }
                Dish(
                    pk,
                    name = "Bacalhau à Brás",
                    description = "Prato tradicional português com bacalhau, ovos e batata palha",
                    price = 15.90,
                    category = DishCategory.MAIN_COURSE,
                    chef = chef,
                )
            }

        val initialCount = dishesRepository.getAll().size
        dishesRepository.deleteById(newDish.id)

        assertEquals(initialCount - 1, dishesRepository.getAll().size)
    }

    @ParameterizedTest
    @MethodSource("chefAndDishRepositories")
    fun `findAll`(
        chefRepository: Repository<Long, Chef>,
        dishesRepository: Repository<Long, Dish>,
    ) {
        val desserts =
            dishesRepository
                .findAll()
                .whereEquals(Dish::category, DishCategory.DESSERT)
                .orderBy(Dish::price)
                .iterator()

        val chef = chefRepository.getAll().first()

        val sql =
            """
        INSERT INTO dishes (name, description, price, category, chef_id)
        VALUES (?, ?, ?, ?::dish_category, ?)
        """
        val newDish =
            connection.prepareStatement(sql, RETURN_GENERATED_KEYS).use { stmt ->
                stmt.setString(1, "Leite Creme")
                stmt.setString(2, "Leite Creme")
                stmt.setDouble(3, 15.30)
                stmt.setObject(4, DishCategory.DESSERT.toString(), java.sql.Types.OTHER)
                stmt.setLong(5, chef.id)
                stmt.executeUpdate()
                val pk =
                    stmt.generatedKeys.use { rs ->
                        rs.next()
                        rs.getLong(1)
                    }
                Dish(
                    pk,
                    name = "Leite Creme",
                    description = "Leite Creme",
                    price = 15.30,
                    category = DishCategory.DESSERT,
                    chef = chef,
                )
            }

        try {
            val firstDessert = desserts.next()
            val secondDessert = desserts.next()
            val thirdDessert = desserts.next()

            assertEquals("Mochi Ice Cream", firstDessert.name)
            assertEquals("Tiramisu", secondDessert.name)
            assertEquals("Leite Creme", thirdDessert.name)

            assertFalse(desserts.hasNext())
        } finally {
            dishesRepository.deleteById(newDish.id)
        }
    }

    @ParameterizedTest
    @MethodSource("chefAndDishRepositories")
    fun `findAll with Sequence`(
        chefRepository: Repository<Long, Chef>,
        dishesRepository: Repository<Long, Dish>,
    ) {
        val desserts =
            dishesRepository
                .findAllWithSequence()
                .whereEquals(Dish::category, DishCategory.DESSERT)
                .orderBy(Dish::price)
                .iterator()

        val chef = chefRepository.getAll().first()

        val sql =
            """
        INSERT INTO dishes (name, description, price, category, chef_id)
        VALUES (?, ?, ?, ?::dish_category, ?)
        """
        val newDish =
            connection.prepareStatement(sql, RETURN_GENERATED_KEYS).use { stmt ->
                stmt.setString(1, "Leite Creme")
                stmt.setString(2, "Leite Creme")
                stmt.setDouble(3, 15.30)
                stmt.setObject(4, DishCategory.DESSERT.toString(), java.sql.Types.OTHER)
                stmt.setLong(5, chef.id)
                stmt.executeUpdate()
                val pk =
                    stmt.generatedKeys.use { rs ->
                        rs.next()
                        rs.getLong(1)
                    }
                Dish(
                    pk,
                    name = "Leite Creme",
                    description = "Leite Creme",
                    price = 15.30,
                    category = DishCategory.DESSERT,
                    chef = chef,
                )
            }

        try {
            val firstDessert = desserts.next()
            val secondDessert = desserts.next()
            val thirdDessert = desserts.next()

            assertEquals("Mochi Ice Cream", firstDessert.name)
            assertEquals("Tiramisu", secondDessert.name)
            assertEquals("Leite Creme", thirdDessert.name)

            assertFalse(desserts.hasNext())
        } finally {
            dishesRepository.deleteById(newDish.id)
        }
    }
}
