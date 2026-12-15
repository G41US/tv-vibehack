import axios from "axios";
import * as OTPAuth from "otpauth";

const SP_DC = process.env.SP_DC;
const SECRETS_URL = "https://raw.githubusercontent.com/xyloflake/spot-secrets-go/refs/heads/main/secrets/secretDict.json";
const FETCH_INTERVAL = 60 * 60 * 1000;
let currentTotp = null;
let currentTotpVersion = null;
let lastFetchTime = 0;
let refreshPromise = null;

function userAgent() {
  return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/127.0.0.0 Safari/537.36";
}

function createTotpSecret(data) {
  const mapped = data.map((value, index) => value ^ ((index % 33) + 9));
  const hex = Buffer.from(mapped.join(""), "utf8").toString("hex");
  return OTPAuth.Secret.fromHex(hex);
}

async function refreshTotpSecrets() {
  if (Date.now() - lastFetchTime < FETCH_INTERVAL && currentTotp) return;
  if (refreshPromise) return refreshPromise;
  refreshPromise = (async () => {
    const { data } = await axios.get(SECRETS_URL, { timeout: 10000, headers: { "User-Agent": userAgent() } });
    const versions = Object.keys(data || {}).map(Number).filter(Number.isFinite);
    if (!versions.length) throw new Error("No TOTP secret versions returned");
    const version = String(Math.max(...versions));
    if (version !== currentTotpVersion) {
      currentTotp = new OTPAuth.TOTP({
        period: 30,
        digits: 6,
        algorithm: "SHA1",
        secret: createTotpSecret(data[version])
      });
      currentTotpVersion = version;
    }
    lastFetchTime = Date.now();
  })().finally(() => { refreshPromise = null; });
  return refreshPromise;
}

async function getServerTime() {
  try {
    const { data } = await axios.get("https://open.spotify.com/api/server-time", {
      timeout: 8000,
      headers: {
        "User-Agent": userAgent(),
        Origin: "https://open.spotify.com/",
        Referer: "https://open.spotify.com/",
        Cookie: `sp_dc=${SP_DC}`
      }
    });
    const seconds = Number(data?.serverTime);
    return Number.isFinite(seconds) ? seconds * 1000 : Date.now();
  } catch {
    return Date.now();
  }
}

export async function getToken() {
  if (!SP_DC) throw new Error("SP_DC environment variable is not configured");
  await refreshTotpSecrets();
  const localTime = Date.now();
  const serverTime = await getServerTime();
  const params = new URLSearchParams({
    reason: "init",
    productType: "mobile-web-player",
    totp: currentTotp.generate({ timestamp: localTime }),
    totpVer: currentTotpVersion,
    totpServer: currentTotp.generate({ timestamp: serverTime })
  });
  const { data } = await axios.get(`https://open.spotify.com/api/token?${params}`, {
    timeout: 12000,
    headers: {
      "User-Agent": userAgent(),
      Origin: "https://open.spotify.com/",
      Referer: "https://open.spotify.com/",
      Cookie: `sp_dc=${SP_DC}`
    }
  });
  if (!data?.accessToken) throw new Error("Spotify did not return an access token");
  return data.accessToken;
}
