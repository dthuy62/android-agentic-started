package com.example.agenticstarter.data.error

import arrow.core.left
import arrow.core.right
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.testing.FakeErrorReporter
import java.net.ConnectException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ErrorHandlerTest {
    private val reporter = FakeErrorReporter()
    private val errors = ErrorHandler(reporter)

    @Test
    fun `success is Right`() = runTest {
        assertEquals(42.right(), errors.runCatching { 42 })
    }

    @Test
    fun `an expected failure is mapped and not reported`() = runTest {
        val offline = ConnectException()

        assertEquals(CoreError.NetworkUnavailable(offline).left(), errors.runCatching { throw offline })
        assertEquals(emptyList<Throwable>(), reporter.reported)
    }

    @Test
    fun `a bug becomes Unexpected and is reported`() = runTest {
        val bug = IllegalStateException()

        assertEquals(CoreError.Unexpected(bug).left(), errors.runCatching { throw bug })
        assertEquals(listOf<Throwable>(bug), reporter.reported)
    }

    @Test
    fun `cancellation is rethrown, never turned into a value`() {
        assertThrows(CancellationException::class.java) {
            kotlinx.coroutines.runBlocking { errors.runCatching { throw CancellationException("left screen") } }
        }
    }

    @Test
    fun `a stream emits values as Right, then one Left, then ends`() = runTest {
        val offline = ConnectException()
        val source = flow {
            emit(1)
            emit(2)
            throw offline
        }

        assertEquals(
            listOf(1.right(), 2.right(), CoreError.NetworkUnavailable(offline).left()),
            errors.runCatchingStream(source).toList(),
        )
    }
}
