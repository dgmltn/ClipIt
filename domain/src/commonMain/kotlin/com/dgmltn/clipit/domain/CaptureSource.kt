package com.dgmltn.clipit.domain

sealed interface CaptureSource {
    data object Device : CaptureSource

    data object Mic : CaptureSource
}
