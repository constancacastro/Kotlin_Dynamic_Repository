package pt.isel

import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Types
import kotlin.reflect.KParameter
import kotlin.reflect.KProperty1
import kotlin.reflect.full.findAnnotation

class QueryableSequenceBuilder<T : Any>(
    private val connection: Connection,
    private val sql: String,
    // private val props:  Collection<KProperty1<T, *>>,
    private val params: List<KParameter>?,
    private val mapToRow: (ResultSet) -> T?,
) : Queryable<T> {
    private val whereClauses = mutableListOf<WhereClause<*>>()
    private val orderClauses = mutableListOf<String>()
    private val parameters = mutableListOf<Any?>()

    override fun <V> whereEquals(
        prop: KProperty1<T, V>,
        value: V,
    ): Queryable<T> {
        val prop = params?.find { it.name == prop.name }
        var colName = prop?.findAnnotation<Column>()?.name.toString()
        if (colName == "null") colName = prop?.name.toString()
        val newWhereClause = WhereClause(value, colName)
        whereClauses.add(newWhereClause)
        // we have to return the same object, so that the next call is made on this object
        return this
    }

    override fun <V> orderBy(prop: KProperty1<T, V>): Queryable<T> {
        val prop = params?.find { it.name == prop.name }
        var colName = prop?.findAnnotation<Column>()?.name.toString()
        if (colName == "null") colName = prop?.name.toString()
        orderClauses.addLast(colName)
        return this
    }

    override fun iterator(): Iterator<T> =
        sequence<T> {
            val sql = buildSQL()
            connection.prepareStatement(sql).use { statement ->
                setPrepareStatement(statement)
                statement.executeQuery().use { resultSet ->
                    while (resultSet.next()) {
                        val result = mapToRow(resultSet) ?: throw IllegalArgumentException("Result can't be null")
                        yield(result)
                    }
                }
            }
        }.iterator()

    private data class WhereClause<V>(
        val value: V,
        val colName: String,
    )

    private fun buildSQL(): String {
        var finalSQL = sql
        if (whereClauses.isNotEmpty()) {
            var iterator = 0
            while (iterator < whereClauses.size) {
                val whereClause = whereClauses[iterator]
                finalSQL +=
                    if (iterator == 0) {
                        parameters.add(whereClause.value)
                        " WHERE ${whereClause.colName} = ? "
                    } else {
                        parameters.add(whereClause.value)
                        "AND ${whereClause.colName} = ? "
                    }
                iterator++
            }
        }
        if (orderClauses.isNotEmpty()) {
            finalSQL += "ORDER BY "
            var iterator = 0
            while (iterator < orderClauses.size) {
                val colName = orderClauses[iterator]
                finalSQL += colName
                if (iterator < orderClauses.size - 1) {
                    finalSQL += ", "
                }
                iterator++
            }
        }
        return finalSQL
    }

    private fun setPrepareStatement(statement: PreparedStatement) =
        parameters.forEachIndexed { index, param ->
            if (param is Enum<*>) {
                statement.setObject(index + 1, param.name, Types.OTHER)
            } else {
                statement.setObject(index + 1, param)
            }
        }
}
