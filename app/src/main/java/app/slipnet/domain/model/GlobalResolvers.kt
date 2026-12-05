package app.slipnet.domain.model

import java.net.Inet6Address
import java.net.InetAddress

object GlobalResolvers {
    const val MAX_ENTRIES = 10

    fun entries(text: String): List<String> = text.split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }

    fun parseEntry(entry: String): DnsResolver? {
        val host: String
        val portText: String?
        if (entry.startsWith('[')) {
            val end = entry.indexOf(']')
            if (end < 0) return null
            host = entry.substring(1, end)
            val suffix = entry.substring(end + 1)
            if (suffix.isNotEmpty() && !suffix.startsWith(':')) return null
            portText = if (suffix.isEmpty()) null else suffix.drop(1)
            if (!isIpv6(host)) return null
        } else if (entry.count { it == ':' } > 1) {
            if (!isIpv6(entry)) return null
            host = entry
            portText = null
        } else {
            host = entry.substringBefore(':')
            val octets = host.split('.')
            if (octets.size != 4 || octets.any { octet ->
                    octet.isEmpty() || octet.length > 3 || octet.any { it !in '0'..'9' } || octet.toInt() > 255
                }) return null
            portText = if (':' in entry) entry.substringAfter(':') else null
        }
        val port = if (portText == null) 53 else portText.toIntOrNull()?.takeIf { it in 1..65535 } ?: return null
        return DnsResolver(host, port)
    }

    private fun isIpv6(host: String): Boolean = ':' in host &&
        host.all { it in "0123456789abcdefABCDEF:." } &&
        runCatching { InetAddress.getByName(host) is Inet6Address }.getOrDefault(false)
}
