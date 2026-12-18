import "dotenv/config";
import express from "express";
import { timingSafeEqual } from "node:crypto";
import { getCanvases } from "./spotifyCanvasService.js";

const app = express();
const port = Number(process.env.PORT || 3000);

app.disable("x-powered-by");
app.get("/health", (_req, res) => res.json({ status: "ok", configured: Boolean(process.env.SP_DC) }));

app.get("/api/canvas", async (req, res) => {
  const trackId = String(req.query.trackId || "");
  if (!/^[A-Za-z0-9]{22}$/.test(trackId)) {
    return res.status(400).json({ error: "trackId must be a Spotify track ID" });
  }
  const expectedKey = process.env.CANVAS_API_KEY || "";
  if (!expectedKey) {
    return res.status(503).json({ error: "Canvas API key is not configured on the server" });
  }
  const suppliedKey = req.get("X-Canvas-Key") || "";
  const expected = Buffer.from(expectedKey, "utf8");
  const supplied = Buffer.from(suppliedKey, "utf8");
  const keyMatches = expected.length === supplied.length && timingSafeEqual(expected, supplied);
  if (!keyMatches) {
    return res.status(401).json({ error: "Unauthorized" });
  }

  try {
    const data = await getCanvases(`spotify:track:${trackId}`);
    if (!data?.canvasesList?.length) return res.status(404).json({ error: "No Canvas available" });
    const canvas = data.canvasesList.find(x => typeof x.canvasUrl === "string" && /^https:\/\/canvaz\.scdn\.co\//.test(x.canvasUrl));
    if (!canvas) return res.status(404).json({ error: "No playable Canvas URL returned" });
    res.set("Cache-Control", "private, max-age=1800");
    return res.json({ trackId, canvasUrl: canvas.canvasUrl, canvasUri: canvas.canvasUri || null });
  } catch (error) {
    console.error("Canvas lookup failed:", error?.message || error);
    return res.status(502).json({ error: "Canvas lookup failed" });
  }
});

app.listen(port, "0.0.0.0", () => console.log(`Spotify Canvas service listening on ${port}`));
