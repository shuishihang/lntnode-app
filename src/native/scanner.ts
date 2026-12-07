import { registerPlugin } from '@capacitor/core'

export interface NativeScanResult {
  text: string
  format: string
}

export interface NativeScanner {
  scan(): Promise<NativeScanResult>
}

/** Empty in H5; provided by the Android QR scanner plugin. */
export const NativeScanner = registerPlugin<NativeScanner>('QrScanner')
