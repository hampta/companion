package tools.fmc.companion.wire

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadOnWatchTest {
    private val chat = ReadChat(12, 0xDD88D4E8.toInt()) // the same numbers as in dial.rs, names_for_the_phone

    @Test fun chatIsFoundByItsName() {
        assertTrue(chat.matches("Дніпро Alerts 🚀 🚨"))
        assertTrue("signs the watch drops", chat.matches("Дніпро Alerts"))
        assertFalse(chat.matches("Дніпро Alerts 2"))
        assertFalse(chat.matches("Дніпро"))
        assertFalse(chat.matches(""))
        assertFalse(ReadChat(0, 0x811C9DC5.toInt()).matches("🚀"))
    }

    @Test fun messageOfTheWatch() {
        val m = "UKR1".toByteArray() + byteArrayOf(12, 0xE8.toByte(), 0xD4.toByte(), 0x88.toByte(), 0xDD.toByte())
        assertEquals(listOf(chat), parseReadChats(m))
        assertNull(parseReadChats("UKR1".toByteArray()))
        assertNull(parseReadChats(m + 1))
        assertNull(parseReadChats("R1F1".toByteArray() + ByteArray(5)))
    }
}
