package com.example.bugtobiz.di

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.bugtobiz.BugToBizApplication

/** Dá acesso ao [AppContainer] dentro dos `initializer { }` das fábricas de ViewModel. */
fun CreationExtras.appContainer(): AppContainer =
    (checkNotNull(this[APPLICATION_KEY]) as BugToBizApplication).container
