package ai.complead.examples.bank

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class BankApiTest {
    private val server = MockWebServer()
    private val calls = mutableListOf<String>()
    private var sessionId: String? = "sess-1"
    private lateinit var api: BankApi

    @Before
    fun setUp() {
        server.start()
        api = BankApi(
            baseUrl = server.url("/").toString().trimEnd('/'),
            sessionId = { sessionId },
            flush = { calls.add("flush") },
            sdkLogout = { calls.add("sdk-logout") },
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun ok(body: String = "{}") = MockResponse().setResponseCode(200).setBody(body)

    @Test
    fun `the session id goes with login and transfer`() = runBlocking {
        server.enqueue(ok())
        server.enqueue(ok())

        api.login("ada", "pw")
        api.transfer("t", """{"toIban":"DE00"}""")

        val login = server.takeRequest()
        val transfer = server.takeRequest()
        assertEquals("sess-1", login.getHeader("X-Session-Id"))
        assertEquals("sess-1", transfer.getHeader("X-Session-Id"))
        assertEquals("Bearer t", transfer.getHeader("Authorization"))
    }

    @Test
    fun `no session id header when the SDK has none yet`() = runBlocking {
        sessionId = null
        server.enqueue(ok())

        api.login("ada", "pw")

        assertNull(server.takeRequest().getHeader("X-Session-Id"))
    }

    @Test
    fun `flush runs before login`() = runBlocking {
        server.enqueue(ok())
        api = BankApi(
            baseUrl = server.url("/").toString().trimEnd('/'),
            sessionId = { sessionId },
            flush = { calls.add("flush with ${server.requestCount} requests sent") },
            sdkLogout = {},
        )

        api.login("ada", "pw")

        assertEquals(listOf("flush with 0 requests sent"), calls)
        assertEquals("/login", server.takeRequest().path)
    }

    @Test
    fun `flush runs before sign-up and transfer`() = runBlocking {
        server.enqueue(ok())
        server.enqueue(ok())

        api.signUp("""{"fullName":"Ada"}""")
        api.transfer("t", "{}")

        assertEquals(listOf("flush", "flush"), calls)
        assertEquals("/customers", server.takeRequest().path)
        assertEquals("/transfers", server.takeRequest().path)
    }

    @Test
    fun `sign-out calls the bank logout before the SDK logout`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(204))

        api.signOut("t")

        val request = server.takeRequest()
        assertEquals("/logout", request.path)
        assertEquals("Bearer t", request.getHeader("Authorization"))
        assertEquals("sess-1", request.getHeader("X-Session-Id"))
        assertEquals(listOf("sdk-logout"), calls)
    }

    @Test
    fun `sign-out still calls the SDK logout when the bank logout fails`() = runBlocking {
        server.shutdown()

        runCatching { api.signOut("t") }

        assertEquals(listOf("sdk-logout"), calls)
    }
}
