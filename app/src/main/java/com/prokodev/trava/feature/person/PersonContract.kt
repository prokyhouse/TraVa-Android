package com.prokodev.trava.feature.person

import com.prokodev.trava.core.UiError
import com.prokodev.trava.domain.Person

data class PersonState(
    val person: Person? = null,
    val isLoading: Boolean = true,
    val error: UiError? = null,
)

sealed interface PersonIntent {
    data object Retry : PersonIntent
}
