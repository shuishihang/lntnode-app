<template>
  <!-- 顶部(复刻旧 App TopTitle mode3) -->
  <header class="topTitle">
    <div class="leftIcon2" @click="router.back()">
      <svg t="1733883635103" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg"
        width="20" height="20">
        <path
          d="M360.2 806.97c-7.3 0-14.61-2.79-20.18-8.36L72.98 531.58c-11.15-11.15-11.15-29.22 0-40.37 11.15-11.15 29.22-11.15 40.37 0l267.03 267.03c11.15 11.15 11.15 29.22 0 40.37-5.58 5.58-12.88 8.36-20.18 8.36z"
          fill="#ffffff"></path>
        <path
          d="M93.78 539.92c-7.3 0-14.61-2.79-20.18-8.36-11.15-11.15-11.15-29.22 0-40.37l265.8-265.8c11.15-11.15 29.22-11.15 40.37 0 11.15 11.15 11.15 29.22 0 40.37l-265.8 265.8c-5.58 5.58-12.89 8.36-20.19 8.36z"
          fill="#ffffff"></path>
        <path
          d="M930.83 540.24H93.46c-15.76 0-28.55-12.79-28.55-28.55 0-15.76 12.79-28.55 28.55-28.55h837.37c15.76 0 28.55 12.79 28.55 28.55 0 15.76-12.78 28.55-28.55 28.55z"
          fill="#ffffff"></path>
      </svg>
    </div>
    <span class="title_text">{{ t('bind') }}</span>
    <div class="rightLattice"></div>
  </header>

  <div class="login">
    <!-- 表单(复刻旧 App login 页:粉色标签 + #232223 输入框) -->
    <div class="fromBox">
      <div class="sendingSats">
        <div class="sendingSats_title">{{ t('mc') }}</div>
        <div class="inputBox">
          <div class="fieldBox">
            <input v-model="mcInput" :placeholder="t('loginMcPh')" :readonly="mcLocked" class="mcInput" :class="{ 'mcInput--locked': mcLocked }" />
          </div>
          <div class="iconBox" @click="openScan" :title="mcLocked ? t('mcLockedTip') : ''">
            <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#EE4E73" stroke-width="1.8"
              stroke-linecap="round" stroke-linejoin="round">
              <path d="M4 8V6a2 2 0 0 1 2-2h2M16 4h2a2 2 0 0 1 2 2v2M20 16v2a2 2 0 0 1-2 2h-2M8 20H6a2 2 0 0 1-2-2v-2" />
              <path d="M7 9.5v1M10.5 9.5v1M14 9.5v1M17.5 9.5v1M7 12.5h10" />
            </svg>
          </div>
        </div>
      </div>
      <div class="sendingSats">
        <div class="sendingSats_title">{{ t('devName') }}</div>
        <div class="inputBox">
          <div class="ordinary">
            <input v-model="nameInput" :placeholder="t('devNamePh')" />
          </div>
        </div>
      </div>
      <div class="sendingSats">
        <div class="sendingSats_title">{{ t('setPwd') }}</div>
        <div class="inputBox">
          <div class="fieldBox">
            <input v-model="pwd" :type="pwdVisible ? 'text' : 'password'" :placeholder="t('pwdPh')" />
          </div>
          <div class="checkBox" @click="pwdVisible = !pwdVisible">
            <van-icon :name="pwdVisible ? 'eye-o' : 'closed-eye'" size="18" color="#AFAFAF" />
          </div>
        </div>
      </div>
      <div class="sendingSats">
        <div class="sendingSats_title">{{ t('pwdConfirm') }}</div>
        <div class="inputBox">
          <div class="fieldBox">
            <input v-model="pwd2" :type="pwd2Visible ? 'text' : 'password'" :placeholder="t('pwdConfirmPh')" />
          </div>
          <div class="checkBox" @click="pwd2Visible = !pwd2Visible">
            <van-icon :name="pwd2Visible ? 'eye-o' : 'closed-eye'" size="18" color="#AFAFAF" />
          </div>
        </div>
      </div>
      <div class="pubkeyTip" v-if="shortPub">{{ t('pubkey') }}: {{ shortPub }}</div>
    </div>

    <div class="transferButton">
      <button @click="onBind" :disabled="loading">{{ loading ? '…' : t('finishBind') }}</button>
    </div>
  </div>

  <!-- 全屏扫码(旧 App QRCodeScanner 方式) -->
  <van-popup v-model:show="scanning" position="bottom" :style="{ height: '100%' }" :close-on-click-overlay="false">
    <div class="scanPage">
      <div class="scanPage__top">
        <van-icon name="cross" size="22" color="#fff" @click="closeScan" />
        <span>{{ t('scanTip') }}</span>
        <div style="width: 22px"></div>
      </div>
      <div class="scanPage__frame">
        <div id="qr-reader" class="scanPage__reader"></div>
        <div class="scanPage__overlay">
          <span class="corner corner--tl"></span>
          <span class="corner corner--tr"></span>
          <span class="corner corner--bl"></span>
          <span class="corner corner--br"></span>
          <div v-if="cameraOn" class="scan-line"></div>
        </div>
        <div v-if="cameraLoading && !cameraOn" class="scanPage__idle">
          <van-loading type="spinner" color="#EE4E73" />
        </div>
      </div>
    </div>
  </van-popup>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { Capacitor } from '@capacitor/core'
import { Html5Qrcode } from 'html5-qrcode'
import { NativeScanner } from '@/native/scanner'
import { showToast } from 'vant'
import { api, errText } from '@/api'
import { parseDeviceQr, type DeviceQrPayload } from '@/utils/device'
import { useDeviceStore } from '@/stores/device'
import { hashPassword } from '@/utils/crypto'

const { t } = useI18n()
const router = useRouter()
const deviceStore = useDeviceStore()

// ---- 表单字段(旧 App 单页表单方式) ----
const mcInput = ref('')
// Once a device QR is scanned, the machine code is identity-bound and must
// not be edited — only the device name and password stay editable.
const mcLocked = ref(false)
const nameInput = ref('')
const pwd = ref('')
const pwd2 = ref('')
const pwdVisible = ref(false)
const pwd2Visible = ref(false)
const loading = ref(false)

const payload = ref<DeviceQrPayload | null>(null)

const shortPub = computed(() => {
  const k = payload.value?.pubkey || ''
  return k.length > 20 ? `${k.slice(0, 10)}…${k.slice(-6)}` : ''
})

// ---- 扫码(全屏) ----
const scanning = ref(false)
const cameraOn = ref(false)
const cameraLoading = ref(false)
let scanner: Html5Qrcode | null = null

async function openScan() {
  if (Capacitor.isNativePlatform() && Capacitor.getPlatform() === 'android') {
    cameraLoading.value = true
    try {
      const result = await NativeScanner.scan()
      if (result.text) acceptQrText(result.text)
    } catch (e) {
      // The plugin rejects with message "Scan cancelled" / code
      // "SCAN_CANCELLED" both when the user closes the scanner and when the
      // native activity finished without a result — stay silent there.
      const err = e as { message?: string; code?: string }
      const sig = `${err?.code || ''} ${err?.message || ''}`
      if (!/SCAN_CANCELLED/i.test(sig)) showToast(`${t('scanFail')} [${sig}]`)
    } finally {
      cameraLoading.value = false
    }
    return
  }
  if (!navigator.mediaDevices?.getUserMedia) {
    showToast(t('cameraInsecure'))
    return
  }
  scanning.value = true
  // 等 DOM 渲染出 #qr-reader
  setTimeout(() => {
    startScan()
  }, 300)
}

async function startScan() {
  if (cameraOn.value) return
  cameraLoading.value = true
  try {
    scanner = new Html5Qrcode('qr-reader', {
      verbose: false,
      useBarCodeDetectorIfSupported: true,
    })
    await scanner.start(
      { facingMode: 'environment' },
      {
        fps: 15,
        qrbox: (vw: number, vh: number) => {
          const edge = Math.floor(Math.min(vw, vh) * 0.72)
          return { width: edge, height: edge }
        },
        aspectRatio: 1.0,
      },
      async (text) => {
        // Validate before closing, so unrelated QR codes keep the camera open.
        const p = parseDeviceQr(text)
        if (!p) {
          showToast(t('parseFail'))
          return
        }
        try { navigator.vibrate?.(120) } catch { /* noop */ }
        await stopScan()
        scanning.value = false
        acceptQrText(text)
      },
      () => { /* per-frame decode miss, ignore */ },
    )
    cameraOn.value = true
  } catch (e) {
    scanner = null
    const name = (e as { name?: string })?.name || ''
    const msg = String(e instanceof Error ? e.message : e || '')
    let key = 'cameraFail'
    if (/NotAllowed|PermissionDenied/i.test(name + msg)) key = 'cameraDenied'
    else if (/NotFound|DevicesNotFound|Overconstrained/i.test(name + msg)) key = 'cameraNone'
    else if (/NotReadable|TrackStart/i.test(name + msg)) key = 'cameraBusy'
    showToast({ message: t(key), duration: 4000 })
    console.warn('camera error', name, e)
  } finally {
    cameraLoading.value = false
  }
}

async function stopScan() {
  if (!scanner) return
  try { await scanner.stop() } catch { /* already stopped */ }
  try { await scanner.clear() } catch { /* noop */ }
  scanner = null
  cameraOn.value = false
}

async function closeScan() {
  await stopScan()
  scanning.value = false
}

onBeforeUnmount(stopScan)

function acceptQrText(text: string) {
  const p = parseDeviceQr(text)
  if (!p) {
    showToast(t('parseFail'))
    return
  }
  payload.value = p
  mcInput.value = p.mc
  mcLocked.value = true
  if (!nameInput.value) nameInput.value = p.mc
}

// ---- 绑定(带旧 App 式校验) ----
async function onBind() {
  if (mcInput.value.trim() === '') {
    showToast(t('loginMcPh'))
    return
  }
  if (nameInput.value.trim() === '') {
    showToast(t('devNamePh'))
    return
  }
  if (pwd.value.length < 8) {
    showToast(t('pwdTooShort'))
    return
  }
  if (pwd.value !== pwd2.value) {
    showToast(t('pwdMismatch'))
    return
  }
  loading.value = true
  try {
    const mc = mcInput.value.trim()
    const info = await api.deviceInfo({ mc, pubkey: payload.value?.pubkey || undefined })
    deviceStore.bind({
      mc: info.mc,
      pubkey: info.pubkey || payload.value?.pubkey || '',
      alias: info.alias || payload.value?.alias || '',
      name: nameInput.value.trim() || mc,
      pwdHash: await hashPassword(pwd.value),
      mnemonic: payload.value?.mnemonic,
      permission: payload.value?.permission,
      boundAt: new Date().toISOString(),
    })
    showToast(t('bindOk'))
    router.replace({ name: 'home' })
  } catch (e) {
    const msg = errText(e)
    if (/pubkey required/i.test(msg)) showToast(t('bindScanRequired'))
    else if (/device not found|pubkey/i.test(msg)) showToast(t('deviceNotFound'))
    else if (/Network|timeout|ERR/i.test(msg)) showToast(t('networkError'))
    else showToast(msg || t('parseFail'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ===== TopTitle(复刻旧 App mode1) ===== */
.topTitle {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: calc(42px + env(safe-area-inset-top));
  padding: env(safe-area-inset-top) 0 0;
  background: #242733;
}
.leftIcon2 {
  width: 100px;
  height: 20px;
  display: flex;
  margin-left: 10px;
  align-items: center;
  cursor: pointer;
}
.title_text {
  color: #e2e2e2;
  text-align: center;
  font-size: 18px;
  font-weight: 700;
  line-height: 22px;
  letter-spacing: -0.408px;
}
.rightLattice {
  width: 100px;
  margin-right: 10px;
}

/* ===== 表单(复刻旧 App login) ===== */
.login {
  display: flex;
  align-items: center;
  flex-direction: column;
  padding-bottom: 32px;
}
.fromBox {
  width: 320px;
  max-width: calc(100vw - 40px);
  margin-top: 40px;
}
.sendingSats {
  display: flex;
  align-items: flex-start;
  flex-direction: column;
}
.sendingSats:nth-child(2),
.sendingSats:nth-child(3),
.sendingSats:nth-child(4) {
  margin-top: 14px;
}
.sendingSats_title {
  color: #e54c70;
  font-size: 15px;
  font-weight: 600;
  line-height: 22px;
  letter-spacing: -0.408px;
}
.inputBox {
  width: 100%;
  height: 48px;
  display: flex;
  flex-shrink: 0;
  margin-top: 6px;
  border-radius: 8px;
  background: #232223;
  align-items: center;
  justify-content: space-between;
}
.fieldBox {
  flex: 1;
  height: 48px;
  margin-left: 12px;
  display: flex;
  align-items: center;
  min-width: 0;
}
.fieldBox input,
.ordinary input {
  width: 100%;
  height: 48px;
  color: #fff;
  font-size: 15px;
  padding: 0;
  border: none;
  outline: none;
  font-weight: 500;
  line-height: 22px;
  background: #232223;
}
/* 扫码填充后的设备编码锁定态:灰字,不可编辑 */
.mcInput--locked {
  color: #8a8a8a !important;
}
.ordinary {
  flex: 1;
  height: 48px;
  margin-left: 12px;
  display: flex;
  align-items: center;
  min-width: 0;
}
.iconBox,
.checkBox {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
  cursor: pointer;
}
.pubkeyTip {
  margin-top: 10px;
  font-size: 11px;
  color: #787878;
  word-break: break-all;
}

/* 提交按钮(复刻旧 App transferButton) */
.transferButton {
  width: 360px;
  max-width: calc(100vw - 30px);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  margin-top: 80px;
}
.transferButton button {
  display: flex;
  width: 100%;
  height: 45px;
  padding: 0;
  justify-content: center;
  align-items: center;
  gap: 16px;
  border: none;
  color: #fff;
  text-align: center;
  font-size: 16px;
  font-weight: 400;
  flex-shrink: 0;
  border-radius: 8px;
  background: #e54c70;
  box-shadow: 0 4px 16px rgba(229, 76, 112, 0.2);
  cursor: pointer;
}
.transferButton button:active {
  opacity: 0.85;
}
.transferButton button:disabled {
  opacity: 0.6;
}

/* ===== 全屏扫码页 ===== */
.scanPage {
  height: 100%;
  background: #15171c;
  display: flex;
  flex-direction: column;
}
.scanPage__top {
  height: calc(50px + env(safe-area-inset-top));
  padding: env(safe-area-inset-top) 16px 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #242733;
  color: #e2e2e2;
  font-size: 15px;
}
.scanPage__frame {
  position: relative;
  width: 100%;
  max-width: 340px;
  aspect-ratio: 1 / 1;
  margin: 60px auto 0;
  border-radius: 12px;
  overflow: hidden;
  background: #000;
}
.scanPage__reader {
  position: absolute;
  inset: 0;
}
.scanPage__reader :deep(video) {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.scanPage__reader :deep(#qr-shaded-region) {
  border: none !important;
  box-shadow: none !important;
}
.scanPage__overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
}
.corner {
  position: absolute;
  width: 34px;
  height: 34px;
  border: 0 solid #ee4e73;
}
.corner--tl {
  top: 16px;
  left: 16px;
  border-top-width: 3px;
  border-left-width: 3px;
  border-top-left-radius: 12px;
}
.corner--tr {
  top: 16px;
  right: 16px;
  border-top-width: 3px;
  border-right-width: 3px;
  border-top-right-radius: 12px;
}
.corner--bl {
  bottom: 16px;
  left: 16px;
  border-bottom-width: 3px;
  border-left-width: 3px;
  border-bottom-left-radius: 12px;
}
.corner--br {
  bottom: 16px;
  right: 16px;
  border-bottom-width: 3px;
  border-bottom-right-radius: 12px;
  border-right-width: 3px;
}
.scan-line {
  position: absolute;
  left: 12%;
  right: 12%;
  height: 2px;
  border-radius: 1px;
  background: linear-gradient(90deg, transparent, #ee4e73 30%, #ff8aa5 50%, #ee4e73 70%, transparent);
  box-shadow: 0 0 14px rgba(238, 78, 115, 0.85);
  animation: fb-scan-move 2.6s ease-in-out infinite;
}
@keyframes fb-scan-move {
  0%,
  100% {
    top: 14%;
  }
  50% {
    top: 84%;
  }
}
.scanPage__idle {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
