package com.ams.timesyncedualert

import com.ams.timesyncedualert.model.Course
import com.ams.timesyncedualert.model.courseAtPeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CoursePeriodTest {
    private val algebra = Course("Algebra", 1, 1, "A")
    private val reading = Course("Reading", 2, 1, "B")
    private val art = Course("Art", 10, 1, "C")

    @Test
    fun aSingleCourseKeepsItsScheduledPeriod() {
        assertEquals(algebra, listOf(algebra).courseAtPeriod(1))
        assertEquals(art, listOf(art).courseAtPeriod(10))
    }

    @Test
    fun changingTheEntryOrderKeepsTheSameUpcomingCourse() {
        assertEquals(algebra, listOf(algebra, reading).courseAtPeriod(1))
        assertEquals(algebra, listOf(reading, algebra).courseAtPeriod(1))
    }

    @Test
    fun aFreePeriodHasNoCourseEvenWhenLaterClassesExist() {
        assertNull(listOf(reading, art).courseAtPeriod(1))
        assertNull(emptyList<Course>().courseAtPeriod(1))
    }
}
