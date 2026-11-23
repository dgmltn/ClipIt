package com.dgmltn.clipit.domain

import kotlinx.coroutines.flow.MutableStateFlow

/** A draft the user asked to open from outside the app, waiting for the app to show it. */
class DraftInbox {
    val pending = MutableStateFlow<ClipId?>(null)
}
