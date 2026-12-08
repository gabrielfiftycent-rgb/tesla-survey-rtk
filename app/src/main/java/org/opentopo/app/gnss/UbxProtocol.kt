package org.opentopo.app.gnss

/** UBX framing for u-blox receivers. Transport is provided by USB or Bluetooth. */
object UbxProtocol {
    fun packet(messageClass: Int, messageId: Int, payload: ByteArray = byteArrayOf()): ByteArray {
        require(messageClass in 0..255 && messageId in 0..255)
        require(payload.size <= 65535)
        val result = ByteArray(payload.size + 8)
        result[0] = 0xB5.toByte()
        result[1] = 0x62
        result[2] = messageClass.toByte()
        result[3] = messageId.toByte()
        result[4] = payload.size.toByte()
        result[5] = (payload.size shr 8).toByte()
        payload.copyInto(result, 6)
        var a = 0
        var b = 0
        for (i in 2 until result.size - 2) {
            a = (a + (result[i].toInt() and 255)) and 255
            b = (b + a) and 255
        }
        result[result.size - 2] = a.toByte()
        result[result.size - 1] = b.toByte()
        return result
    }

    fun pollVersion() = packet(0x0A, 0x04)
    fun pollSurveyIn() = packet(0x01, 0x3B)

    // CFG-VALSET, RAM only by default; persistence must be explicitly requested.
    private fun valset(items: List<Pair<Int, Long>>, persist: Boolean): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        out.write(byteArrayOf(0, if (persist) 3 else 1, 0, 0))
        fun le(value: Long, size: Int) {
            repeat(size) { out.write((value shr (8 * it)).toInt() and 255) }
        }
        for ((key, value) in items) {
            le(key.toLong(), 4)
            le(value, when (key ushr 28) { 1, 2 -> 1; 3 -> 2; 4 -> 4; 5 -> 8; else -> error("Invalid key") })
        }
        return packet(0x06, 0x8A, out.toByteArray())
    }

    fun rover(persist: Boolean = false) =
        valset(listOf(0x20030001 to 0L), persist)

    fun surveyIn(seconds: Int, accuracyM: Double, persist: Boolean = false): ByteArray {
        require(seconds > 0 && accuracyM.isFinite() && accuracyM in 0.0001..1000.0)
        return valset(listOf(0x40030010 to seconds.toLong(),
            0x40030011 to Math.round(accuracyM * 10000),
            0x20030001 to 1L), persist)
    }

    fun fixedBase(lat: Double, lon: Double, heightM: Double,
                  accuracyM: Double, persist: Boolean = false): ByteArray {
        require(lat in -90.0..90.0 && lon in -180.0..180.0)
        require(heightM in -1000.0..20000.0 && accuracyM in 0.0001..1000.0)
        val a = Math.round(lat * 1e9)
        val b = Math.round(lon * 1e9)
        val h = Math.round(heightM * 10000)
        return valset(listOf(
            0x20030002 to 1L,
            0x40030009 to a / 100, 0x2003000c to a % 100,
            0x4003000a to b / 100, 0x2003000d to b % 100,
            0x4003000b to h / 100, 0x2003000e to h % 100,
            0x4003000f to Math.round(accuracyM * 10000),
            0x20030001 to 2L), persist)
    }
}
