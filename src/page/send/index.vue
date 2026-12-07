<template>
  <!-- 顶部(复刻旧 App TopTitle mode1) -->
  <header class="topTitle">
    <div class="leftIcon" @click="router.back()">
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
    <span class="title_text">{{ t('sendTitle') }}</span>
    <div class="rightLattice"></div>
  </header>

  <div class="dialogContent">
    <div class="formBox">
      <!-- 收款发票(BTC/LNT 均为 lnbc 发票) -->
      <div class="formAlone">
        <div class="title">{{ t('sendInvoice') }}</div>
        <div class="addressBox">
          <div class="inputBox">
            <div class="textareaBox">
              <textarea v-model="address" class="text-box" :placeholder="t('sendInvoicePh')"></textarea>
            </div>
            <div class="iconBox" @click="openScan">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#EE4E73" stroke-width="1.8"
                stroke-linecap="round" stroke-linejoin="round">
                <path d="M4 8V6a2 2 0 0 1 2-2h2M16 4h2a2 2 0 0 1 2 2v2M20 16v2a2 2 0 0 1-2 2h-2M8 20H6a2 2 0 0 1-2-2v-2" />
                <path d="M7 9.5v1M10.5 9.5v1M14 9.5v1M17.5 9.5v1M7 12.5h10" />
              </svg>
            </div>
          </div>
        </div>
      </div>
      <!-- 当前币种 -->
      <div class="formAlone">
        <div class="title">{{ t('sendUnit') }}</div>
        <div class="addressBox">
          <div class="inputTextBox">
            <input v-model="unit" type="text" disabled />
            <div class="m-2">
              <img src="@/static/home/all.svg" alt="" />
            </div>
          </div>
        </div>
      </div>
      <!-- 转账金额(由发票自动解析) -->
      <div class="formAlone">
        <div class="title">{{ t('sendAmount') }}</div>
        <div class="addressBox">
          <div class="inputTextBox">
            <input v-model="amount" min="0" type="number" :placeholder="t('sendAmountPh')" disabled />
            <div class="unit">{{ unit }}</div>
          </div>
        </div>
      </div>
      <!-- 发票信息(解析结果) -->
      <div class="formAlone" v-if="invInfo && !invMismatch">
        <div class="title"></div>
        <div class="addressBox invInfo">
          <div class="invRow"><span>{{ t('invPayee') }}</span><b>{{ invInfo.payee_alias || invInfo.payee_mc }}</b></div>
          <div class="invRow"><span>{{ t('invExpiry') }}</span><b>{{ formatTime(invInfo.expires_at) }}</b></div>
          <div class="invRow" :class="{ paid: invInfo.paid }">
            <span>{{ t('status') }}</span><b>{{ invInfo.paid ? t('invStatusPaid') : t('invStatusPending') }}</b>
          </div>
        </div>
      </div>
      <!-- 币种不匹配提示（BTC 发票粘贴到 LNT 板块等） -->
      <div class="formAlone" v-if="invMismatch">
        <div class="title"></div>
        <div class="addressBox invMismatch">{{ invMismatch }}</div>
      </div>
      <!-- 转账密码(设备间转账用) -->
      <div class="formAlone">
        <div class="title">{{ t('sendPwd') }}</div>
        <div class="addressBox">
          <div class="inputTextBox">
            <input v-model="password" type="password" :placeholder="t('sendPwdPh')" />
          </div>
        </div>
      </div>
      <!-- 附言 -->
      <div class="formAlone">
        <div class="title">{{ t('sendMemo') }}</div>
        <div class="addressBox">
          <div class="inputBox1">
            <input v-model="memo" class="inputBox1_input" :placeholder="t('sendMemoPh')" maxlength="50" />
          </div>
        </div>
      </div>
    </div>
    <div class="submitBox">
      <button @click="onSubmit" :disabled="paying">{{ paying ? '...' : t('submit') }}</button>
    </div>
  </div>

  <!-- 全屏扫码 -->
  <van-popup v-model:show="scanning" position="bottom" :style="{ height: '100%' }" :close-on-click-overlay="false">
    <div class="scanPage">
      <div class="scanPage__top">
        <van-icon name="cross" size="22" color="#fff" @click="closeScan" />
        <span>{{ t('scanTip') }}</span>
        <div style="width: 22px"></div>
      </div>
      <div class="scanPage__frame">
        <div id="qr-reader-send" class="scanPage__reader"></div>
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
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'
import { Capacitor } from '@capacitor/core'
import { Html5Qrcode } from 'html5-qrcode'
import { NativeScanner } from '@/native/scanner'
import { showSuccessToast, showFailToast, showToast } from 'vant'
import { api, errText } from '@/api'
import type { InvoiceInfo } from '@/api/types'
import { useDeviceStore } from '@/stores/device'
import { formatTime } from '@/utils/device'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const deviceStore = useDeviceStore()

