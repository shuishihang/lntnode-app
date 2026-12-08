// Types mirroring lightning-node server responses (server/internal/api/api.go).

export interface AppDeviceInfo {
  mc: string
  pubkey: string
  npub: string
  alias: string
  btc_addr: string
  online: boolean
  last_seen: string
  paid: boolean
  paid_at?: string
  /** payment monitoring sums from server */
  confirmed_sats?: number
  pending_sats?: number
  /** confirmations of the detected-but-unconfirmed transfer (0..min_confirmations-1) */
  pending_confirmations?: number
  required_sats?: number
  min_confirmations?: number
  push_enabled: boolean
  balance_sats: number
  total_pushed_sats: number
  /** simulated blocks since payment confirmed (activation stages) */
  blocks_since_paid?: number
  /** BTC row becomes visible after btc_show_blocks */
  btc_visible?: boolean
  /** LNT asset row becomes visible after asset_show_blocks */
  asset_visible?: boolean
  balance_display: number
  total_pushed_display: number
  max_asset_push_amount: number
  completed: boolean
  daily_count: number
  daily_limit: number
  last_push_at: string
  metrics?: Record<string, unknown>
  machine_coding: string
  identity_pubkey: string
  npub_key: string
  box_version: string
  lnt_state: number
  asset_enabled: boolean
}

export interface AssetBalanceItem {
  genesis_point: string
  name: string
  meta_hash: string
  asset_id: string
  asset_type: string
  output_index: number
  version: number
  balance: number
  balance_display: number
  device_id: string
  username: string
  status: number
  from_list_asset: boolean
}

export interface PushRecord {
  id: number
  mc: string
  amount_sats: number
  created_at: string
  pubkey?: string
}

/** Fake invoice created by a device (server side). Both BTC and LNT are lnbc invoices. */
export interface InvoiceInfo {
  invoice: string
  payment_hash: string
  asset?: 'btc' | 'lnt'
  payee_mc: string
  payee_alias: string
  amount: number
  amount_raw: number
  amount_sats: number
  memo: string
  paid: boolean
  expired?: boolean
  created_at?: string
  expires_at?: string
}

export interface PayResult {
  paid: boolean
  payment_hash: string
  asset?: 'btc' | 'lnt'
  amount: number
  amount_raw: number
  payee_mc: string
  payee_alias: string
  paid_at: string
}

export interface ApiResp<T = unknown> {
  success: boolean
  error: string
  code: number
  msg?: string
  data?: T
}

/** Result of POST /api/v1/app/agent/info. Tells the UI whether the device
 * has a usable OpenClaw agent. Never contacts clawbox, safe on cold start. */
export interface AgentInfo {
  mc: string
  pubkey: string
  /** true only when agent backend is configured AND bound AND enabled */
  available: boolean
  /** '' when available; otherwise not_configured | not_bound | disabled */
  reason: '' | 'not_configured' | 'not_bound' | 'disabled'
  clawbox_mc?: string
  clawbox_npub?: string
  allowed_apis?: string[]
}

/** Request for POST /api/v1/app/agent/call. The server resolves the FRP
 * secret/password itself; the client never handles them. */
export interface AgentCallReq {
  mc: string
  pubkey: string
  /** allow-listed OpenClaw API, e.g. GetOpenClawToken / ChannelWechatUrl */
  api: string
  /** JSON request body forwarded to the device; omit/null for GET APIs */
  request?: unknown
  /** optional; when set must match the API's HTTP method */
  req_type?: 'GET' | 'POST'
}

/** POST /api/v1/app/agent/account: legacy payment status merged with LLM usage.
 * The server resolves the device API Key internally; it is never returned. */
export interface AgentAccount {
  balance: number
  total_recharged: number
  total_consumed: number
  referral_bonus: number
  referral_code: string
  updated_at: string
  total_tokens: number
  total_input_tokens: number
  total_output_tokens: number
  total_cost: number
  requests: number
  api_key_last4: string
}

/** POST /api/v1/app/agent/recharge: a legacy recharge order. */
export interface AgentRechargeOrder {
  order_id: string
  qr_code: string
  amount: number
  method: string
}

/** POST /api/v1/app/agent/recharge/order: order polling result. */
export interface AgentRechargeStatus {
  order_id: string
  status: string
  balance: number
}

/** POST /api/v1/app/agent/referral: referral binding result. */
export interface AgentReferralResult {
  code: string
  balance: number
}
