# Privacy Policy for Blaze

**Last updated:** November 6, 2026

**Blaze** is a client-side Android application for media discovery, personal watchlist management and viewing history tracking.

## 1. Information Collection & Storage

- **Zero personal data collection:** Blaze does not collect, log, track or transmit your personal information, IP addresses or browsing history to centralized servers owned by this project.
- **On-device storage:** Preferences, cached metadata and local watch progress stay in local device storage.
- **Open source:** The entire source code of Blaze is publicly available in this repository.

## 2. Third-Party Integrations & Authentication

Blaze lets you optionally connect third-party tracking services:

### A. Trakt.tv

- **Authentication:** OAuth 2.0 with PKCE.
- **Credentials:** Trakt OAuth tokens are stored locally on your device. The app never sees your Trakt password.
- **Data transmission:** Scrobbles and watchlist sync go directly from your device to Trakt's official API (`https://api.trakt.tv`).
- **Disclaimer:** Blaze uses Trakt but is not endorsed or certified by Trakt.

### B. Simkl

- **Authentication:** Direct OAuth 2.0 PKCE flow.
- **Data transmission:** Watch status syncs directly between your device and Simkl's servers.

## 3. Revoking Access

1. **In the app:** Settings → Integrations → Disconnect. Stored tokens are deleted from the device immediately.
2. **From the service:** Revoke Blaze on the provider's authorized applications page (for example, Trakt → Settings → Connected Apps).

## 4. Contact

Questions about this policy: Instagram [@abinavh.b](https://www.instagram.com/abinavh.b/)