const which = computed(() => (route.query.asset === 'btc' ? 'btc' : 'lnt'))
const address = ref('')
const unit = ref(which.value === 'btc' ? 'sats' : 'LNT')
const amount = ref('')
const memo = ref('')
const password = ref('')
const paying = ref(false)
const invInfo = ref<InvoiceInfo | null>(null)
// 发票与当前转账币种不匹配时的提示（例如 LNT 板块粘贴了 BTC 发票）
const invMismatch = ref('')
// 已解析发票的真实资产类型，用于提交前二次校验，杜绝跨币种支付
const decodedAsset = ref<'btc' | 'lnt' | null>(null)

// 粘贴/扫码到 lnbc 发票后自动解析金额与收款方。
// BTC 与 LNT 是两套独立资产：发票自带 asset 标记，必须与当前板块一致，
// 否则不显示金额（尤其不能把 BTC 发票的 sats 当成 LNT 数量显示）。
let decodeTimer: number | undefined
watch(address, (v) => {
  invInfo.value = null
  amount.value = ''
  invMismatch.value = ''
  decodedAsset.value = null
  const inv = v.trim()
  if (!inv.startsWith('lnbc')) return
  window.clearTimeout(decodeTimer)
  decodeTimer = window.setTimeout(async () => {
    try {
      const info = await api.decodeInvoice({ invoice: inv })
      const invAsset = info.asset === 'btc' ? 'btc' : 'lnt'
      invInfo.value = info
      decodedAsset.value = invAsset
      if (invAsset !== which.value) {
        // 币种不匹配：清空金额并在下方给出明确提示，禁止支付。
        amount.value = ''
        invMismatch.value = which.value === 'lnt' ? t('btcInvOnly') : t('lntInvOnly')
        return
      }
      invMismatch.value = ''
      amount.value = String(info.amount)
    } catch { /* 非本网络发票,提交时再报错 */ }
  }, 400)
})

async function onSubmit() {
  const inv = address.value.trim()
  if (!inv) {
    showFailToast(t('sendInvoicePh'))
    return
  }
  // 前端拦截：当前板块与发票资产不一致，绝不发起跨币种支付。
  if (invMismatch.value) {
    showFailToast(invMismatch.value)
    return
  }
  if (!password.value) {
    showFailToast(t('sendPwdPh'))
    return
  }
  const dev = deviceStore.device
  if (!dev) return
  paying.value = true
  try {
    const r = await api.payInvoice({
      mc: dev.mc,
      pubkey: dev.pubkey || '',
      password: password.value,
      invoice: inv,
    })
    showSuccessToast(t('payOk', { n: r.amount, u: r.asset === 'btc' ? 'sats' : 'LNT' }))
    router.back()
  } catch (e) {
    const msg = errText(e)
    if (/password/i.test(msg)) showFailToast(t('wrongPwd'))
    else if (/own invoice/i.test(msg)) showFailToast(t('invSelfPay'))
    else if (/btc payment.*not.*available|btc.*not.*support|only lnt/i.test(msg)) showFailToast(t('btcPayClosed'))
    else if (/already paid/i.test(msg)) showFailToast(t('invPaid'))
    else if (/expired/i.test(msg)) showFailToast(t('invExpired'))
    else if (/no transfer password/i.test(msg)) showFailToast(t('noPwdSet'))
    else showFailToast(msg)
  } finally {
    paying.value = false
  }
}

// ---- 扫码 ----
const scanning = ref(false)
const cameraOn = ref(false)
const cameraLoading = ref(false)
let scanner: Html5Qrcode | null = null

