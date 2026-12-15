package com.example.agenticstarter.core.data.error

class FakeErrorReporter : ErrorReporter {
    val reported = mutableListOf<Throwable>()

    override fun report(error: Throwable) {
        reported += error
    }
}
