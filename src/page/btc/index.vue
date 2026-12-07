<template>
  <!-- 激活付款页:仅展示固定收款地址 + 二维码,用户扫码/复制后直接转账。
       到账确认后设备自动激活,本页再无入口。 -->
  <div class="pay">
    <header class="topTitle">
      <div class="leftIcon" @click="goBack">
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
      <span class="title_text">{{ t('payTitle') }}</span>
      <div class="rightSpacer"></div>
    </header>

    <div class="pay__body">
      <!-- 已到账确认:等待区块阶段,稍后自动返回 -->
      <div class="pay__card" v-if="paid">
        <div class="pay__done">
          <van-loading type="spinner" size="26" color="#22c55e" />
          <strong>{{ t('payDetected') }}</strong>
          <p>{{ t('payDoneBack') }}</p>
        </div>
      </div>

      <!-- 已扫到转账但确认未满:显示进度,隐藏二维码避免重复付款 -->
      <div class="pay__card" v-else-if="pending">
        <div class="pay__done">
          <van-loading type="spinner" size="26" color="#3b9dff" />
          <strong>{{ t('payPendingTitle') }}</strong>
          <p>{{ t('payPendingTip', { n: requiredSats.toLocaleString(), c: pendingConfirms, m: minConfirms }) }}</p>
          <div class="pay__progress">
            <div class="pay__progress-bar">
              <div class="pay__progress-fill" :style="{ width: progressPct + '%' }"></div>
            </div>
            <span class="pay__progress-num num">{{ t('confirmCount', { c: pendingConfirms, n: minConfirms }) }}</span>
          </div>
        </div>
      </div>

      <!-- 待付款:地址 + 二维码 -->
      <div class="pay__card" v-else>
        <div class="pay__hint">
          <van-icon name="info-o" />
          <span>{{ t('payRequire', { n: requiredSats.toLocaleString() }) }}</span>
        </div>

        <img v-if="addrQr" class="pay__qr" :src="addrQr" alt="BTC address QR" />
        <div v-else class="pay__qr pay__qr--loading">
          <van-loading type="spinner" size="24" color="#787878" />
        </div>

        <div class="pay__addr num" @click="copyAddr">{{ addr || '...' }}</div>
        <van-button type="primary" round block class="pay__copy" @click="copyAddr">
          <van-icon name="records-o" style="margin-right: 6px" />{{ t('copyAddress') }}
        </van-button>
        <p class="pay__note muted">{{ t('payAutoActive') }}</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onActivated, onDeactivated, onMounted, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import QRCode from 'qrcode'
import { api } from '@/api'
import type { AppDeviceInfo } from '@/api/types'
import { useDeviceStore } from '@/stores/device'
import { copyText } from '@/utils/clipboard'

const { t } = useI18n()
const router = useRouter()
const deviceStore = useDeviceStore()

const info = ref<AppDeviceInfo | null>(null)
const addrQr = ref('')
let timer: number | undefined
let returning = false

const addr = computed(() => info.value?.btc_addr || '')
const requiredSats = computed(() => info.value?.required_sats ?? 32000)
const paid = computed(() => info.value?.paid ?? false)
// 服务端已扫到转账但确认数未达标:显示确认进度,隐藏二维码避免重复付款
const pending = computed(() => (info.value?.pending_sats ?? 0) > 0 && !paid.value)
const pendingConfirms = computed(() => info.value?.pending_confirmations ?? 0)
const minConfirms = computed(() => info.value?.min_confirmations ?? 3)
const progressPct = computed(() => {
  const m = Math.max(1, minConfirms.value)
  return Math.min(100, Math.round((pendingConfirms.value / m) * 100))
})

// QR 编码使用 bitcoin: URI,主流钱包扫码可直接进入转账界面
watch(addr, async (a) => {
  addrQr.value = a ? await QRCode.toDataURL(`bitcoin:${a}`, { margin: 1, width: 360 }) : ''
})

function goBack() {
  if (window.history.length > 1) router.back()
  else router.replace({ name: 'account' })
}

async function load() {
  if (!deviceStore.device) return
  try {
    const i = await api.deviceInfo({
      mc: deviceStore.device.mc,
      pubkey: deviceStore.device.pubkey || undefined,
    })
    info.value = i
    // 到账即回:已付款(确认中或已激活)说明无需再付款,自动返回首页
    if (i.paid && !returning) {
      returning = true
      showToast(t('payDetected'))
      window.setTimeout(() => router.replace({ name: 'account' }), 1200)
    }
  } catch {
    /* keep last known */
  }
}

async function copyAddr() {
  if (!addr.value) return
  try {
    await copyText(addr.value)
    showToast(t('copied'))
  } catch {
    showToast(t('copyFail'))
  }
}

onMounted(() => {
  load()
  timer = window.setInterval(load, 8000)
})
onActivated(() => {
  load()
  if (!timer) timer = window.setInterval(load, 8000)
})
onDeactivated(() => {
  if (timer) window.clearInterval(timer)
  timer = undefined
})
</script>

<style scoped>
.pay {
  min-height: 100vh;
  background: #1b1e28;
}
/* ===== TopTitle(与 account 页一致) ===== */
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
  color: #e2e2e2;
  text-align: center;
  font-size: 18px;
  font-weight: 700;
  line-height: 22px;
  letter-spacing: -0.408px;
}
.rightSpacer {
  width: 80px;
}
.pay__body {
  padding: 18px 16px 0;
}
.pay__card {
  background: #242733;
  border-radius: 12px;
  padding: 20px 18px;
}
.pay__hint {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  background: rgba(245, 158, 11, 0.1);
  border: 1px solid rgba(245, 158, 11, 0.3);
  border-radius: 8px;
  padding: 10px 12px;
  color: #f5a623;
  font-size: 13px;
  line-height: 1.5;
  margin-bottom: 18px;
}
.pay__qr {
  display: block;
  width: 210px;
  height: 210px;
  margin: 0 auto 16px;
  background: #fff;
  border-radius: 12px;
  padding: 10px;
}
.pay__qr--loading {
  display: flex;
  align-items: center;
  justify-content: center;
}
.pay__addr {
  font-size: 13px;
  word-break: break-all;
  color: #e2e2e2;
  background: #1b1e28;
  border-radius: 10px;
  padding: 12px 14px;
  cursor: pointer;
  text-align: center;
}
.pay__copy {
  margin-top: 14px;
}
.pay__note {
  text-align: center;
  margin: 14px 0 0;
  font-size: 12px;
}
.pay__done {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 18px 0;
}
.pay__done strong {
  color: #fff;
  font-size: 15px;
  text-align: center;
}
.pay__done p {
  margin: 0;
  color: #9a9a9a;
  font-size: 12px;
  line-height: 1.6;
  text-align: center;
}
.pay__progress {
  width: 100%;
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
.pay__progress-bar {
  width: 100%;
  height: 8px;
  background: #1b1e28;
  border-radius: 4px;
  overflow: hidden;
}
.pay__progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #3b9dff, #5ec8ff);
  border-radius: 4px;
  transition: width 0.4s ease;
}
.pay__progress-num {
  color: #3b9dff;
  font-size: 13px;
}
</style>
