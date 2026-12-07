<template>
  <router-view v-slot="{ Component }">
    <keep-alive include="HomeView">
      <component :is="Component" />
    </keep-alive>
  </router-view>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { Capacitor, registerPlugin } from '@capacitor/core'
import { showToast } from 'vant'
import { useI18n } from 'vue-i18n'
import { AppUpdater, type UpdateInfo } from '@/native/updater'

const { t } = useI18n()

// Web bundle version baked into this build by the release script
// (.env.production.local -> VITE_WEB_VERSION). Lets the app know whether the
// APK's bundled web assets are newer than the last hot-applied bundle.
const WEB_VERSION = (import.meta.env.VITE_WEB_VERSION as string) || '1'
const APPLIED_KEY = 'webAppliedVersion'
const RESUME_KEY = 'pendingApkUpdate'

// Capacitor's built-in core plugin: switches/persists the WebView base path
// so a downloaded web bundle replaces the bundled assets without any APK
// installation (seamless H5-style update, like the previous nested-H5 app).
const WebViewPlugin = registerPlugin<{
  setServerBasePath(options: { path: string }): Promise<void>
  persistServerBasePath(): Promise<void>
}>('WebView')

function isAndroid() {
  return Capacitor.isNativePlatform() && Capacitor.getPlatform() === 'android'
}

/** Numeric dot-segment comparison: '20261204.2' vs '20261204.1' etc. */
function newer(a: string, b: string): boolean {
  if (!a || !b) return false
  const pa = a.split('.').map((x) => parseInt(x, 10) || 0)
  const pb = b.split('.').map((x) => parseInt(x, 10) || 0)
  for (let i = 0; i < Math.max(pa.length, pb.length); i++) {
    const da = pa[i] || 0
    const db = pb[i] || 0
    if (da !== db) return da > db
  }
  return false
}

async function checkForUpdate() {
  if (!isAndroid()) return
  try {
    // 0) If the APK ships web assets newer than the last hot-applied bundle,
    //    revert to the bundled assets first.
    const applied = localStorage.getItem(APPLIED_KEY) || ''
    if (newer(WEB_VERSION, applied)) {
      try {
        await AppUpdater.resetWebBasePath()
      } catch { /* no-op on older native builds */ }
      localStorage.setItem(APPLIED_KEY, WEB_VERSION)
    }

    const { update } = await AppUpdater.checkUpdate()
    const info: UpdateInfo | null = update
    if (!info) return

    // 1) Native layer changed -> full APK update (forced, no dialog).
    if (info.nativeUpdateAvailable) {
      try {
        await AppUpdater.installUpdate({ apkUrl: info.apkUrl, sha256: info.sha256 })
      } catch (e) {
        // First run needs the "install unknown apps" permission. The native
        // side already opened the settings page; remember the update and
        // continue automatically when the user comes back.
        const code = String((e as { code?: string })?.code || '')
        if (code === 'INSTALL_PERMISSION_REQUIRED') {
          localStorage.setItem(RESUME_KEY, JSON.stringify({ apkUrl: info.apkUrl, sha256: info.sha256 }))
          showToast({ message: t('updGrantTip'), duration: 3000 })
        }
      }
      return
    }

    // 2) Only web content changed -> seamless hot update: download the
    //    bundle, switch the WebView base path; the app reloads instantly
    //    with the new H5, no installer, no user interaction.
    if (info.webVersion && info.webUrl && newer(info.webVersion, WEB_VERSION)) {
      const { path } = await AppUpdater.downloadWebBundle({
        url: info.webUrl,
        sha256: info.webSha256 || '',
        version: info.webVersion,
      })
      localStorage.setItem(APPLIED_KEY, info.webVersion)
      await WebViewPlugin.setServerBasePath({ path })
      await WebViewPlugin.persistServerBasePath()
    }
  } catch {
    // Update checks must never disturb normal app usage.
  }
}

// When the user returns from the permission settings page, resume the
// pending APK update automatically (attempt once per return).
document.addEventListener('visibilitychange', () => {
  if (document.visibilityState !== 'visible') return
  const raw = localStorage.getItem(RESUME_KEY)
  if (!raw) return
  let pending: { apkUrl: string; sha256: string } | null = null
  try { pending = JSON.parse(raw) } catch { localStorage.removeItem(RESUME_KEY) }
  if (!pending) return
  AppUpdater.installUpdate(pending)
    .then(() => localStorage.removeItem(RESUME_KEY))
    .catch(() => { /* stay pending; user can reopen the app to retry */ })
})

onMounted(checkForUpdate)
</script>

<style>
#app {
  min-height: 100vh;
}
</style>
