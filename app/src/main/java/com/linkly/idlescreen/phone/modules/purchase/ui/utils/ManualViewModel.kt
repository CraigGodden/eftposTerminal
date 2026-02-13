package com.linkly.idlescreen.phone.modules.purchase.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisallowComposableCalls
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel


/***
 * Replacement for koin
 */

@Composable
inline fun <reified VM : ViewModel> manualViewModel(
    crossinline factory: @DisallowComposableCalls () -> VM
): VM {
    val viewModelFactory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return factory() as T
            }
        }
    }
    return viewModel(factory = viewModelFactory)
}

@Composable
fun rememberResourceProvider(): AppResourceProvider {
    val context = LocalContext.current
    return remember {
        DefaultResourceProvider(context.applicationContext)
    }
}