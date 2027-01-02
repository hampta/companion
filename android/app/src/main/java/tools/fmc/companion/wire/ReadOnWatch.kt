package tools.fmc.companion.wire

// "Прочитано" on a watch with the Ukrainian FMC build (github.com/hampta/cmf-watch-fmc-uk, history.rs): the chats to
// mark as read on the phone. Anyone in BLE range can read the channel, so names never go over the air, only a hash:
// "UKR1" ‖ per chat letters:u8 ‖ fnv1a:u32 LE (dial.rs `name_hash`).

/** A chat by its name: how many letters and digits the watch has of it and their FNV-1a. */
data class ReadChat(val letters: Int, val hash: Int) {
    fun matches(title: String): Boolean {
        val own = title.codePoints().toArray().filter(::isLetter)
        // the watch keeps 59 bytes of a name, so a long one may have lost its end
        val whole = own.size == letters || own.size > letters && title.toByteArray().size > 55
        return letters > 0 && whole && hash(own.take(letters)) == hash
    }

    companion object {
        private fun isLetter(c: Int) = c in 0x30..0x39 || c in 0x41..0x5A || c in 0x61..0x7A || c in 0xC0..0x1FFF
        private fun hash(letters: List<Int>) = letters.fold(0x811C9DC5.toInt()) { h, c -> (h xor c) * 0x01000193 }
    }
}

/** null: another message. */
fun parseReadChats(m: ByteArray): List<ReadChat>? {
    val head = "UKR1".toByteArray()
    if (m.size <= head.size || (m.size - head.size) % 5 != 0 || !m.copyOf(head.size).contentEquals(head)) return null
    return (head.size until m.size step 5).map { at ->
        ReadChat(m.u8(at), (0..3).fold(0) { v, i -> v or (m.u8(at + 1 + i) shl 8 * i) })
    }
}
