package com.mkaminskii.valorantagents.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.mkaminskii.valorantagents.AppContainer
import com.mkaminskii.valorantagents.ValorantApplication

/** Dá às telas acesso às dependências do app, para criarem seus ViewModels. */
@Composable
fun appContainer(): AppContainer =
    (LocalContext.current.applicationContext as ValorantApplication).container
