package app.slipnet.util

import android.content.Context
import android.net.ConnectivityManager
import java.net.Inet4Address

/**
 * The DNS server(s) the device currently uses, as reported by the OS.
 *
 * The tunnel only supports IPv4 resolvers, so IPv6 entries are ignored.
 */
object SystemDns {

    /** First IPv4 DNS server of the active network, or null when unknown. */
    fun currentIpv4(context: Context): String? {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return null
        val network = connectivityManager.activeNetwork ?: return null
        val linkProperties = connectivityManager.getLinkProperties(network) ?: return null
        return linkProperties.dnsServers
            .firstOrNull { it is Inet4Address }
            ?.hostAddress
    }
}
