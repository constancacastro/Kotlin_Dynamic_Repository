# 1.2 - Micro-benchmarking


We arrived at `Results` (***Table 1***) via the command lines given in the `README.md` file:

```bash
./gradlew jmhJar
```

```bash
java -jar jdbcRepoMicrobench/build/libs/jdbcRepoMicrobench-jmh.jar -i 4 -wi 4 -f 1 -r 2 -w 2
```

***Results:***

| Benchmark                                            | Mode | Count | Score     | Error   | Units |
|------------------------------------------------------|------|-------|-----------|---------|-------|
| RepositoryBench.benchRepositoryJdbcGetAllChannels    | avgt | 4     | 971,990   | 10,032  | ns/op |
| RepositoryBench.benchRepositoryReflectGetAllChannels | avgt | 4     | 23502,320 | 168,811 | ns/op |

***Tabela 1: Micro-Benchmarking Results***

## Analysis of Results

- **Reflection:** the `RepositoryReflect` implementation is significantly slower due to the use of reflection, and thus the runtime cost is higher, which may not be the best choice for high-performance applications.
- **Associations:** the `RepositoryReflect` implementation has a higher overhead when dealing with associations, which is to be expected due to the additional complexity involved in resolving associations.
- **Enum Types:** the `RepositoryReflect` implementation also has a higher overhead when dealing with enum types, which can be attributed to the need for dynamic resolution of enum types.

# Conclusion

In conclusion, while the `RepositoryReflect` implementation offers flexibility and ease of use, it is not the best choice for applications that require maximum performance. The ad-hoc implementation of `ChannelRepositoryJdbc` is more efficient in terms of performance, especially when dealing with simple and straightforward operations. Therefore, the choice between the two approaches should be made based on the specific needs of the project and the performance requirements.
In the next steps, we hope to be able to explore different approaches to optimize implementations and performance.

Translated with DeepL.com (free version)


# 1.3 - New Domain Model

This domain model was created for a restaurant management system, involving chefs, dishes, menus, and restaurants.

## Entities

### Chef
Represents the chefs who create dishes.
- **id** (long): Unique identifier for the chef.
- **name** (string): Chef's name.
- **specialty** (string): Chef's specialty (e.g., Beef Wellington, Modern Italian).
- **experience_years** (int): Chef's years of experience.
- **cuisine_type** (enum): The type of cuisine the chef specializes in (e.g., FRENCH, ITALIAN, JAPANESE).

### Dish
Represents the dishes offered by the chefs.
- **id** (long): Unique identifier for the dish.
- **name** (string): Name of the dish.
- **description** (text): Description of the dish.
- **price** (decimal): Price of the dish.
- **category** (enum): Category of the dish (e.g., MAIN_COURSE, DESSERT, APPETIZER).
- **chef_id** (int): Relationship with the chef who created the dish (foreign key).

### Restaurant
Represents the restaurants that offer menus.
- **id** (long): Unique identifier for the restaurant.
- **name** (string): Name of the restaurant.
- **address** (string): Restaurant's address.

### Menu
Represents the menus offered by the restaurants.
- **id** (long): Unique identifier for the menu.
- **name** (string): Name of the menu (e.g., Tasting Menu, Executive Menu).
- **restaurant_id** (int): Relationship with the restaurant (foreign key).

### Menu-Dish (Many-to-Many Relationship Table)
This table establishes the relationship between menus and dishes, allowing a menu to have multiple dishes and a dish to be included in multiple menus. The properties are:
- **menu_id**: Relationship with the menu (foreign key).
- **dish_id**: Relationship with the dish (foreign key).

## Relationships

1. **Chef and Dish**: A chef can create multiple dishes, but each dish is created by a single chef.
2. **Restaurant and Menu**: A restaurant can offer multiple menus, but each menu belongs to a single restaurant.
3. **Menu and Dish**: A menu can contain multiple dishes, and a dish can be included in multiple menus. This relationship is managed by the `menu_dishes` relationship table.

### `CuisineType`
The `CuisineType` enumeration defines the types of cuisine a chef can specialize in.
- **ITALIAN**: Italian cuisine.
- **FRENCH**: French cuisine.
- **JAPANESE**: Japanese cuisine.
- **MEXICAN**: Mexican cuisine.
- **INDIAN**: Indian cuisine.
- **CHINESE**: Chinese cuisine.
- **AMERICAN**: American cuisine.
- **OTHER**: Other cuisines.

### `DishCategory`
The `DishCategory` enumeration defines the categories of dishes offered in the system.
- **APPETIZER**: Appetizers.
- **MAIN_COURSE**: Main course.
- **DESSERT**: Desserts.
- **SIDE_DISH**: Side dishes.
- **BEVERAGE**: Beverages.

## Example of Inserted Data

- **Chefs**: Famous chefs like Gordon Ramsay and Massimo Bottura, with different specialties and years of experience, are included.
- **Restaurants**: Various restaurants with distinct locations in Lisbon are defined.
- **Dishes**: Well-known dishes such as Beef Wellington, Pasta Carbonara, and Butter Chicken, associated with the corresponding chefs, are added.
- **Menus**: Menus such as "Tasting Menu" and "Executive Menu," associating dishes with each.

**Example** of a supported domain model:
```mermaid
---
config:
theme: mc
look: classic
layout: dagre
---

classDiagram
direction LR
    Dish --> Chef
    Menu --> Dish
    Restaurant --> Menu
```