async function openScan() {
  // Android uses the same full-screen native scanner as the bind page; the
  // WebView camera path stays for pure-H5 usage.
  if (Capacitor.isNativePlatform() && Capacitor.getPlatform() === 'android') {
    cameraLoading.value = true
    try {
      const result = await NativeScanner.scan()
      if (result.text) address.value = result.text
    } catch (e) {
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
  setTimeout(() => startScan(), 300)
}

async function startScan() {
  if (cameraOn.value) return
  cameraLoading.value = true
  try {
    scanner = new Html5Qrcode('qr-reader-send', {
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
      (text) => {
        stopScan()
        scanning.value = false
        address.value = text
      },
      () => { /* decode miss */ },
    )
    cameraOn.value = true
  } catch (e) {
    scanner = null
    console.warn('camera error', e)
    showToast({ message: t('cameraFail'), duration: 4000 })
  } finally {
    cameraLoading.value = false
  }
}

async function stopScan() {
  if (!scanner) return
  try { await scanner.stop() } catch { /* noop */ }
  try { await scanner.clear() } catch { /* noop */ }
  scanner = null
  cameraOn.value = false
}

async function closeScan() {
  await stopScan()
  scanning.value = false
}

onBeforeUnmount(stopScan)
</script>

<style scoped>
/* ===== TopTitle mode1(复刻旧 App) ===== */
.topTitle {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: calc(42px + env(safe-area-inset-top));
  padding: env(safe-area-inset-top) 0 0;
  background: #242733;
}
.leftIcon {
  width: 80px;
  height: 20px;
  display: flex;
  margin-left: 10px;
  align-items: center;
  cursor: pointer;
}
.title_text {
  flex: 1;
  min-width: 0;
  color: #e2e2e2;
  text-align: center;
  font-size: 18px;
  font-weight: 700;
  line-height: 22px;
  letter-spacing: -0.408px;
  white-space: nowrap;
}
.rightLattice {
  width: 80px;
  margin-right: 10px;
}

/* ===== 表单(复刻旧 App unmanaged/transfer) ===== */
.dialogContent {
  width: 100%;
  display: flex;
  padding-top: 42px;
  align-items: center;
  flex-direction: column;
  justify-content: center;
  padding-bottom: 32px;
}
.formBox {
  display: flex;
  align-items: center;
  flex-direction: column;
}
.formAlone {
  width: 360px;
  max-width: calc(100vw - 38px);
  display: flex;
  margin-top: 16px;
  align-items: flex-start;
  position: relative;
  justify-content: space-between;
}
.formAlone:nth-child(2) {
  margin-top: 25px;
}
.formAlone:nth-child(4) {
  margin-top: 22px;
}
.title {
  width: 65px;
  color: #fff;
  font-size: 16px;
  font-weight: 400;
  line-height: 22px;
  text-align: right;
  letter-spacing: -0.408px;
  flex-shrink: 0;
  padding-top: 8px;
}
.addressBox {
  width: 280px;
  display: flex;
  align-items: flex-start;
  flex-direction: column;
  justify-content: center;
}
.inputBox {
  width: 280px;
  max-width: 100%;
  height: 80px;
  display: flex;
  align-items: center;
  background: #242733;
  border-radius: 6px;
}
.textareaBox {
  flex: 1;
  height: 60px;
  display: flex;
  padding: 0 8px;
  align-items: center;
}
.text-box {
  width: 100%;
  resize: none;
  border: none;
  outline: none;
  height: 60px;
  color: #fff;
  font-size: 14px;
  font-weight: 400;
  background-color: transparent;
}
.iconBox {
  width: 20px;
  height: 30px;
  display: flex;
  align-items: center;
  margin-right: 12px;
  justify-content: center;
  flex-shrink: 0;
  cursor: pointer;
}
.inputTextBox {
  width: 280px;
  max-width: 100%;
  height: 37px;
  display: flex;
  position: relative;
  align-items: center;
}
.inputTextBox input {
  width: 240px;
  max-width: calc(100% - 26px);
  height: 37px;
  color: #fff;
  font-size: 14px;
  padding: 0 10px;
  font-weight: 400;
  border: none;
  outline: none;
  border-radius: 6px;
  background: #242733;
}
.m-2 {
  width: 18px;
  height: 18px;
  display: flex;
  margin-left: 6px;
  align-items: center;
  justify-content: center;
}
.m-2 img {
  width: 18px;
  height: 18px;
}
.unit {
  color: #b4b3b3;
  font-size: 14px;
  font-weight: 400;
  line-height: 22px;
  margin-left: 6px;
}
.inputBox1 {
  width: 280px;
  max-width: 100%;
  height: 80px;
}
.inputBox1_input {
  width: 264px;
  height: 64px;
  padding: 8px;
  color: #fff;
  font-size: 14px;
  font-weight: 400;
  border: none;
  outline: none;
  border-radius: 6px;
  background: #242733;
  word-break: break-all;
}
.invInfo {
  background: #242733;
  border-radius: 6px;
  padding: 8px 12px;
}
.invRow {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 26px;
  font-size: 12px;
}
.invRow span {
  color: #9a9a9a;
}
.invRow b {
  color: #e2e2e2;
  font-weight: 500;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.invRow.paid b {
  color: #39a72a;
}
.invMismatch {
  background: rgba(238, 78, 115, 0.12);
  border: 1px solid #ee4e73;
  border-radius: 6px;
  padding: 10px 12px;
  color: #ee4e73;
  font-size: 13px;
  line-height: 1.5;
}
.submitBox button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.submitBox {
  width: 351px;
  max-width: calc(100vw - 38px);
  height: 50px;
  display: flex;
  margin-top: 74px;
  align-items: center;
  justify-content: center;
}
.submitBox button {
  display: flex;
  width: 100%;
  height: 45px;
  justify-content: center;
  align-items: center;
  border: none;
  color: #fff;
  text-align: center;
  font-size: 16px;
  font-weight: 400;
  border-radius: 8px;
  background: #e54c70;
  box-shadow: 0 4px 16px rgba(229, 76, 112, 0.2);
  cursor: pointer;
}
.submitBox button:active {
  opacity: 0.85;
}

/* ===== 全屏扫码 ===== */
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
  animation: fb-scan-move 2.6s ease-in-out infinite;
}
@keyframes fb-scan-move {
  0%, 100% { top: 14%; }
  50% { top: 84%; }
}
.scanPage__idle {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
