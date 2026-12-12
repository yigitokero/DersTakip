package com.yigitokero.derstakip.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yigitokero.derstakip.AppContainer
import com.yigitokero.derstakip.DersTakipApplication

inline fun <reified VM : ViewModel> appViewModelFactory(
    crossinline build: (AppContainer) -> VM,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
            as DersTakipApplication
        build(application.container)
    }
}
