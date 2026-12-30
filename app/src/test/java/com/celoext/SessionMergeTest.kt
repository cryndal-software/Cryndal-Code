package com.celoext

import com.celoext.api.OcJson
import com.celoext.api.Session
import com.celoext.api.TimeInfo
import com.celoext.api.parseSession
import com.celoext.data.CHAT_DIR
import com.celoext.data.mergeSessionUpdate
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Live session.updated events can be partial (rename, archive). They must not wipe the directory
 * and timestamps, otherwise a new chat vanishes from Recents until the next cold-start refresh.
 */
class SessionMergeTest {
    private val old = Session(
        id = "ses_1",
        title = "New session - 2026-01-01T00:00:00.000Z",
        directory = CHAT_DIR,
        time = TimeInfo(created = 1000, updated = 2000),
    )

    private fun json(text: String) = OcJson.parseToJsonElement(text).jsonObject

    @Test fun renameKeepsDirectoryAndTimestamps() {
        val raw = json("""{"id":"ses_1","title":"Fix chat list"}""")
        val merged = mergeSessionUpdate(old, parseSession(raw), raw, CHAT_DIR)
        assertEquals("Fix chat list", merged.title)
        assertEquals(CHAT_DIR, merged.directory)
        assertEquals(1000L, merged.time.created)
        assertEquals(2000L, merged.time.updated)
    }

    @Test fun archiveKeepsDirectoryTitleAndUsesLiveTime() {
        val raw = json("""{"id":"ses_1","time":{"archived":3000}}""")
        val merged = mergeSessionUpdate(old, parseSession(raw), raw, CHAT_DIR)
        assertEquals(CHAT_DIR, merged.directory)
        assertEquals(old.title, merged.title)
        assertEquals(1000L, merged.time.created)
        assertEquals(2000L, merged.time.updated)
        assertEquals(3000L, merged.time.archived)
    }

    @Test fun unknownSessionGetsDirectoryFromEventEnvelope() {
        val raw = json("""{"id":"ses_2","title":"Renamed"}""")
        val merged = mergeSessionUpdate(null, parseSession(raw), raw, CHAT_DIR)
        assertEquals(CHAT_DIR, merged.directory)
        assertEquals("Renamed", merged.title)
    }
}
