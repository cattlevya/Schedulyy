package com.pemmob.schedulyy

import com.pemmob.schedulyy.data.remote.campus.CampusWebExtractors
import com.pemmob.schedulyy.domain.model.CampusPortal
import com.pemmob.schedulyy.domain.model.TaskPriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusWebExtractorsTest {

    @Test
    fun `parseWebExtractionJson parses Teraversa profile and courses cleanly`() {
        val raw = """
            {
              "source": "teraversa",
              "sessionExpired": false,
              "profile": {
                "name": "ALI MUHAMMAD FIRDAUS",
                "nim": "h1d023045",
                "major": "S1 Informatika",
                "semester": "5"
              },
              "courses": [
                {
                  "name": "Pemrograman Mobile",
                  "code": "IF2301",
                  "classGroup": "A",
                  "dayName": "Kamis",
                  "startTime": "08:00",
                  "endTime": "09:40",
                  "room": "Lab 3",
                  "sks": 3
                }
              ],
              "tasks": []
            }
        """.trimIndent()

        val bundle = CampusWebExtractors.parseWebExtractionJson(CampusPortal.TERAVERSA, raw)
        assertFalse(bundle.sessionExpired)
        assertNotNull(bundle.profile)
        assertEquals("Ali Muhammad Firdaus", bundle.profile?.name)
        assertEquals("H1D023045", bundle.profile?.nim)
        assertEquals("S1 Informatika", bundle.profile?.major)
        assertEquals("5", bundle.profile?.semester)

        assertEquals(1, bundle.courses.size)
        val c = bundle.courses.first()
        assertEquals("Pemrograman Mobile", c.name)
        assertEquals("IF2301", c.code)
        assertEquals("A", c.classGroup)
        assertEquals(4, c.dayOfWeek)
        assertEquals("08:00", c.startTime)
        assertEquals("09:40", c.endTime)
        assertEquals(3, c.sks)
    }

    @Test
    fun `parseWebExtractionJson detects expired session flag`() {
        val raw = """{"source":"eldiru","sessionExpired":true,"courses":[],"tasks":[],"profile":{}}"""
        val bundle = CampusWebExtractors.parseWebExtractionJson(CampusPortal.ELDIRU, raw)
        assertTrue(bundle.sessionExpired)
        assertTrue(bundle.tasks.isEmpty())
    }

    @Test
    fun `parseWebExtractionJson prioritizes eLDirU tasks within 48 hours`() {
        val nowMs = 1_700_000_000_000L
        val soonSec = (nowMs / 1000L) + 3600L * 12L
        val laterSec = (nowMs / 1000L) + 3600L * 96L

        val raw = """
            {
              "source": "eldiru",
              "sessionExpired": false,
              "profile": {"name": "404 Not Found"},
              "courses": [{"name": "Basis Data"}],
              "tasks": [
                {"title": "Laporan Praktikum", "course": "Basis Data", "timesort": $soonSec},
                {"title": "Proyek Akhir", "course": "Pemrograman Mobile", "timesort": $laterSec}
              ]
            }
        """.trimIndent()

        val bundle = CampusWebExtractors.parseWebExtractionJson(CampusPortal.ELDIRU, raw, nowMs)
        assertNull(bundle.profile)
        assertEquals(2, bundle.tasks.size)
        assertEquals(TaskPriority.HIGH, bundle.tasks[0].priority)
        assertEquals(TaskPriority.MEDIUM, bundle.tasks[1].priority)
    }

    @Test
    fun `url helpers recognize KORI CAS expired redirects and active eLDirU pages`() {
        assertTrue(CampusWebExtractors.isEldiruLoginRedirectUrl("https://kori.unsoed.ac.id/login?service=https://eldiru.unsoed.ac.id/login/index.php"))
        assertTrue(CampusWebExtractors.isEldiruLoginRedirectUrl("https://eldiru.unsoed.ac.id/login/index.php?authCAS=CAS"))
        assertFalse(CampusWebExtractors.isEldiruLoginRedirectUrl("https://eldiru.unsoed.ac.id/my/"))
        assertTrue(CampusWebExtractors.isEldiruAuthenticatedUrl("https://eldiru.unsoed.ac.id/my/"))
        assertTrue(CampusWebExtractors.isTeraversaHomeUrl("https://teraversa.unsoed.ac.id/mobile/homemhs"))
        assertFalse(CampusWebExtractors.isTeraversaHomeUrl("https://teraversa.unsoed.ac.id/auth/unsoed/redirect"))
    }
}
