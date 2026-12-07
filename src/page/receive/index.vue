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
          d="M93.78 539.92c-7.3 0-14.61-2.79-20.18-8.36-11.15-11.15-11.15-29.22 0-40.37l265.8-265.8c-11.15-11.15-11.15-29.22 0-40.37 11.15-11.15 29.22-11.15 40.37 0l-265.8 265.8c-5.58 5.58-12.89 8.36-20.19 8.36z"
          fill="#ffffff"></path>
        <path
          d="M930.83 540.24H93.46c-15.76 0-28.55-12.79-28.55-28.55 0-15.76 12.79-28.55 28.55-28.55h837.37c15.76 0 28.55 12.79 28.55 28.55 0 15.76-12.78 28.55-28.55 28.55z"
          fill="#ffffff"></path>
      </svg>
    </div>
    <span class="title_text">{{ isBtc ? t('btcInvoiceTitle') : t('lntInvoiceTitle') }}</span>
    <div class="rightLattice"></div>
  </header>

  <!-- BTC / LNT 共用收款发票(均为 lnbc... 发票) -->
  <div class="dialogContent">
    <div class="invBox">
      <div class="invForm">
        <div class="invLabel">{{ t('invAmountLabel') }}</div>
        <div class="invAmountRow">
          <input v-model="invAmount" type="number" min="1" :placeholder="isBtc ? t('invAmountPhBtc') : t('invAmountPh')"
            :disabled="!!invoice" />
          <span class="invUnit">{{ unit }}</span>
        </div>
        <div class="invLabel">{{ t('invMemo') }}</div>
        <div class="invAmountRow">
          <input v-model="invMemo" type="text" maxlength="30" :placeholder="t('sendMemoPh')" :disabled="!!invoice" />
        </div>
        <div class="invGenBtn" @click="onGenInvoice" v-if="!invoice">{{ t('genInvoice') }}</div>
        <div class="invGenBtn invReset" @click="resetInvoice" v-else>{{ t('rescan') }}</div>
      </div>
      <div class="invResult" v-if="invoice">
        <img class="invQr" :src="invoiceQr" alt="invoice qr" />
        <div class="invText" @click="copyInvoice">{{ invoice }}</div>
        <div class="invMeta">{{ t('invAmountLabel') }}: {{ invoiceAmount }} {{ unit }} · {{ t('tapCopy') }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import QRCode from 'qrcode'
import { api, errText } from '@/api'
import { useDeviceStore } from '@/stores/device'
import { copyText } from '@/utils/clipboard'

defineOptions({ name: 'ReceiveView' })

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const deviceStore = useDeviceStore()

const isBtc = computed(() => route.query.asset === 'btc')
const unit = computed(() => (isBtc.value ? 'sats' : 'LNT'))

const invAmount = ref('')
const invMemo = ref('')
const invoice = ref('')
const invoiceAmount = ref(0)
const invoiceQr = ref('')

async function onGenInvoice() {
  const dev = deviceStore.device
  if (!dev) return
  const n = Number(invAmount.value)
  if (!n || n <= 0 || !Number.isInteger(n)) {
    showToast(isBtc.value ? t('invAmountPhBtc') : t('invAmountPh'))
    return
  }
  try {
    const info = await api.createInvoice({
      mc: dev.mc,
      pubkey: dev.pubkey || '',
      asset: isBtc.value ? 'btc' : 'lnt',
      amount: n,
      memo: invMemo.value || unit.value,
      expiry_seconds: 3600,
    })
    invoice.value = info.invoice
    invoiceAmount.value = info.amount
    invoiceQr.value = await QRCode.toDataURL(info.invoice, { width: 240, margin: 1 })
    showToast(t('invCreated'))
  } catch (e) {
    showToast(errText(e))
  }
}

function resetInvoice() {
  invoice.value = ''
  invoiceQr.value = ''
  invoiceAmount.value = 0
}

async function copyInvoice() {
  try {
    await copyText(invoice.value)
    showToast(t('copied'))
  } catch {
    showToast(t('copyFail'))
  }
}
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

/* ===== 收款发票(BTC/LNT 共用) ===== */
.dialogContent {
  width: 100%;
  display: flex;
  align-items: center;
  flex-direction: column;
  padding-bottom: 32px;
}
.invBox {
  width: 360px;
  max-width: calc(100vw - 30px);
  margin-top: 31px;
  display: flex;
  align-items: center;
  flex-direction: column;
}
.invForm {
  width: 100%;
}
.invLabel {
  color: #9a9a9a;
  font-size: 13px;
  margin: 14px 0 6px;
}
.invAmountRow {
  display: flex;
  align-items: center;
  background: #232223;
  border-radius: 6px;
  height: 44px;
  padding: 0 12px;
}
.invAmountRow input {
  flex: 1;
  height: 42px;
  color: #fff;
  font-size: 15px;
  border: none;
  outline: none;
  background: transparent;
}
.invUnit {
  color: #9a9a9a;
  font-size: 14px;
  margin-left: 8px;
}
.invGenBtn {
  width: 100%;
  height: 45px;
  color: #fff;
  cursor: pointer;
  text-align: center;
  font-size: 15px;
  font-weight: 500;
  line-height: 45px;
  margin-top: 24px;
  border-radius: 8px;
  letter-spacing: 2px;
  background: #e54c70;
}
.invGenBtn:active {
  opacity: 0.85;
}
.invReset {
  background: #2b3652;
}
.invResult {
  width: 100%;
  margin-top: 24px;
  display: flex;
  align-items: center;
  flex-direction: column;
}
.invQr {
  width: 240px;
  height: 240px;
  border-radius: 8px;
  background: #fff;
  padding: 6px;
}
.invText {
  width: 100%;
  margin-top: 14px;
  padding: 10px 12px;
  color: #d8d8d8;
  font-size: 12px;
  line-height: 18px;
  word-break: break-all;
  background: #232223;
  border-radius: 6px;
  cursor: pointer;
  max-height: 110px;
  overflow: auto;
}
.invMeta {
  color: #9a9a9a;
  font-size: 12px;
  margin-top: 8px;
}
</style>
