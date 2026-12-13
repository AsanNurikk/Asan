package com.example

import com.example.i18n.stringsFor
import com.example.model.AppLanguage
import com.example.vpn.PacketParser
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun allThreeLanguagesArePopulated() {
        val en = stringsFor(AppLanguage.EN)
        val kk = stringsFor(AppLanguage.KK)
        val ru = stringsFor(AppLanguage.RU)

        assertEquals("PROTECTED", en.statusConnected)
        assertEquals("ҚОРҒАЛҒАН", kk.statusConnected)
        assertEquals("ЗАЩИЩЕНО", ru.statusConnected)

        assertEquals("Қазақстан", kk.serverLocation("kz_almaty").first)
        assertEquals("Казахстан", ru.serverLocation("kz_almaty").first)
        assertEquals("Kazakhstan", en.serverLocation("kz_almaty").first)
    }

    @Test
    fun packetParserParsesAndBuildsValidUdpDnsResponse() {
        // Minimal IPv4 (20 bytes) + UDP (8 bytes) + 4-byte DNS payload = 32 bytes
        val dnsPayload = byteArrayOf(0x12, 0x34, 0x01, 0x00)
        val totalLen = 20 + 8 + dnsPayload.size
        val pkt = ByteArray(totalLen)
        pkt[0] = 0x45.toByte()
        pkt[2] = 0x00
        pkt[3] = totalLen.toByte()
        pkt[8] = 64
        pkt[9] = 17 // UDP
        // src IP 10.8.0.2
        pkt[12] = 10; pkt[13] = 8; pkt[14] = 0; pkt[15] = 2
        // dst IP 1.1.1.1
        pkt[16] = 1; pkt[17] = 1; pkt[18] = 1; pkt[19] = 1
        // srcPort 54321 (0xD431), dstPort 53 (0x0035)
        pkt[20] = 0xD4.toByte(); pkt[21] = 0x31
        pkt[22] = 0x00; pkt[23] = 0x35
        // udpLen = 12
        pkt[24] = 0x00; pkt[25] = 12
        System.arraycopy(dnsPayload, 0, pkt, 28, dnsPayload.size)

        val parsed = PacketParser.parseUdpDnsQuery(pkt, pkt.size)
        assertNotNull(parsed)
        assertEquals(54321, parsed!!.srcPort)
        assertEquals(53, parsed.dstPort)
        assertArrayEquals(dnsPayload, parsed.dnsPayload)

        val replyPayload = byteArrayOf(0x12, 0x34, 0x81.toByte(), 0x80.toByte())
        val response = PacketParser.buildUdpDnsResponse(parsed, replyPayload)
        assertEquals(32, response.size)
        // Verify swapped src IP = 1.1.1.1, dst IP = 10.8.0.2
        assertArrayEquals(byteArrayOf(1, 1, 1, 1), response.copyOfRange(12, 16))
        assertArrayEquals(byteArrayOf(10, 8, 0, 2), response.copyOfRange(16, 20))
        // Verify swapped srcPort = 53, dstPort = 54321
        assertEquals(0, response[20].toInt() and 0xFF)
        assertEquals(53, response[21].toInt() and 0xFF)
        assertEquals(0xD4, response[22].toInt() and 0xFF)
        assertEquals(0x31, response[23].toInt() and 0xFF)
    }
}
