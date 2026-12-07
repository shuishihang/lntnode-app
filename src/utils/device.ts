/** Parse the legacy device QR payload: mnemonic||permission||mc||alias||pub_key */
export interface DeviceQrPayload {
  mnemonic: string
  permission: string
  mc: string
  alias: string
  pubkey: string
}

export function parseDeviceQr(text: string): DeviceQrPayload | null {
  const parts = text.trim().split('||').map((s) => s.trim())
  // mnemonic||permission||mc||alias||pub_key  -> 5 parts
  if (parts.length === 5 && parts[2] && parts[4]) {
    return {
      mnemonic: parts[0],
      permission: parts[1],
      mc: parts[2],
      alias: parts[3],
      pubkey: parts[4],
    }
  }
  // mc||pub_key||npub  -> 3 parts (claw-box device format)
  if (parts.length === 3 && parts[0] && parts[1]) {
    return {
      mnemonic: '',
      permission: '',
      mc: parts[0],
      alias: '',
      pubkey: parts[1],
    }
  }
  // fallback: plain machine coding only
  if (parts.length === 1 && /^[A-Za-z]\d{1,10}$/.test(parts[0])) {
    return { mnemonic: '', permission: '', mc: parts[0], alias: '', pubkey: '' }
  }
  return null
}

export function formatTime(iso?: string): string {
  if (!iso) return ''
  const t = new Date(iso)
  if (Number.isNaN(t.getTime())) return iso
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${t.getFullYear()}-${pad(t.getMonth() + 1)}-${pad(t.getDate())} ${pad(t.getHours())}:${pad(t.getMinutes())}`
}

/** Date key for grouping push records: YYYY-MM-DD. */
export function dateKey(iso?: string): string {
  if (!iso) return ''
  return formatTime(iso).slice(0, 10)
}

const ASSET_COLORS = ['#10b981', '#3b82f6', '#f59e0b', '#8b5cf6', '#ec4899', '#14b8a6']

/** Stable per-asset accent color derived from the asset name. */
export function assetColor(name: string): string {
  let h = 0
  for (let i = 0; i < name.length; i++) h = (h * 31 + name.charCodeAt(i)) >>> 0
  return ASSET_COLORS[h % ASSET_COLORS.length]
}

/** Single-character badge label for an asset. */
export function assetInitial(name: string): string {
  return name.slice(0, 1).toUpperCase()
}

/** Extra addresses a device generated in the address manager (per mc). */
export interface ExtraAddr {
  address: string
  path: string
}

export function loadExtraAddrs(mc: string): ExtraAddr[] {
  try {
    const raw = localStorage.getItem(`fb_extra_addrs_${mc}`)
    return raw ? (JSON.parse(raw) as ExtraAddr[]) : []
  } catch {
    return []
  }
}

export function saveExtraAddr(mc: string, addr: ExtraAddr): void {
  const list = loadExtraAddrs(mc)
  list.push(addr)
  localStorage.setItem(`fb_extra_addrs_${mc}`, JSON.stringify(list))
}

/**
 * Deterministic fake BTC address for demo data (stable across reloads).
 * kind: p2tr (Taproot bc1p...) | p2wkh (SegWit bc1q...) | np2wkh (nested 3...)
 */
export function fakeBtcAddr(mc: string, salt: number, kind: 'p2tr' | 'p2wkh' | 'np2wkh'): string {
  const chars = 'qpzry9x8gf2tvdw0s3jn54khce6mua7l'
  let h = (5381 + salt * 7919) >>> 0
  for (let i = 0; i < mc.length; i++) h = ((h * 33) ^ mc.charCodeAt(i)) >>> 0
  const len = kind === 'p2tr' ? 58 : kind === 'p2wkh' ? 38 : 33
  let body = ''
  for (let i = 0; i < len; i++) {
    h = ((h * 33) ^ (h >>> 7)) >>> 0
    body += chars[h % chars.length]
  }
  if (kind === 'p2tr') return 'bc1p' + body
  if (kind === 'p2wkh') return 'bc1q' + body
  return '3' + body
}

/** Derivation path shown under each generated address. */
export const ADDR_PATHS: Record<'p2tr' | 'p2wkh' | 'np2wkh', string> = {
  p2tr: "m/86'/0'/0'",
  p2wkh: "m/84'/0'/0'",
  np2wkh: "m/49'/0'/0'",
}
