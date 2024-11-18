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

enum class Availability(color100: Color, color50: Color) {
    FREE(Free100, Free50),
    RESERVED(Reserved100, Reserved50),
    TAKEN(Taken100, Taken50),
    REPAIR(Repair100, Repair50)
}