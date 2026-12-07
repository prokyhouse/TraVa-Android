package com.prokodev.trava.core.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

abstract class MviViewModel<State, Intent>(initialState: State) : ViewModel() {
    private val mutableState = MutableStateFlow(initialState)
    val state: StateFlow<State> = mutableState.asStateFlow()
    protected val currentState: State get() = mutableState.value

    abstract fun onIntent(intent: Intent)

    protected fun reduce(reducer: State.() -> State) = mutableState.update(reducer)
}
