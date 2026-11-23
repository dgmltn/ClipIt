package com.dgmltn.clipit.app

import android.content.Context
import com.dgmltn.clipit.board.boardModule
import com.dgmltn.clipit.data.androidDataModule
import com.dgmltn.clipit.data.androidDataPlatform
import com.dgmltn.clipit.data.dataModule
import com.dgmltn.clipit.editor.editorModule
import com.dgmltn.clipit.recorder.recorderPlatformModule
import org.koin.core.module.Module

/** Every Koin module the app runs on. */
fun clipItModules(context: Context): List<Module> =
    listOf(
        dataModule(androidDataPlatform(context)),
        androidDataModule,
        recorderPlatformModule,
        boardModule,
        editorModule,
    )
