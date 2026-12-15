package com.example.agenticstarter.core.data.error

import android.database.sqlite.SQLiteFullException
import android.system.ErrnoException
import android.system.OsConstants
import com.example.agenticstarter.core.common.error.CoreError
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import retrofit2.HttpException
import retrofit2.Response

// Robolectric only because SQLiteFullException and ErrnoException are Android classes.
@RunWith(RobolectricTestRunner::class)
class CoreErrorMapperTest {
    private fun http(code: Int) = HttpException(Response.error<Unit>(code, "".toResponseBody()))

    @Test
    fun `a meaning attached earlier wins`() {
        val attached = CoreError.RateLimited()
        assertEquals(attached, CoreErrorMapper.map(DataSourceException(attached)))
    }

    @Test
    fun `connection failures are NetworkUnavailable`() {
        listOf(UnknownHostException(), ConnectException(), SocketTimeoutException()).forEach {
            assertEquals(CoreError.NetworkUnavailable(it), CoreErrorMapper.map(it))
        }
    }

    @Test
    fun `HTTP 429 is RateLimited but other codes are left to the feature`() {
        val tooMany = http(429)
        val notFound = http(404)
        assertEquals(CoreError.RateLimited(tooMany), CoreErrorMapper.map(tooMany))
        assertEquals(CoreError.Unexpected(notFound), CoreErrorMapper.map(notFound))
    }

    @Test
    fun `a full disk is StorageFull`() {
        val sqlite = SQLiteFullException()
        val io = IOException(ErrnoException("write", OsConstants.ENOSPC))
        assertEquals(CoreError.StorageFull(sqlite), CoreErrorMapper.map(sqlite))
        assertEquals(CoreError.StorageFull(io), CoreErrorMapper.map(io))
    }

    @Test
    fun `an IOException that is not a connection failure stays Unexpected in core`() {
        val disk = IOException("corrupt file")
        assertEquals(CoreError.Unexpected(disk), CoreErrorMapper.map(disk))
        assertEquals(CoreError.NetworkUnavailable(disk), NetworkErrorMapper.map(disk))
    }

    @Test
    fun `bugs are Unexpected`() {
        val bug = IllegalStateException()
        assertEquals(CoreError.Unexpected(bug), CoreErrorMapper.map(bug))
        assertEquals(CoreError.Unexpected(bug), NetworkErrorMapper.map(bug))
    }
}
