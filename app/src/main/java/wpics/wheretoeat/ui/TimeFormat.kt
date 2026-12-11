package wpics.wheretoeat.ui

import wpics.wheretoeat.model.context.HourRange

fun formatHour(hour: Int): String {
    val h = hour % 24
    val suffix = if (h < 12) "AM" else "PM"
    val display = if (h % 12 == 0) 12 else h % 12
    return "$display:00 $suffix"
}

fun formatRange(range: HourRange): String =
    "${formatHour(range.start)} - ${formatHour(range.end)}"