package pt.isel

import org.junit.jupiter.api.Test
import pt.isel.chat.Channel
import kotlin.test.assertEquals

class RepositoryDynamicTest {
    private val repository: Repository<String, Channel> =
        loadDynamicRepo(FakeConnection(), Channel::class)

    @Test
    fun `getAll should return all channels`() {
        val channels: List<Channel> = repository.getAll()
        assertEquals(5, channels.size)
    }
}
