package pt.isel

import java.io.File
import java.lang.classfile.ClassFile
import java.lang.classfile.ClassFile.ACC_PUBLIC
import java.lang.classfile.attribute.ExceptionsAttribute
import java.lang.constant.ClassDesc
import java.lang.constant.ConstantDesc
import java.lang.constant.ConstantDescs.CD_Class
import java.lang.constant.ConstantDescs.CD_boolean
import java.lang.constant.ConstantDescs.CD_char
import java.lang.constant.ConstantDescs.CD_double
import java.lang.constant.ConstantDescs.CD_float
import java.lang.constant.ConstantDescs.CD_int
import java.lang.constant.ConstantDescs.CD_long
import java.lang.constant.ConstantDescs.CD_short
import java.lang.constant.ConstantDescs.CD_void
import java.lang.constant.ConstantDescs.INIT_NAME
import java.lang.constant.MethodTypeDesc
import java.net.URLClassLoader
import java.sql.Connection
import java.sql.Date
import java.sql.ResultSet
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.jvm.jvmErasure

private const val PACKAGE_NAME: String = "pt.isel"
private val packageFolder = PACKAGE_NAME.replace(".", "/")

/**
 * The root directory of the package where the class files are located.
 * This is used to load the dynamically generated class files.
 */
private val root =
    RepositoryReflect::class.java
        .getResource("/")
        ?.toURI()
        ?.path
        ?: "${System.getProperty("user.dir")}/"

/**
 * The class loader used to load the dynamically generated class files.
 */
private val rootLoader = URLClassLoader(arrayOf(File(root).toURI().toURL()))

private val repositories = mutableMapOf<KClass<*>, RepositoryReflect<*, *>>()

/**
 * Loads a dynamic repository for the given domain class.
 * @param connection The database connection to be used by the repository.
 * @param domainKlass The class of the domain object.
 * @return A repository instance for the given domain class.
 */
@Suppress("unused")
fun <K : Any, T : Any> loadDynamicRepo(
    connection: Connection,
    domainKlass: Class<T>,
) = loadDynamicRepo<K, T>(connection, domainKlass.kotlin)

@Suppress("UNCHECKED_CAST")
fun <K : Any, T : Any> loadDynamicRepo(
    connection: Connection,
    domainKlass: KClass<T>,
) = repositories.getOrPut(domainKlass) {
    buildRepositoryClassfile(domainKlass)
        .constructors
        .first()
        .call(connection, domainKlass) as RepositoryReflect<*, *>
} as RepositoryReflect<K, T>

/**
 * Builds a dynamic repository class file for the given domain class.
 * @param domainKlass The class of the domain object.
 * @return The class of the dynamically created repository.
 */

private fun <T : Any> buildRepositoryClassfile(domainKlass: KClass<T>): KClass<out Any> {
    val className = "RepositoryDyn${domainKlass.simpleName}"
    buildRepositoryByteArray(className, domainKlass)
    return rootLoader
        .loadClass("$PACKAGE_NAME.$className")
        .kotlin
}

/**
 * Generates a byte array representing a dynamically created
 * class that extends RepositoryReflect, and then saves it to the
 * corresponding class file.
 *
 * @classDesc nome da class dinâmica
 * @repoRelfectDesc criar um descritor para o RepositoryReflect
 * @connDesc / @kdesc parâmetros do RepostiroyReflect
 */
