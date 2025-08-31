package pt.isel

import java.sql.Connection
import java.sql.Date
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Types
import java.time.LocalDate
import kotlin.reflect.KClass
import kotlin.reflect.KProperty1
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.isAccessible

open class RepositoryReflect<K : Any, T : Any>(
    protected val connection: Connection,
    protected val domainKlass: KClass<T>,
) : Repository<K, T> {
    private val tableName = getTableName() // Table Name in database
    private val props = domainKlass.memberProperties // Properties of the class
    private val pkProp = findPKProperty() // Get Primary Key
    private val pkColumn = getColName(pkProp) // Column's name of the PKs

    private val constructor =
        try {
            domainKlass.primaryConstructor ?: domainKlass.constructors.firstOrNull()
        } catch (e: Exception) {
            println("Couldn't get constructor: ${e.message}")
            null
        }

    private val params = domainKlass.primaryConstructor?.parameters

    private fun getTableName(): String {
        val table = domainKlass.annotations.find { it is Table } as Table?
        return table?.name ?: domainKlass.simpleName ?: "defaultTableName"
    }

    @Suppress("UNCHECKED_CAST")
    private fun findPKProperty(): KProperty1<T, K?> {
        val pkProperty = domainKlass.memberProperties.find { it.findAnnotation<Pk>() != null }
        if (pkProperty != null) {
            return pkProperty as KProperty1<T, K?>
        }
        val pk = domainKlass.primaryConstructor?.parameters?.find { it.findAnnotation<Pk>() != null }
        if (pk != null) {
            val paramName = pk.name
            return domainKlass.memberProperties.first { it.name == paramName } as KProperty1<T, K?>
        }
        return domainKlass.memberProperties.firstOrNull { it.name == "id" } as? KProperty1<T, K?> // default
            ?: throw IllegalStateException("No primary key found")
    }

    private fun getColName(prop: KProperty1<*, *>): String {
        val propColumn = prop.findAnnotation<Column>()
        if (propColumn != null) {
            return propColumn.name
        }
        val param = constructor?.parameters?.find { it.name == prop.name }
        if (param != null) {
            val colAnnot = param.findAnnotation<Column>()
            if (colAnnot != null) {
                return colAnnot.name
            }
        }
        return prop.name
    }

    @Throws(SQLException::class)
    open fun mapResultSetToEntity(rs: ResultSet): T? {
        try {
            val params =
                constructor?.parameters?.associateWith { param ->
                    val colName = param.findAnnotation<Column>()?.name ?: param.name

                    if (rs.getObject(colName) == null) {
                        if (param.type.isMarkedNullable) {
                            null
                        } else {
                            throw IllegalArgumentException("it is not nullable...")
                        }
                    } else {
                        when (param.type.classifier) {
                            String::class -> rs.getString(colName)
                            Short::class -> rs.getShort(colName)
                            Int::class -> rs.getInt(colName)
                            Long::class -> rs.getLong(colName)
                            Float::class -> rs.getFloat(colName)
                            Double::class -> rs.getDouble(colName)
                            LocalDate::class -> rs.getDate(colName)?.toLocalDate()
                            Date::class -> rs.getDate(colName)
                            Boolean::class -> rs.getBoolean(colName)
                            Byte::class -> rs.getByte(colName)
                            else -> {
                                // Handle enum types
                                if (param.type.classifier is KClass<*> && (param.type.classifier as KClass<*>).java.isEnum) {
                                    val enumClass = (param.type.classifier as KClass<*>)
                                    val enumValue = rs.getString(colName)
                                    enumClass.java.enumConstants.find { (it as Enum<*>).name == enumValue }
                                } else {
                                    // to handle nested objs
                                    val nestedClass = param.type.classifier as? KClass<Any>
                                    if (nestedClass != null) {
                                        val fkValue = rs.getObject(colName)
                                        if (fkValue != null) {
                                            try {
                                                val repositoryReflect = RepositoryReflect<Any, Any>(connection, nestedClass)
                                                return@associateWith repositoryReflect.getById(fkValue)
                                            } catch (e: Exception) {
                                                println("${e.message}")
                                                null
                                            }
                                        } else {
                                            null
                                        }
                                    } else {
                                        throw IllegalArgumentException("Unsupported type")
                                    }
                                }
                            }
                        }
                    }
                }
            return params?.let { constructor?.callBy(it) } // call constructor with the params
        } catch (e: Exception) {
            println("${e.message}")
            return null
        }
    }

    private fun setPreparedStmt(
        statement: PreparedStatement,
        index: Int,
        value: Any?,
    ) {
        when (value) {
            null -> statement.setNull(index, Types.NULL)
            is String -> statement.setString(index, value)
            is Int -> statement.setInt(index, value)
            is Long -> statement.setLong(index, value)
            is Boolean -> statement.setBoolean(index, value)
            is LocalDate -> statement.setDate(index, value.let { Date.valueOf(it) })
            is Date -> statement.setDate(index, value)
            is Byte -> statement.setByte(index, value)

            is Enum<*> -> statement.setString(index, value.name)
            else -> {
                // foreign key checking
                try {
                    val fkClass = value::class
                    val pkProp =
                        fkClass.memberProperties.find { it.findAnnotation<Pk>() != null }
                            ?: fkClass.memberProperties.find { it.name == "id" } // equals to id because it is the default name!!!!!
                    if (pkProp != null) {
                        pkProp.isAccessible = true
                        val pkValue = getPropValue(pkProp, value) // fixed
                        statement.setObject(index, pkValue)
                    } else {
                        statement.setObject(index, value)
                    }
                } catch (e: Exception) {
                    print(e.message)
                    statement.setObject(index, value)
                }
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun getPropValue(
        property: KProperty1<out Any, *>,
        any: Any,
    ): Any? {
        property.isAccessible = true
        return (property as KProperty1<Any, *>).get(any)
    }

    override fun getById(id: K): T? {
        val sql = "SELECT * FROM $tableName WHERE $pkColumn = ?"
        connection.prepareStatement(sql).use { stmt ->
            stmt.setObject(1, id)
            val rs = stmt.executeQuery()
            return if (rs.next()) mapResultSetToEntity(rs) else null
        }
    }

    override fun getAll(): List<T> {
        val sql = "SELECT * FROM $tableName"
        connection.prepareStatement(sql).use { stmt ->
            val rs = stmt.executeQuery()
            val results = mutableListOf<T>()
            while (rs.next()) {
                mapResultSetToEntity(rs)?.let { results.add(it) }
            }
            return results
        }
    }

    fun convertToPostgresEnumName(kotlinEnumName: String): String {
        return kotlinEnumName
            .replace(Regex("([a-z])([A-Z])"), "$1_$2") // Insere _ entre minúscula e maiúscula
            .lowercase() // Converte tudo para minúsculas
    }

    override fun update(entity: T) {
        val props = props.filter { it != pkProp }

        val setClause =
            props.joinToString(", ") { prop ->
                val colName = getColName(prop)
                if ((prop.returnType.classifier as KClass<*>).java.isEnum) {
                    val enumName = (prop.returnType.classifier as KClass<*>).simpleName
                    val teste = convertToPostgresEnumName("$enumName")
                    "$colName = ?::$teste"
                } else {
                    "$colName = ?"
                }
            }
        val sql = "UPDATE $tableName SET $setClause WHERE $pkColumn = ?"
        connection.prepareStatement(sql).use {
            var index = 1
            props.forEach { property ->
                property.isAccessible = true
                setPreparedStmt(it, index++, property.get(entity))
            }
            pkProp.isAccessible = true
            setPreparedStmt(it, index, pkProp.get(entity))

            try {
                it.executeUpdate()
            } catch (e: Exception) {
                println(e.message)
                throw e
            }
        }
    }

    override fun deleteById(id: K) {
        val sql = "DELETE FROM $tableName WHERE $pkColumn = ?"
        connection.prepareStatement(sql).use { stmt ->
            stmt.setObject(1, id)
            stmt.executeUpdate()
        }
    }

    override fun findAll(): Queryable<T> {
        val sql = "SELECT * FROM $tableName"
        return QueryableBuilder(connection, sql, params, ::mapResultSetToEntity)
    }

    override fun findAllWithSequence(): Queryable<T> {
        val sql = "SELECT * FROM $tableName"
        return QueryableSequenceBuilder(connection, sql, params, ::mapResultSetToEntity)
    }
}
