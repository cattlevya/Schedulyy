package com.pemmob.schedulyy.data.remote.campus

import com.pemmob.schedulyy.domain.model.CampusPortal
import com.pemmob.schedulyy.domain.model.TaskPriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusParsersTest {

    private val icsParser = IcsCalendarParser()

    @Test
    fun `ics parser unfolds long lines and extracts courses and deadlines`() {
        val sampleIcs = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            UID:eldiru-101
            SUMMARY:Laporan Praktikum Basis
              Data Modul 4
            CATEGORIES:Basis Data (IF202)
            DTSTART;TZID=Asia/Jakarta:20261215T235900
            DESCRIPTION:Kumpulkan PDF\nMaksimal jam 23.59
            END:VEVENT
            BEGIN:VEVENT
            UID:eldiru-102
            SUMMARY:Kuis Jaringan Komputer
            CATEGORIES:Jaringan Komputer
            DTEND:20261218T100000Z
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        val bundle = icsParser.parse(sampleIcs, CampusPortal.ELDIRU)

        assertEquals(2, bundle.tasks.size)
        assertEquals("Laporan Praktikum Basis Data Modul 4", bundle.tasks[0].title)
        assertEquals("Basis Data (IF202)", bundle.tasks[0].courseName)
        assertEquals("Kumpulkan PDF\nMaksimal jam 23.59", bundle.tasks[0].notes)
        assertNotNull(bundle.tasks[0].deadlineEpochMs)

        assertEquals("Kuis Jaringan Komputer", bundle.tasks[1].title)
        assertEquals(TaskPriority.HIGH, bundle.tasks[1].priority)
        assertEquals(2, bundle.courses.size)
    }

    @Test
    fun `web extraction json parses sia schedule and profile`() {
        val json = """
            {
              "source": "sia",
              "profile": { "name": "Dimas Pratama", "nim": "H1D023049", "major": "Informatika" },
              "courses": [
                { "name": "Pemrograman Mobile", "code": "IF302", "dayName": "Selasa", "startTime": "08.00", "endTime": "09.40", "room": "Lab 3", "sks": 3 }
              ],
              "tasks": [
                { "title": "Submit Wireframe UI", "course": "Pemrograman Mobile", "timesort": 1797000000 }
              ]
            }
        """.trimIndent()

        val bundle = CampusWebExtractors.parseWebExtractionJson(CampusPortal.SIA, json)

        assertEquals("Dimas Pratama", bundle.profile?.name)
        assertEquals("H1D023049", bundle.profile?.nim)
        assertEquals(1, bundle.courses.size)
        assertEquals(2, bundle.courses[0].dayOfWeek)
        assertEquals("08:00", bundle.courses[0].startTime)
        assertEquals("09:40", bundle.courses[0].endTime)
        assertEquals(3, bundle.courses[0].sks)
        assertTrue(bundle.tasks.size == 1)
        assertEquals(1797000000_000L, bundle.tasks[0].deadlineEpochMs)
    }
}
