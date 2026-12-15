import axios from "axios";
import { getToken } from "./spotifyAuthService.js";
import canvasProto from "./proto/_canvas_pb.cjs";

export async function getCanvases(trackUri) {
  const { CanvasRequest, CanvasResponse } = canvasProto;
  const accessToken = await getToken();
  const request = new CanvasRequest();
  const track = new CanvasRequest.Track();
  track.setTrackUri(trackUri);
  request.addTracks(track);

  const response = await axios.post(
    "https://spclient.wg.spotify.com/canvaz-cache/v0/canvases",
    request.serializeBinary(),
    {
      responseType: "arraybuffer",
      timeout: 15000,
      headers: {
        Accept: "application/protobuf",
        "Content-Type": "application/x-www-form-urlencoded",
        "Accept-Language": "en",
        "User-Agent": "Spotify/9.0.34.593 iOS/18.4 (iPhone15,3)",
        Authorization: `Bearer ${accessToken}`
      }
    }
  );
  return CanvasResponse.deserializeBinary(response.data).toObject();
}
