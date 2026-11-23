package com.dgmltn.clipit.editor

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val editorModule: Module = module {
    viewModel { (target: EditTarget) ->
        EditClipViewModel(
            target = target,
            clips = get(),
            drafts = get(),
            audio = get(),
            player = get(),
        )
    }
}
