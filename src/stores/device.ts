import { defineStore } from 'pinia'
import { hashPassword } from '@/utils/crypto'

export interface BoundDevice {
  mc: string
  pubkey: string
  /** alias from the QR code / server */
  alias: string
  /** user-defined device name set during binding */
  name: string
  /** per-device password hash: required when entering this account */
  pwdHash?: string
  /** mnemonic taken from the device QR code, display-only for the legacy flow */
  mnemonic?: string
  permission?: string
  boundAt: string
  /** fake toggle shown in the account "more" sheet */
  remoteEnabled?: boolean
}

interface DeviceState {
  devices: BoundDevice[]
  activeMc: string
}

export const useDeviceStore = defineStore('device', {
  state: (): DeviceState => ({ devices: [], activeMc: '' }),
  getters: {
    /** currently active device */
    device: (s): BoundDevice | null => s.devices.find((d) => d.mc === s.activeMc) || null,
    bound: (s): boolean => s.devices.length > 0,
  },
  actions: {
    /** Add or update a bound device and make it active.
     *  Identity is the pubkey: when the box was re-coded the entry with the
     *  old machine code is updated in place, so no manual re-bind is needed. */
    bind(d: BoundDevice) {
      const i = this.devices.findIndex(
        (x) => x.mc === d.mc || (!!d.pubkey && !!x.pubkey && x.pubkey === d.pubkey),
      )
      if (i >= 0) this.devices[i] = d
      else this.devices.push(d)
      this.activeMc = d.mc
    },
    setActive(mc: string) {
      if (this.devices.some((d) => d.mc === mc)) this.activeMc = mc
    },
    async verifyPwd(mc: string, pwd: string): Promise<boolean> {
      const d = this.devices.find((x) => x.mc === mc)
      if (!d?.pwdHash) return true
      return (await hashPassword(pwd)) === d.pwdHash
    },
    async setPwd(mc: string, pwd: string) {
      const d = this.devices.find((x) => x.mc === mc)
      if (d) d.pwdHash = await hashPassword(pwd)
    },
    setRemote(mc: string, on: boolean) {
      const d = this.devices.find((x) => x.mc === mc)
      if (d) d.remoteEnabled = on
    },
    rename(mc: string, name: string) {
      const d = this.devices.find((x) => x.mc === mc)
      if (d && name.trim()) d.name = name.trim()
    },
    /** Remove a device (default: active one); returns whether any remain. */
    unbind(mc?: string): boolean {
      const target = mc || this.activeMc
      this.devices = this.devices.filter((d) => d.mc !== target)
      if (this.activeMc === target) {
        this.activeMc = this.devices.length ? this.devices[0].mc : ''
      }
      return this.devices.length > 0
    },
  },
  persist: true,
})
