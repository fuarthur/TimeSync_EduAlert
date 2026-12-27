package com.ams.timesyncedualert.model

data class Course(
    val name: String,
    val period: Int,
    val weekDay: Int,
    val classroom: String
)

internal fun List<Course>.courseAtPeriod(period: Int): Course? = firstOrNull { it.period == period }
