# Website tracking integration

The Android app checks the following optional HTTPS endpoint on your website:

`https://YOUR-DOMAIN/cyber-traffic/active.json`

It expects JSON such as:

```json
{"active": 12}
```

This endpoint must be implemented by the website's own backend or an analytics service. A static JSON file is only a manually maintained number and is not a live visitor counter. The APK does not create a server, database, or hosting.

To count real active visitors, install a small first-party JavaScript tracker on every page and have it send privacy-conscious session heartbeats to a server-side endpoint. The backend should expire sessions after a short inactivity window and return the current count from `/cyber-traffic/active.json`. Do not collect message contents, passwords, or unnecessary personal data; disclose analytics to visitors and follow applicable privacy requirements.

If the site is static-only, use a privacy-friendly analytics provider or add a backend. There is no reliable way for an APK running on your phone to see every visitor to an unrelated website without cooperation from that website or its analytics service.
