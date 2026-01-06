package com.james.telugubible.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CrossReference(
    val reference: String
) : Parcelable
