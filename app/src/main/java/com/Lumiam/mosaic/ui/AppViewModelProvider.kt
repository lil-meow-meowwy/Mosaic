package com.Lumiam.mosaic.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.Lumiam.mosaic.MosaicApplication
import com.Lumiam.mosaic.ui.home.HomeViewModel

/** Builds ViewModels from the manual [...di.AppContainer]. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            HomeViewModel(tabs = mosaicApplication().container.tabRepository.observeTabs())
        }
    }
}

private fun CreationExtras.mosaicApplication(): MosaicApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MosaicApplication
