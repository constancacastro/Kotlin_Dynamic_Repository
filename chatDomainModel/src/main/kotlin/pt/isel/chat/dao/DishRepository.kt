package pt.isel.chat.dao

import pt.isel.Repository
import pt.isel.chat.Channel
import pt.isel.chat.ChannelType
import pt.isel.chat.Chef
import pt.isel.chat.Dish
import pt.isel.chat.DishCategory

interface DishRepository : Repository<Long, Dish> {
    fun insert(
        id: Long,
        name: String,
        description: String,
        price: Double,
        category: DishCategory,
        chef: Chef,
    )

    fun insert(dish: Dish) {
        insert(
            dish.id,
            dish.name,
            dish.description,
            dish.price,
            dish.category,
            dish.chef,
        )
    }
}
