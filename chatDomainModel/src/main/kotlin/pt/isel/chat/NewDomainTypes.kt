package pt.isel.chat

import pt.isel.Column
import pt.isel.Pk
import pt.isel.Table
import java.time.LocalDate

enum class CuisineType {
    ITALIAN,
    FRENCH,
    JAPANESE,
    MEXICAN,
    INDIAN,
    CHINESE,
    AMERICAN,
    OTHER,
}

enum class DishCategory {
    APPETIZER,
    MAIN_COURSE,
    DESSERT,
    SIDE_DISH,
    BEVERAGE,
}

@Table("chefs")
data class Chef(
    @Pk val id: Long,
    val name: String,
    val specialty: String,
    @Column("experience_years") val experienceYears: Long,
    @Column("cuisine_type") val cuisineType: CuisineType,
)

@Table("dishes")
data class Dish(
    @Pk val id: Long,
    val name: String,
    val description: String,
    val price: Double,
    val category: DishCategory,
    @Column("chef_id") val chef: Chef,
)

@Table("restaurants")
data class Restaurant(
    @Pk val id: Long,
    val name: String,
    val address: String,
    @Column("opening_date") val openingDate: LocalDate?,
    @Column("has_outdoor_seating") val hasOutdoorSeating: Boolean,
    @Column("average_rating") val averageRating: Double,
    @Column("is_active") val isActive: Boolean,
)

@Table("menus")
data class Menu(
    @Pk val id: Long,
    val name: String,
    @Column("restaurant_id") val restaurant: Restaurant,
    @Column("is_seasonal") val isSeasonal: Boolean,
    @Column("available_from") val availableFrom: LocalDate,
    @Column("available_to") val availableTo: LocalDate?,
    @Column("display_order") val displayOrder: Int,
)

@Table("menu_dishes")
data class MenuDish(
    @Column("menu_id") val menu: Menu,
    @Column("dish_id") val dish: Dish,
)