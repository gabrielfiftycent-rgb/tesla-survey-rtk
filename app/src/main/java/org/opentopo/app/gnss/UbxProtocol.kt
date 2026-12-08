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
}
