package app.slipnet

import app.slipnet.domain.model.GlobalResolvers
import app.slipnet.util.LockPasswordUtil
import javax.crypto.AEADBadTagException
import javax.crypto.spec.SecretKeySpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ConfigSettingsTest {
    @Test
    fun resolverEntriesKeepExplicitPorts() {
        val entries = GlobalResolvers.entries("192.168.1.1, 1.1.1.1:53\n9.9.9.9:5353, [::1]:1053")
        val addresses = entries.map { GlobalResolvers.parseEntry(it)?.address }
        assertEquals(listOf("192.168.1.1:53", "1.1.1.1:53", "9.9.9.9:5353", "[::1]:1053"), addresses)
        for (invalid in listOf("256.1.1.1", "1.1.1.1:0", "9.9.9.9:65536", "1.1.1.1:", "[::1]:abc")) {
            assertNull(GlobalResolvers.parseEntry(invalid))
        }
    }

    @Test
    fun encryptedConfigRequiresMatchingKey() {
        val key = SecretKeySpec(LockPasswordUtil.parseConfigKey("aB".repeat(32)), "AES")
        val wrongKey = SecretKeySpec(LockPasswordUtil.parseConfigKey("cd".repeat(32)), "AES")
        val encrypted = LockPasswordUtil.encryptConfig("profile data", key)
        assertEquals("profile data", LockPasswordUtil.decryptConfig(encrypted, key))
        assertThrows(AEADBadTagException::class.java) { LockPasswordUtil.decryptConfig(encrypted, wrongKey) }
        assertThrows(IllegalArgumentException::class.java) { LockPasswordUtil.parseConfigKey("z".repeat(64)) }
    }
}
