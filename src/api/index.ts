import axios from 'axios'
import { Capacitor } from '@capacitor/core'
import type { AgentAccount, AgentCallReq, AgentInfo, AgentRechargeOrder, AgentRechargeStatus, AgentReferralResult, ApiResp, AppDeviceInfo, AssetBalanceItem, InvoiceInfo, PayResult, PushRecord } from './types'

const SERVER_KEY = 'fb_server'
const DEFAULT_NATIVE_SERVER = 'http://162.14.106.50:18090'

/** Configured lightning-node server base. Web keeps same-origin when empty; the
 * native APK loads bundled assets from localhost and defaults to production. */
export function getServer(): string {
  const saved = (localStorage.getItem(SERVER_KEY) || '').replace(/\/+$/, '')
  if (saved) return saved
  return Capacitor.isNativePlatform() ? DEFAULT_NATIVE_SERVER : ''
}

export function setServer(url: string): void {
  localStorage.setItem(SERVER_KEY, url.trim().replace(/\/+$/, ''))
}

const http = axios.create({ timeout: 15000 })

http.interceptors.request.use((config) => {
  const server = getServer()
  if (server && config.url && config.url.startsWith('/api')) {
    config.url = server + config.url
  }
  return config
})

// Normalize errors so callers can show a single toast.
function errText(e: unknown): string {
  if (axios.isAxiosError(e)) {
    const resp = e.response?.data as ApiResp | undefined
    if (resp?.error || resp?.msg) return resp.error || resp.msg || ''
    if (e.code === 'ECONNABORTED') return 'timeout'
    return e.message || 'network error'
  }
  if (e instanceof Error) return e.message
  return String(e)
}

export { errText }

/** Unwrap {success, code, data}; throw Error(message) on failure. */
async function unwrap<T>(p: Promise<{ data: ApiResp<T> }>): Promise<T> {
  const r = await p
  const body = r.data
  if (!body.success || body.code !== 0) {
    throw new Error(body.error || body.msg || `code ${body.code}`)
  }
  return body.data as T
}

export interface DeviceReq {
  mc: string
  pubkey?: string
}

export const api = {
  deviceInfo(req: DeviceReq): Promise<AppDeviceInfo> {
    return unwrap<AppDeviceInfo>(http.post('/api/v1/app/device/info', req))
  },
  devicePushes(req: DeviceReq): Promise<{ pushes: PushRecord[] }> {
    return unwrap<{ pushes: PushRecord[] }>(http.post('/api/v1/app/device/pushes', req))
  },
  assetBalance(req: DeviceReq): Promise<AssetBalanceItem[]> {
    return unwrap<AssetBalanceItem[]>(http.post('/api/v1/app/asset_balance/get', req))
  },
  // ---- fake wallet: BTC/LNT invoices & device-to-device transfers ----
  /** Create a fake invoice for this device. asset 'btc' = sats, 'lnt' = asset units. */
  createInvoice(req: { mc: string; pubkey: string; asset?: 'btc' | 'lnt'; amount: number; memo?: string; expiry_seconds?: number }): Promise<InvoiceInfo> {
    return unwrap<InvoiceInfo>(http.post('/api/v1/device/invoice', req))
  },
  /** Resolve an invoice string to its stored details. */
  decodeInvoice(req: { invoice: string }): Promise<InvoiceInfo> {
    return unwrap<InvoiceInfo>(http.post('/api/v1/device/invoice/decode', req))
  },
  /** Pay an invoice: authenticated by mc + pubkey + box menu password. */
  payInvoice(req: { mc: string; pubkey: string; password: string; invoice: string }): Promise<PayResult> {
    return unwrap<PayResult>(http.post('/api/v1/device/pay', req))
  },
  // ---- OpenClaw agent (proxied through our server, via the device FRP tunnel) ----
  /** Whether this device has a usable agent. Always 200 with a reason; never throws
   * for not_configured/not_bound/disabled, so it is safe on cold start. */
  agentInfo(req: DeviceReq): Promise<AgentInfo> {
    return unwrap<AgentInfo>(http.post('/api/v1/app/agent/info', req))
  },
  /** Call one allow-listed OpenClaw API on the device. Returns the raw data. */
  agentCall<T = unknown>(req: AgentCallReq): Promise<T> {
    return unwrap<T>(http.post('/api/v1/app/agent/call', req))
  },
  // ---- legacy payment / usage (proxied by our server, API Key stays server-side) ----
  /** Balance + recharge/consumption totals + token/request usage in one call. */
  agentAccount(req: DeviceReq): Promise<AgentAccount> {
    return unwrap<AgentAccount>(http.post('/api/v1/app/agent/account', req))
  },
  /** Create a recharge order; the returned qr_code is a real payment QR. */
  agentRecharge(req: DeviceReq & { method: 'wechat' | 'alipay'; amount: number }): Promise<AgentRechargeOrder> {
    return unwrap<AgentRechargeOrder>(http.post('/api/v1/app/agent/recharge', req))
  },
  /** Poll one recharge order until status is paid/closed. */
  agentRechargeOrder(req: DeviceReq & { order_id: string }): Promise<AgentRechargeStatus> {
    return unwrap<AgentRechargeStatus>(http.post('/api/v1/app/agent/recharge/order', req))
  },
  /** Bind a referral code to the device's legacy account. */
  agentReferral(req: DeviceReq & { code: string }): Promise<AgentReferralResult> {
    return unwrap<AgentReferralResult>(http.post('/api/v1/app/agent/referral', req))
  },
}
