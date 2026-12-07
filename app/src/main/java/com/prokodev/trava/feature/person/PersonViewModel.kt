package com.prokodev.trava.feature.person

import androidx.lifecycle.viewModelScope
import com.prokodev.trava.core.mvi.MviViewModel
import com.prokodev.trava.core.resultOf
import com.prokodev.trava.core.toUiError
import com.prokodev.trava.data.CatalogManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class PersonViewModel(
    private val personId: Long,
    private val catalog: CatalogManager,
) : MviViewModel<PersonState, PersonIntent>(PersonState()) {

    private var request: Job? = null

    init {
        load()
    }

    override fun onIntent(intent: PersonIntent) {
        when (intent) {
            PersonIntent.Retry -> load()
        }
    }

    private fun load() {
        if (request?.isActive == true) return
        reduce { copy(isLoading = true, error = null) }
        request = viewModelScope.launch {
            resultOf { catalog.person(personId) }
                .onSuccess { person -> reduce { copy(person = person, isLoading = false, error = null) } }
                .onFailure { throwable -> reduce { copy(isLoading = false, error = throwable.toUiError()) } }
        }
    }
}
