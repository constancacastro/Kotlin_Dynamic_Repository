package pt.isel.chat.dao

import pt.isel.Queryable
import pt.isel.QueryableBuilder
import pt.isel.chat.Chef
import pt.isel.chat.CuisineType
import pt.isel.chat.Dish
import pt.isel.chat.DishCategory
import java.sql.Connection
import java.sql.ResultSet
import kotlin.reflect.KParameter

class DishRepositoryJdbc (
    private val connection: Connection,
): DishRepository {
    override fun insert(
        id: Long,
        name: String,
        description: String,
        price: Double,
        category: DishCategory,
        chef: Chef,
    ) {
        val sql =
            """
              INSERT INTO dishes (name, description, price, category, chef_id)
              VALUES (?, ?, ?, ?::dish_category, ?)
            """.trimIndent()

        connection.prepareStatement(sql).use { stmt ->
            stmt.setString(1, name)
            stmt.setString(2, description)
            stmt.setDouble(3, price)
            stmt.setString(4, category.name)
            stmt.setLong(5, chef.id)
            stmt.executeUpdate()
        }
    }

    override fun getById(id: Long): Dish? {
        val sql ="""
            SELECT d.id, d.name, d.description, d.price, d.category, 
                c.id AS chef_id, c.name AS chef_name, c.specialty, 
                c.experience_years, c.cuisine_type
            FROM dishes d
            JOIN chefs c ON d.chef_id = c.id
            WHERE d.id = ?
        """.trimIndent()

        connection.prepareStatement(sql).use { stmt ->
            stmt.setLong(1, id)
            val rs = stmt.executeQuery()
            return if(rs.next()) mapRowToDish(rs) else null
        }
    }

    override fun getAll(): List<Dish> {
        val sql =
            """
        SELECT d.id, d.name, d.description, d.price, d.category, 
           c.id AS chef_id, c.name AS chef_name, c.specialty, 
           c.experience_years, c.cuisine_type
    FROM dishes d
    JOIN chefs c ON d.chef_id = c.id
""".trimIndent()
        return connection.prepareStatement(sql).use { stmt ->
            stmt.executeQuery().use { rs ->
                val dishes = mutableListOf<Dish>()
                while (rs.next()) {
                    dishes.add(mapRowToDish(rs))
                }
                dishes
            }
        }
    }

    override fun update(entity: Dish) {
        val sql =
            """
            UPDATE dishes SET 
                name = ?, 
                description = ?, 
                price = ?, 
                category = ?::dish_category, 
                chef_id = ?
            WHERE id = ?
            """.trimIndent()
        connection.prepareStatement(sql).use { stmt ->
            stmt.setString(1, entity.name)
            stmt.setString(2, entity.description)
            stmt.setDouble(3, entity.price)
            stmt.setString(4, entity.category.name)
            stmt.setLong(5, entity.chef.id)
            stmt.setLong(6, entity.id)
            stmt.executeUpdate()
        }
    }

    override fun deleteById(id: Long) {
        val sql = "DELETE FROM dishes WHERE id = ?"

        connection.prepareStatement(sql).use { stmt ->
            stmt.setLong(1, id)
            stmt.executeUpdate()
        }
    }


    override fun findAll(): Queryable<Dish> {
        return QueryableBuilder(
            connection,
            """
            SELECT d.id, d.name, d.description, d.price, d.category, 
                   c.id AS chef_id, c.name AS chef_name, c.specialty, 
                   c.experience_years, c.cuisine_type
            FROM dishes d
            JOIN chefs c ON d.chef_id = c.id
        """.trimIndent(),
            listOf(
                Dish::id,
                Dish::name,
                Dish::description,
                Dish::price,
                Dish::category,
                Dish::chef
            ) as List<KParameter>?,
            ::mapRowToDish
        )
    }

    override fun findAllWithSequence(): Queryable<Dish> {
        return QueryableBuilder(
            connection,
            """
            SELECT d.id, d.name, d.description, d.price, d.category, 
                   c.id AS chef_id, c.name AS chef_name, c.specialty, 
                   c.experience_years, c.cuisine_type
            FROM dishes d
            JOIN chefs c ON d.chef_id = c.id
        """.trimIndent(),
            listOf(
                Dish::id,
                Dish::name,
                Dish::description,
                Dish::price,
                Dish::category,
                Dish::chef
            ) as List<KParameter>?,
            ::mapRowToDish
        )
    }


    private fun mapRowToDish(rs: ResultSet): Dish =
        Dish(
            id = rs.getLong("id"),
            name = rs.getString("name"),
            description = rs.getString("description"),
            price = rs.getDouble("price"),
            category = DishCategory.valueOf(rs.getString("category")),
            chef = Chef(
                id = rs.getLong("chef_id"),
                name = rs.getString("chef_name"),
                specialty = rs.getString("specialty"),
                experienceYears = rs.getLong("experience_years"),
                cuisineType = CuisineType.valueOf(rs.getString("cuisine_type"))
            )
        )

}