package com.dgmltn.clipit.board

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val boardModule: Module = module {
    viewModel { (editing: Boolean) ->
        BoardViewModel(editing = editing, clips = get(), player = get())
    }
}
