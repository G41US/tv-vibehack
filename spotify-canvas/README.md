# TV Home Spotify Canvas prototype

This is an isolated prototype based on the request/response approach used by [Paxsenix0/Spotify-Canvas-API](https://github.com/Paxsenix0/Spotify-Canvas-API). It calls Spotify's undocumented Canvas endpoint; it is not an official Spotify integration and may stop working or conflict with Spotify's terms.

## Run locally

1. Install Node.js 20 or newer.
2. Run `npm install` in this directory.
3. Copy `.env.example` to `.env`.
4. Set `SP_DC` to your own Spotify session cookie and set a long random `CANVAS_API_KEY`.
5. Run `npm start`.

The service does not include a Spotify cookie. Do not paste one into source code, commit it, or share it. Keep it in your hosting provider's encrypted environment variables. Rotate/revoke the Spotify session if it is exposed.

## Endpoints

- `GET /health`
- `GET /api/canvas?trackId=<22-character-track-id>` with header `X-Canvas-Key: <CANVAS_API_KEY>`

The route returns HTTP 503 when `CANVAS_API_KEY` is missing and HTTP 401 when the request header is absent or does not match. The key is compared in constant time.

Only Canvas URLs on Spotify's `canvaz.scdn.co` host are returned. A 404 means that track has no Canvas result. The endpoint returns metadata only; TV Home is responsible for video playback and falling back to album art.

## Deployment

Deploy this directory as a Node service (set the service root to `spotify-canvas`) and configure `SP_DC`, `CANVAS_API_KEY`, and optionally `PORT` as environment variables. Use HTTPS. Do not expose the endpoint without a strong API key.

## Prototype boundary

This commit adds the isolated lookup service only. It does not yet change TV Home's Android player. The next integration step is to read Spotify's track URI from the media session, query this service, and play the returned MP4 in the Now Playing UI with album art as fallback.

## TV Home Android client configuration

The launcher reads these optional keys from its existing `config.json` overlay in its external files directory:

```json
{
  "spotify_canvas_url": "https://your-canvas-service.example",
  "spotify_canvas_key": "your-long-random-api-key"
}
```

The endpoint is the base URL (do not append `/api/canvas`). The API key must match `CANVAS_API_KEY` on the service. You can enter it on the TV from **TV Home → Settings → Music → Spotify Canvas diagnostics → Canvas API key**; TV Home stores it in private app preferences and sends it as `X-Canvas-Key` on each lookup. Alternatively, the optional `spotify_canvas_key` config.json value remains supported. The key is extractable from a device where the launcher is installed, so this is a practical shared-key gate for a private installation, not a strong per-user security boundary. For public distribution, use per-device or short-lived authorization.

The current Android client only queries Canvas when the active media session belongs to Spotify and exposes a Spotify track URI/ID in its media metadata. Canvas videos are muted and looped; album art remains the fallback for tracks without Canvas, failed lookups, or playback errors.
