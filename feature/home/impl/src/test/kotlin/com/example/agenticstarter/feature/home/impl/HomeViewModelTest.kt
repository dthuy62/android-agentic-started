package com.example.agenticstarter.feature.home.impl

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeViewModelTest {
    @Test
    fun `tiles are shown in their declared order whatever order Hilt gives them`() {
        val viewModel = HomeViewModel(testMiniApps.reversed().toSet())

        assertEquals(testMiniApps, viewModel.miniApps)
    }
}
