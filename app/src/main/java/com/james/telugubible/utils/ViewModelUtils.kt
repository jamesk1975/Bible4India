package com.james.telugubible.utils

import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * A utility function to simplify creating ViewModels with Assisted Injection.
 */
inline fun <reified VM : ViewModel> Fragment.assistedViewModel(
    crossinline provider: () -> VM
): Lazy<VM> {
    return viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return provider() as T
            }
        }
    }
}
