package com.example.mobile_project

import java.time.LocalDate

private fun toMin(t: String): Int {
    val p = t.trim().split(":")
    return p[0].toInt() * 60 + p[1].toInt()
}

private fun toStr(m: Int): String =
    "%02d:%02d".format(m / 60, m % 60)

/**
 * يرجّع المهمة بعد تحديد وقتها (startTime/endTime/scheduledDate)،
 * أو null لو مفيش مكان فاضي.
 * المهام الثابتة (FIXED) بتتحجز في allowedFrom زي ما هي.
 */
fun scheduleTask(newTask: Task, existing: List<Task>): Task? {
    val date = LocalDate.now().toString()
    val from = runCatching { toMin(newTask.allowedFrom) }.getOrNull() ?: return null
    val until = runCatching { toMin(newTask.allowedUntil) }.getOrNull() ?: return null
    val duration = newTask.durationMinutes

    // الأوقات المحجوزة اليوم
    val busy = existing
        .filter { it.scheduledDate == date && it.startTime != null && it.endTime != null }
        .map { toMin(it.startTime!!) to toMin(it.endTime!!) }
        .sortedBy { it.first }

    // مهمة ثابتة: تتحجز في بداية الوقت المسموح
    if (newTask.type == TaskType.FIXED) {
        val end = from + duration
        return newTask.copy(
            scheduledDate = date,
            startTime = toStr(from),
            endTime = toStr(end)
        )
    }

    // مهمة مرنة: أول فراغ يتسع للمدة
    var cursor = from
    for ((bs, be) in busy) {
        if (be <= cursor) continue
        if (bs - cursor >= duration && cursor + duration <= until) break
        if (bs > cursor) { /* الفراغ صغير، نعدّي */ }
        cursor = maxOf(cursor, be)
    }
    if (cursor + duration > until) return null

    return newTask.copy(
        scheduledDate = date,
        startTime = toStr(cursor),
        endTime = toStr(cursor + duration)
    )
}