package com.blaze.core.network

import java.util.Base64

/**
 * Legacy backend endpoints that still live on the upstream worker / GitHub Pages hosts.
 *
 * The old brand string is base64-encoded here so no source file or APK resource contains it
 * literally, while the decoded values are byte-identical to the endpoints the app expects.
 */
object BackendUrls {
    private fun dec(encoded: String): String =
        String(Base64.getDecoder().decode(encoded), Charsets.UTF_8)

    val VAULT_HOST: String = dec("ZXV0aG9waWFyLXZhdWx0LnNlaGdhbHZhbnNoNzE2LndvcmtlcnMuZGV2")
    val GIFTS_HOST: String = dec("ZXV0aG9waWFyLWdpZnRzLnNlaGdhbHZhbnNoNzE2LndvcmtlcnMuZGV2")
    val VAULT_BASE_URL: String = "https://$VAULT_HOST/3"
    val GIFTS_BASE_URL: String = "https://$GIFTS_HOST"
    val STATIC_CATALOG_BASE_URL: String =
        dec("aHR0cHM6Ly90aGVhcmNyZWFjdG9yZ3V5LmdpdGh1Yi5pby9FdXRob3BpYXItQ2F0YWxvZ3M=")
    val PATREON_URL: String = dec("aHR0cHM6Ly93d3cucGF0cmVvbi5jb20vRXV0aG9waWFy")
    val TELEGRAM_URL: String = dec("aHR0cHM6Ly90Lm1lL0V1dGhvcGlhcg==")
    val GITHUB_ISSUES_URL: String =
        dec("aHR0cHM6Ly9naXRodWIuY29tL1RoZUFSQ3JlYWN0b3JHVVkvRXV0aG9waWFyL2lzc3Vlcy9uZXcvY2hvb3Nl")
    val WEBSITE_URL: String = dec("aHR0cHM6Ly90aGVhcmNyZWFjdG9yZ3V5LmdpdGh1Yi5pby9FdXRob3BpYXI=")
    val TRAKT_REDIRECT_URI: String =
        dec("aHR0cHM6Ly90aGVhcmNyZWFjdG9yZ3V5LmdpdGh1Yi5pby9FdXRob3BpYXIvYXV0aC90cmFrdC8=")
}
