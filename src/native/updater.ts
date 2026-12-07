import { registerPlugin } from '@capacitor/core'

export interface UpdateInfo {
  versionCode: number
  versionName: string
  releaseNotes: string
  apkUrl: string
  sha256: string
  /** True when the server's versionCode is greater than the installed APK. */
  nativeUpdateAvailable: boolean
  /** Web bundle hot-update fields. */
  webVersion: string
  webUrl: string
  webSha256: string
}

export interface AppUpdater {
  checkUpdate(): Promise<{ update: UpdateInfo | null }>
  /** Downloads, verifies SHA-256 and opens the Android package installer. */
  installUpdate(options: { apkUrl: string; sha256: string }): Promise<void>
  /** Hot update: downloads the web bundle zip, verifies SHA-256, extracts it. */
  downloadWebBundle(options: {
    url: string
    sha256: string
    version: string
  }): Promise<{ path: string }>
  /** Reverts the WebView to the web assets bundled in the APK. */
  resetWebBasePath(): Promise<void>
}

export const AppUpdater = registerPlugin<AppUpdater>('AppUpdater')
