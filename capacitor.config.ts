import type { CapacitorConfig } from '@capacitor/cli'

const config: CapacitorConfig = {
  appId: 'com.lightningnode.app',
  appName: '闪电节点',
  webDir: 'dist',
  // Keep bundled web assets on the local origin (secure context, so the
  // camera API works). The API base is configured separately at runtime.
  server: {
    androidScheme: 'https',
    cleartext: true,
  },
  android: {
    // The bundled origin is https://localhost but the production API is HTTP.
    allowMixedContent: true,
  },
}

export default config
