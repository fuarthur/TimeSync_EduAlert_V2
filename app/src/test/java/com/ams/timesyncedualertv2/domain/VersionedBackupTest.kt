package com.ams.timesyncedualertv2.domain

import com.ams.timesyncedualertv2.model.CourseEntity
import com.google.gson.JsonParser
import org.junit.Assert.*
import org.junit.Test

class VersionedBackupTest {
    @Test
    fun versionedBackupRoundTripsAllCourseFields() {
        val courses =
            listOf(
                CourseEntity(
                    42,
                    listOf(1, 7),
                    "09:00",
                    "10:30",
                    "数学 & Art",
                    "教室 101",
                    "Bring a notebook\n第二页",
                    -65536,
                ),
            )
        val json = BackupCodec.encode(courses)
        val document = JsonParser.parseString(json).asJsonObject
        assertEquals(1, document.get("schemaVersion").asInt)
        assertEquals("timesync-timetable", document.get("format").asString)
        assertEquals(courses, BackupCodec.decode(json))
    }

    @Test
    fun emptyTimetablesAreAcceptedInBothFormats() {
        assertTrue(BackupCodec.decode("[]").isEmpty())
        assertTrue(BackupCodec.decode(BackupCodec.encode(emptyList())).isEmpty())
    }

    @Test
    fun rejectsForeignOrMissingFormatBeforePreview() {
        val documents =
            listOf(
                """{"schemaVersion":1,"format":"other-app","courses":[]}""",
                """{"schemaVersion":1,"courses":[]}""",
                """{"schemaVersion":1,"format":["timesync-timetable"],"courses":[]}""",
            )
        for (document in documents) {
            assertThrows(document, IllegalArgumentException::class.java) {
                BackupCodec.decode(document)
            }
        }
    }

    @Test
    fun unknownVersionIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupCodec.decode(
                """{"schemaVersion":99,"format":"timesync-timetable","courses":[]}""",
            )
        }
    }
}