fun <T : Any> buildRepositoryByteArray(
    className: String,
    domainKlass: KClass<T>,
) {
    val classDesc = ClassDesc.of("$PACKAGE_NAME.$className")
    val repoReflectDesc = ClassDesc.of(RepositoryReflect::class.java.name)
    val connDesc = ClassDesc.of(Connection::class.java.name)
    val kDesc = ClassDesc.of(KClass::class.java.name)
    val resultSetDesc = ClassDesc.of(ResultSet::class.java.name)
    val mapResultSetName = RepositoryReflect<*, *>::mapResultSetToEntity.name
    val objectDesc = ClassDesc.of(Object::class.java.name)
    val channelTypeDesc = ClassDesc.of("$PACKAGE_NAME.chat.ChannelType")
    val domainDesc = domainKlass.descriptor()
    val stringDesc = ClassDesc.of(String::class.java.name)
    val longDesc = ClassDesc.of(Long::class.java.name)
    val dateDesc = ClassDesc.of(Date::class.java.name)
    val sqlExceptionDesc = ClassDesc.of(java.sql.SQLException::class.java.name)

    // Obtém o construtor primário da classe de domínio
    val primaryConstructor = domainKlass.constructors.first()

    // Obtém os parâmetros do construtor e seus tipos
    val constructorParams = primaryConstructor.parameters
    val constructorParamTypes = constructorParams.map { it.type.jvmErasure.descriptor() }.toTypedArray()

    // Mapeia os nomes dos parâmetros para as colunas do ResultSet (assumindo que os nomes coincidem)
    val paramNames = constructorParams.map { it.name ?: throw IllegalArgumentException("Parâmetro sem nome em ${domainKlass.simpleName}") }

    val bytes: ByteArray =
        ClassFile.of().build(classDesc) { clb ->
            // Estende RepositoryReflect
            clb.withSuperclass(repoReflectDesc)

            // Construtor
            clb.withMethod(INIT_NAME, MethodTypeDesc.of(CD_void, connDesc, kDesc), ACC_PUBLIC) { mb ->
                mb.withCode { cb ->
                    // Chama o construtor da superclasse
                    cb.aload(0) // this
                    cb.aload(1) // Connection
                    cb.aload(2) // KClass
                    cb.invokespecial(
                        repoReflectDesc,
                        INIT_NAME,
                        MethodTypeDesc.of(CD_void, connDesc, kDesc),
                    )
                    cb.return_()
                }
            }

            clb.withMethod(
                mapResultSetName,
                MethodTypeDesc.of(objectDesc, resultSetDesc),
                ACC_PUBLIC,
            ) { mb ->
                mb.withCode { cb ->

                    cb.new_(domainDesc)
                    cb.dup()

                    constructorParams.forEachIndexed { index, param ->
                        val paramType = param.type.jvmErasure
                        val paramName = paramNames[index]
                        val columnName = param.findAnnotation<Column>()?.name ?: paramName

                        when (paramType) {
                            Long::class -> {
                                cb.aload(1)

                                cb.ldc(columnName as ConstantDesc)
                                cb.invokeinterface(
                                    resultSetDesc,
                                    "getLong",
                                    MethodTypeDesc.of(CD_long, stringDesc),
                                )
                            }
                            String::class -> {
                                cb.aload(1)

                                cb.ldc(columnName as ConstantDesc)
                                cb.invokeinterface(
                                    resultSetDesc,
                                    "getString",
                                    MethodTypeDesc.of(stringDesc, stringDesc),
                                )
                            }
                            Date::class -> {
                                cb.aload(1)

                                cb.ldc(columnName as ConstantDesc)
                                cb.invokeinterface(
                                    resultSetDesc,
                                    "getDate",
                                    MethodTypeDesc.of(dateDesc, stringDesc),
                                )
                            }
                            Int::class -> {
                                cb.aload(1)

                                cb.ldc(columnName as ConstantDesc)
                                cb.invokeinterface(
                                    resultSetDesc,
                                    "getInt",
                                    MethodTypeDesc.of(CD_int, stringDesc),
                                )
                            }
                            Double::class -> {
                                cb.aload(1)

                                cb.ldc(columnName as ConstantDesc)
                                cb.invokeinterface(
                                    resultSetDesc,
                                    "getDouble",
                                    MethodTypeDesc.of(CD_double, stringDesc),
                                )
                            }
                            Boolean::class -> {
                                cb.aload(1)

                                cb.ldc(columnName as ConstantDesc)
                                cb.invokeinterface(
                                    resultSetDesc,
                                    "getBoolean",
                                    MethodTypeDesc.of(CD_boolean, stringDesc),
                                )
                            }
                            else -> {
                                // enum types
                                if (paramType.java.isEnum) {
                                    cb.aload(1)

                                    cb.ldc(columnName as ConstantDesc)
                                    val enumClass = (param.type.classifier as KClass<*>).simpleName
                                    val enumDesc = ClassDesc.of("$PACKAGE_NAME.chat.$enumClass")
                                    cb.invokeinterface(
                                        resultSetDesc,
                                        "getString",
                                        MethodTypeDesc.of(stringDesc, stringDesc),
                                    )
                                    cb.invokestatic(
                                        enumDesc,
                                        "valueOf",
                                        MethodTypeDesc.of(enumDesc, stringDesc),
                                    )
                                } else {
                                    val classifier = param.type.classifier
                                    if (classifier is KClass<*>) {
                                        // Carrega o valor FK do ResultSet
                                        val nestedKClass = classifier as KClass<*>
                                        cb.aload(1) // ResultSet
                                        cb.ldc(columnName as ConstantDesc) // Nome da coluna
                                        cb.invokeinterface(
                                            resultSetDesc,
                                            "getObject",
                                            MethodTypeDesc.of(objectDesc, stringDesc),
                                        )

                                        // Carrega o repositório dinâmico
                                        cb.aload(0) // this
                                        cb.invokevirtual(
                                            classDesc,
                                            "getConnection",
                                            MethodTypeDesc.of(connDesc),
                                        )
                                        cb.ldc(nestedKClass.descriptor())
                                        cb.invokestatic(
                                            ClassDesc.of("pt.isel.RepositoryDynamicKt"),
                                            "loadDynamicRepo",
                                            MethodTypeDesc.of(repoReflectDesc, connDesc, CD_Class),
                                        )

                                        // Chama getById com o valor FK
                                        cb.swap()
                                        cb.invokevirtual(
                                            repoReflectDesc,
                                            "getById",
                                            MethodTypeDesc.of(objectDesc, objectDesc),
                                        )

                                        // Faz cast para o tipo esperado
                                        cb.checkcast(nestedKClass.descriptor())
                                    } else {
                                        throw IllegalArgumentException("Unsupported type")
                                    }
                                }
                            }
                        }
                    }

                    cb.invokespecial(
                        domainDesc,
                        INIT_NAME,
                        MethodTypeDesc.of(CD_void, *constructorParamTypes),
                    )

                    cb.areturn()
                }

                mb.with(ExceptionsAttribute.of())
            }
        }

    File(root, "$packageFolder/$className.class")
        .also { it.parentFile.mkdirs() }
        .writeBytes(bytes)
}

/**
 * Returns a ClassDesc of the type descriptor of the given KClass.
 */
fun KClass<*>.descriptor(): ClassDesc =
    if (this.java.isPrimitive) {
        when (this) {
            Char::class -> CD_char
            Short::class -> CD_short
            Int::class -> CD_int
            Long::class -> CD_long
            Float::class -> CD_float
            Double::class -> CD_double
            Boolean::class -> CD_boolean
            else -> {
                throw IllegalStateException("No primitive type for ${this.qualifiedName}!")
            }
        }
    } else {
        ClassDesc.of(this.java.name)
    }

/**
 * Returns a ClassDesc of the type descriptor of the given KType.
 */
fun KType.descriptor(): ClassDesc {
    val klass = this.classifier as KClass<*>
    return klass.descriptor()
}
