package tools.fmc.companion

import java.nio.file.Files
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import tools.fmc.companion.wire.KeyValueStore

class MyAppsTest {
    private val store = KeyValueStore(Files.createTempDirectory("storage").toFile())
    private fun text(pkg: String, key: String) = store.get(pkg, key)?.decodeToString()

    @Test fun cardsGoWithTheBadge() {
        store.put("wallet", "card1", "code128|Login|example.user".encodeToByteArray())
        store.put("wallet", "card3", "code128|Password|example".encodeToByteArray())
        store.put("wallet", "other", byteArrayOf(1))
        MyApps.moveCards(store)
        assertEquals("code128|Login|example.user", text("badge", "card1"))
        assertNull(text("badge", "card2"))
        assertEquals("code128|Password|example", text("badge", "card3"))
        assertNull(text("wallet", "card1"))
        assertNull(text("wallet", "card3"))
        assertArrayEquals(byteArrayOf(1), store.get("wallet", "other"))
    }

    @Test fun theBadgesOwnCardsStay() {
        store.put("badge", "card1", "qr|New|1".encodeToByteArray())
        store.put("wallet", "card1", "qr|Old|2".encodeToByteArray())
        MyApps.moveCards(store)
        assertEquals("qr|New|1", text("badge", "card1"))
        assertNull(text("wallet", "card1"))
    }

    @Test fun nothingToMove() {
        MyApps.moveCards(store)
        assertNull(text("badge", "card1"))
        MyApps.moveTrips(store)
        assertNull(text("zmina", "items"))
    }

    @Test fun tripsGoWithTheShift() {
        val trips = "щодня\nв 1000 1130\nзміна 0900 2100"
        store.put("did-i-already", "items", trips.encodeToByteArray())
        store.put("did-i-already", "other", byteArrayOf(1))
        MyApps.moveTrips(store)
        assertEquals(trips, text("zmina", "items"))
        assertNull(text("did-i-already", "items"))
        assertArrayEquals(byteArrayOf(1), store.get("did-i-already", "other"))
        // what the store's own app keeps there later is its own
        store.put("did-i-already", "items", "Vitamins".encodeToByteArray())
        MyApps.moveTrips(store)
        assertEquals(trips, text("zmina", "items"))
    }
}
