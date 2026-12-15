package com.example.agenticstarter.feature.home.impl

import androidx.lifecycle.ViewModel
import com.example.agenticstarter.core.ui.miniapp.MiniApp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/** The tiles never change while the app runs, so there is no state to observe. */
@HiltViewModel
class HomeViewModel @Inject constructor(miniApps: Set<@JvmSuppressWildcards MiniApp>) : ViewModel() {
    val miniApps: ImmutableList<MiniApp> = miniApps.sortedBy { it.order }.toImmutableList()
}
