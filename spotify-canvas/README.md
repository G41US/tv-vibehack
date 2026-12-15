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

Only Canvas URLs on Spotify's `canvaz.scdn.co` host are returned. A 404 means that track has no Canvas result. The endpoint returns metadata only; TV Home is responsible for video playback and falling back to album art.

## Deployment

Deploy this directory as a Node service (set the service root to `spotify-canvas`) and configure `SP_DC`, `CANVAS_API_KEY`, and optionally `PORT` as environment variables. Use HTTPS. Do not expose the endpoint without a strong API key.

## Prototype boundary

This commit adds the isolated lookup service only. It does not yet change TV Home's Android player. The next integration step is to read Spotify's track URI from the media session, query this service, and play the returned MP4 in the Now Playing UI with album art as fallback.
