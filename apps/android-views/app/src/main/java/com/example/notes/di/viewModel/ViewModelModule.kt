package com.example.notes.di.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import dagger.Binds
import dagger.Module
import dagger.multibindings.Multibinds

@Module
interface ViewModelModule {

    // Empty here; each feature subcomponent adds its own ViewModels.
    @Multibinds
    fun viewModels(): Map<Class<out ViewModel>, ViewModel>

    @Binds
    fun bindViewModelFactory(factory: ViewModelFactory): ViewModelProvider.Factory
}
