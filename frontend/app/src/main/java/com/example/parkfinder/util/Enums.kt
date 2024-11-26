package com.example.parkfinder.util

import androidx.compose.ui.graphics.Color
import com.example.parkfinder.ui.theme.Free100
import com.example.parkfinder.ui.theme.Free50
import com.example.parkfinder.ui.theme.Repair100
import com.example.parkfinder.ui.theme.Repair50
import com.example.parkfinder.ui.theme.Reserved100
import com.example.parkfinder.ui.theme.Reserved50
import com.example.parkfinder.ui.theme.Taken100
import com.example.parkfinder.ui.theme.Taken50

enum class Availability(val value: Long) {
    FREE(1),
    RESERVED(2),
    TAKEN(3),
    REPAIR(4)
}