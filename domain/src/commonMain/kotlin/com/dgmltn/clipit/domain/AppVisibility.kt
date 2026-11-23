package com.dgmltn.clipit.domain

import kotlinx.coroutines.flow.MutableStateFlow

/** Whether the app's own screens are showing, which decides who announces a finished take. */
class AppVisibility {
    val visible = MutableStateFlow(false)
}
