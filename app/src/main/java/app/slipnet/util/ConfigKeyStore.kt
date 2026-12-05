package app.slipnet.util

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Runtime holder for the AES-256 key used by [LockPasswordUtil] to encrypt and
 * decrypt `slipnet-enc://` profile configs.
 *
 * By default the key is the one compiled into the native library at build time
 * (`CONFIG_ENCRYPTION_KEY`). A user can override it from
 * Settings → "Config encryption key", so a self-built APK no longer needs a
 * build-time secret or a matching repository secret.
 *
 * Kept separate from [LockPasswordUtil] on purpose: reading/writing the key must
 * not touch the native library, which is only loaded when it is actually needed.
 */
object ConfigKeyStore {

    /** Length of the hex representation of a 32-byte key. */
    const val KEY_HEX_LENGTH = 64

    @Volatile
    private var keyBytes: ByteArray? = null

    /**
     * Sets the user override. Blank/whitespace input clears it.
     *
     * @return true when the value was accepted, false when it is not a valid key.
     */
    fun setKeyHex(hex: String?): Boolean {
        val normalized = normalize(hex)
        if (normalized.isEmpty()) {
            keyBytes = null
            return true
        }
        val parsed = parseHex(normalized) ?: return false
        keyBytes = parsed
        return true
    }

    /** The override key, or null when the compiled-in key should be used. */
    fun key(): ByteArray? = keyBytes

    fun hasUserKey(): Boolean = keyBytes != null

    /** True when [hex] is empty or a valid 64-character hex string. */
    fun isValid(hex: String?): Boolean {
        val normalized = normalize(hex)
        return normalized.isEmpty() || parseHex(normalized) != null
    }

    /** Strips separators people tend to paste along with keys (spaces, `:`, `-`). */
    fun normalize(hex: String?): String =
        hex?.filterNot { it.isWhitespace() || it == ':' || it == '-' }?.lowercase() ?: ""

    /**
     * Short, non-reversible fingerprint of a key, so two devices can be checked
     * for the same key without revealing it. Null when [hex] is not a valid key.
     */
    fun fingerprintOf(hex: String?): String? {
        val bytes = parseHex(normalize(hex)) ?: return null
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.take(4).joinToString("") { "%02x".format(it) }
    }

    /** Fingerprint of the active user key, or null when the built-in key is used. */
    fun userKeyFingerprint(): String? = keyBytes?.let { bytes ->
        MessageDigest.getInstance("SHA-256").digest(bytes).take(4).joinToString("") { "%02x".format(it) }
    }

    /** Generates a fresh random 32-byte key in hex form. */
    fun randomKeyHex(): String {
        val bytes = ByteArray(KEY_HEX_LENGTH / 2)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun parseHex(hex: String): ByteArray? {
        if (hex.length != KEY_HEX_LENGTH) return null
        val out = ByteArray(KEY_HEX_LENGTH / 2)
        for (i in out.indices) {
            val hi = Character.digit(hex[i * 2], 16)
            val lo = Character.digit(hex[i * 2 + 1], 16)
            if (hi < 0 || lo < 0) return null
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }
}
