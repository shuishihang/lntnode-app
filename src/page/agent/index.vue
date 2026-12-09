<template>
  <!-- 顶部:返回 + 智能体 + 当前设备编码 -->
  <header class="topTitle agentTop">
    <button type="button" class="leftIcon" :aria-label="t('agentBack')" @click="goBack">
      <svg viewBox="0 0 1024 1024" width="20" height="20" aria-hidden="true">
        <path d="M360.2 806.97c-7.3 0-14.61-2.79-20.18-8.36L72.98 531.58c-11.15-11.15-11.15-29.22 0-40.37 11.15-11.15 29.22-11.15 40.37 0l267.03 267.03c5.58 5.58 12.88 8.36 20.18 8.36s14.61-2.79 20.18-8.36l267.03-267.03c11.15-11.15 29.22-11.15 0-40.37-11.15 11.15-29.22 11.15-40.37 0L380.38 798.6c-5.57 5.57-12.87 8.37-20.18 8.37z" fill="currentColor" />
        <path d="M930.83 540.24H93.46c-15.76 0-28.55-12.79-28.55-28.55s12.79-28.55 28.55-28.55h837.37c15.76 0 28.55 12.79 28.55 28.55s-12.79 28.55-28.55 28.55-28.55-12.79-28.55-28.55z" fill="currentColor" />
      </svg>
    </button>
    <span class="title_text">{{ t('agentTitle') }}</span>
    <div class="rightText" :title="deviceStore.device?.mc">{{ deviceStore.device?.mc || '—' }}</div>
  </header>

  <div class="agentPage">
    <div class="previewTip" :class="{ liveTip: agentLive }">
      <van-icon :name="agentLive ? 'success' : 'info-o'" size="14" />
      <span>{{ previewText }}</span>
    </div>

    <!-- Banner 轮播 -->
    <van-swipe v-if="banners.length" class="heroSwipe" :autoplay="5000" :loop="banners.length > 1"
      :show-indicators="false" @change="heroIndex = $event">
      <van-swipe-item v-for="b in banners" :key="b.id">
        <div class="heroSlide" :style="{ background: b.bg }">
          <div class="heroGlow heroGlow1"></div>
          <div class="heroGlow heroGlow2"></div>
          <div class="heroContent">
            <div class="heroBadge">OpenClaw</div>
            <h1>{{ b.title }}</h1>
            <p>{{ b.desc }}</p>
            <div v-if="banners.length > 1" class="heroDots" aria-hidden="true">
              <span v-for="(_, n) in banners" :key="n" :class="{ active: n === heroIndex }"></span>
            </div>
          </div>
          <div class="heroOrb" aria-hidden="true"><span>AI</span></div>
        </div>
      </van-swipe-item>
    </van-swipe>

    <section class="panel balancePanel" :aria-label="t('agentBalance')">
      <div class="apiRow">
        <span class="apiLabel">{{ t('agentApiKey') }}</span>
        <span class="apiValue">sk-****-****-{{ apiKeyLast4 }}</span>
        <button type="button" class="referralBtn" @click="openReferral">
          {{ boundReferral ? t('agentBoundPrefix') + boundReferral : t('agentBindReferral') }}
        </button>
      </div>
      <div class="balanceDivider"></div>
      <div class="balanceMain">
        <div>
          <div class="balanceLabel">{{ t('agentBalance') }}</div>
          <div class="balanceValue"><span>¥</span>{{ balance }}</div>
        </div>
        <button type="button" class="rechargeBtn" @click="openRecharge">{{ t('agentRecharge') }}</button>
      </div>
      <div class="usageHead">
        <span>{{ t('agentUsage') }}</span>
        <span class="usagePreview">{{ accountLoaded ? t('agentUsageLive') : t('agentUsageUnavailable') }}</span>
      </div>
      <div class="statsGrid">
        <div class="statItem">
          <span class="statValue">{{ stats.recharged }}</span>
          <span class="statLabel">{{ t('agentTotalRecharged') }}</span>
        </div>
        <div class="statItem">
          <span class="statValue">{{ stats.consumed }}</span>
          <span class="statLabel">{{ t('agentTotalConsumed') }}</span>
        </div>
        <div class="statItem">
          <span class="statValue">{{ stats.tokens }}</span>
          <span class="statLabel">{{ t('agentTotalTokens') }}</span>
        </div>
        <div class="statItem">
          <span class="statValue">{{ stats.requests }}</span>
          <span class="statLabel">{{ t('agentRequests') }}</span>
        </div>
      </div>
    </section>

    <section class="panel platformPanel">
      <div class="sectionHead">
        <div>
          <h2>{{ t('agentPlatforms') }}</h2>
          <p>{{ t('agentPlatformsSub') }}</p>
        </div>
        <span class="sectionCount">{{ platforms.length }}</span>
      </div>
      <div class="platformList">
        <div v-for="p in platforms" :key="p.key" class="platformCard" :style="{ '--platform-color': p.color, '--platform-bg': p.bg }">
          <button type="button" class="platformMain" @click="openPlatformQr(p)">
            <span class="platformIcon" aria-hidden="true">{{ p.badge }}</span>
            <span class="platformInfo">
              <strong>{{ p.name }}</strong>
              <span>{{ t('agentConnect') }}</span>
            </span>
            <van-icon name="arrow" color="#AFAFAF" size="16" />
          </button>
          <button type="button" class="platformFoot" @click="openLog(p)">
            <van-icon name="description" size="14" />
            <span>{{ t('agentViewLog') }}</span>
          </button>
        </div>
      </div>
    </section>

    <section class="panel gatewayPanel">
      <div class="sectionHead"><h2>{{ t('agentGateway') }}</h2></div>
      <div class="gatewayGrid">
        <button type="button" class="gatewayCard" @click="openGateway('token')">
          <span class="gatewayIcon"><van-icon name="lock" size="20" /></span>
          <span>{{ t('agentGatewayToken') }}</span>
          <small>•••• {{ tokenLast4 }}</small>
        </button>
        <button type="button" class="gatewayCard" @click="openGateway('ip')">
          <span class="gatewayIcon"><van-icon name="desktop" size="20" /></span>
          <span>{{ t('agentGatewayIp') }}</span>
          <small>{{ gatewayIp }}</small>
        </button>
      </div>
    </section>

    <div class="footerTip">
      <van-icon name="info-o" size="16" />
      <span>{{ t('agentFooterTip') }}</span>
    </div>
  </div>

  <van-popup v-model:show="showQr" position="center" round :close-on-click-overlay="true" :overlay-style="overlayStyle">
    <div class="qrPopup" role="dialog" aria-modal="true" :aria-label="qrTitle">
      <div class="popupHead">
        <div>
          <h3>{{ qrTitle }}</h3>
          <p>{{ t('agentQrHint') }}</p>
        </div>
        <button type="button" class="popupClose" :aria-label="t('agentClose')" @click="showQr = false">
          <van-icon name="cross" size="20" />
        </button>
      </div>
      <div class="qrBox">
        <van-loading v-if="qrLoading" color="#ee4e73" />
        <img v-else-if="qrDataUrl" :src="qrDataUrl" :alt="qrTitle" />
        <div v-else class="qrError">
          <van-icon name="warning-o" size="28" />
          <span>{{ t('agentQrFailed') }}</span>
        </div>
      </div>
      <button v-if="qrError" type="button" class="outlineBtn qrRetry" @click="retryQr">{{ t('agentRetry') }}</button>
      <div v-else-if="qrDataUrl" class="demoQrTip">{{ t('agentQrReady') }}</div>
    </div>
  </van-popup>

  <van-popup v-model:show="showLog" position="center" round :close-on-click-overlay="true" :overlay-style="overlayStyle">
    <div class="logPopup" role="dialog" aria-modal="true" :aria-label="logTitle">
      <div class="popupHead">
        <h3>{{ logTitle }}</h3>
        <button type="button" class="popupClose" :aria-label="t('agentClose')" @click="showLog = false">
          <van-icon name="cross" size="20" />
        </button>
      </div>
      <div class="logTerminal">{{ logContent }}</div>
      <button type="button" class="outlineBtn" @click="copy(logContent)">{{ t('agentCopy') }}</button>
    </div>
  </van-popup>

  <van-popup v-model:show="showGateway" position="center" round :close-on-click-overlay="true" :overlay-style="overlayStyle">
    <div class="gatewayPopup" role="dialog" aria-modal="true" :aria-label="gatewayTitle">
      <div class="popupHead">
        <h3>{{ gatewayTitle }}</h3>
        <button type="button" class="popupClose" :aria-label="t('agentClose')" @click="showGateway = false">
          <van-icon name="cross" size="20" />
        </button>
      </div>
      <div class="gatewayValue">{{ gatewayValue }}</div>
      <button type="button" class="outlineBtn" @click="copy(gatewayCopyValue)">{{ t('agentCopy') }}</button>
    </div>
  </van-popup>

  <van-popup v-model:show="showRecharge" position="center" round :close-on-click-overlay="true" :overlay-style="overlayStyle">
    <div class="rechargePopup" role="dialog" aria-modal="true" :aria-label="t('agentRechargeTitle')">
      <div class="popupHead">
        <h3>{{ t('agentRechargeTitle') }}</h3>
        <button type="button" class="popupClose" :aria-label="t('agentClose')" @click="showRecharge = false">
          <van-icon name="cross" size="20" />
        </button>
      </div>
      <div class="formLabel">{{ t('agentPayMethod') }}</div>
      <div class="methodRow">
        <button type="button" :class="['methodBtn', { active: payMethod === 'wechat' }]" @click="payMethod = 'wechat'">{{ t('agentWechatPay') }}</button>
        <button type="button" :class="['methodBtn', { active: payMethod === 'alipay' }]" @click="payMethod = 'alipay'">{{ t('agentAlipay') }}</button>
      </div>
      <div class="formLabel">{{ t('agentRecharge') }}</div>
      <div class="amountGrid">
        <button v-for="a in amounts" :key="a" type="button" :class="['amountBtn', { active: !customAmount && selectedAmount === a }]"
          @click="selectedAmount = a; customAmount = ''">¥{{ a }}</button>
      </div>
      <van-field v-model="customAmount" type="number" inputmode="decimal" :maxlength="10"
        :placeholder="t('agentCustomAmount')" class="customAmount" />
      <button type="button" class="primaryBtn" :disabled="rechargeSubmitting" @click="submitRecharge">
        {{ rechargeSubmitting ? t('agentSubmitting') : t('agentSubmitRecharge') }}
      </button>
    </div>
  </van-popup>

  <van-popup v-model:show="showRechargeQr" position="center" round :close-on-click-overlay="true" :overlay-style="overlayStyle">
    <div class="qrPopup" role="dialog" aria-modal="true" :aria-label="t('agentRechargeTitle')">
      <div class="popupHead">
        <h3>{{ t('agentRechargeTitle') }} ¥{{ rechargeAmount }}</h3>
        <button type="button" class="popupClose" :aria-label="t('agentClose')" @click="showRechargeQr = false">
          <van-icon name="cross" size="20" />
        </button>
      </div>
      <div class="qrBox">
        <van-loading v-if="rechargeQrLoading" color="#ee4e73" />
        <img v-else-if="rechargeQr" :src="rechargeQr" :alt="t('agentRechargeTitle')" />
        <div v-else class="qrError">
          <van-icon name="warning-o" size="28" />
          <span>{{ t('agentQrFailed') }}</span>
        </div>
      </div>
      <button v-if="rechargeQrError" type="button" class="outlineBtn qrRetry" @click="createRechargeQr">{{ t('agentRetry') }}</button>
      <div v-else-if="rechargeQr" class="demoQrTip">{{ t('agentQrReady') }}</div>
    </div>
  </van-popup>

  <van-popup v-model:show="showReferral" position="center" round :close-on-click-overlay="true" :overlay-style="overlayStyle">
    <div class="rechargePopup" role="dialog" aria-modal="true" :aria-label="t('agentBindReferral')">
      <div class="popupHead">
        <h3>{{ t('agentBindReferral') }}</h3>
        <button type="button" class="popupClose" :aria-label="t('agentClose')" @click="showReferral = false">
          <van-icon name="cross" size="20" />
        </button>
      </div>
      <van-field v-model="referralInput" :maxlength="24" :placeholder="t('agentReferralPlaceholder')" class="customAmount" />
      <button type="button" class="primaryBtn" @click="confirmReferral">{{ t('agentConfirm') }}</button>
    </div>
  </van-popup>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import QRCode from 'qrcode'
import { showToast } from 'vant'
import { useDeviceStore } from '@/stores/device'
import { copyText } from '@/utils/clipboard'
import { api, errText } from '@/api'
import type { AgentAccount, AgentInfo } from '@/api/types'

defineOptions({ name: 'AgentView' })

const { t } = useI18n()
const router = useRouter()
const deviceStore = useDeviceStore()
const overlayStyle = { background: 'rgba(0,0,0,.72)' }

/** Map the server's 429 quota message to a localized, human-readable toast. */
function agentErr(e: unknown): string {
  const msg = errText(e)
  return /too many requests|retry in \d+s/i.test(msg) ? t('agentRateLimited') : msg
}

// ---------- backend state ----------
// True only when our server has the agent backend configured AND this device
// is bound+enabled. Until then the mock values below keep the UI usable.
const agentLive = ref(false)
const agentInfo = ref<AgentInfo | null>(null)

/** Identity required by every app agent API. */
function agentIdentity(): { mc: string; pubkey: string } | null {
  const d = deviceStore.device
  if (!d?.pubkey) return null
  return { mc: d.mc, pubkey: d.pubkey }
}

/** Call an allow-listed OpenClaw API through our server. Returns null on any
 * failure; the UI must show a placeholder/error rather than invent data. */
async function callAgent<T = unknown>(method: string, request?: unknown, reqType?: 'GET' | 'POST'): Promise<T | null> {
  const id = agentIdentity()
  if (!agentLive.value || !id) return null
  try {
    return await api.agentCall<T>({ ...id, api: method, request: request ?? null, req_type: reqType })
  } catch {
    return null
  }
}

onMounted(async () => {
  const id = agentIdentity()
  if (!id) return
  try {
    const info = await api.agentInfo(id)
    agentInfo.value = info
    agentLive.value = info.available === true
    if (agentLive.value) await loadLiveSummary()
  } catch {
    agentLive.value = false
  }
})

// ---------- display data (placeholders until real values arrive) ----------
const banners = computed(() => [
  { id: 'openclaw', title: t('agentHeroTitle'), desc: t('agentHeroDesc'), bg: 'linear-gradient(135deg,#3b2a63 0%,#71459a 48%,#ee4e73 100%)' },
  { id: 'social', title: t('agentSlide2Title'), desc: t('agentSlide2Desc'), bg: 'linear-gradient(135deg,#123f4a 0%,#137f83 55%,#37c6a0 100%)' },
  { id: 'market', title: t('agentSlide3Title'), desc: t('agentSlide3Desc'), bg: 'linear-gradient(135deg,#3a2b18 0%,#8a5a24 55%,#eea84e 100%)' },
])
const heroIndex = ref(0)
const balance = ref('—')
const apiKeyLast4 = ref('—')
// Balance, aggregates, usage and the API Key suffix come from our server's
// legacy payment proxy. Until that call succeeds, keep honest placeholders.
const accountLoaded = ref(false)
const stats = ref({ recharged: '—', consumed: '—', tokens: '—', requests: '—' })
const boundReferral = ref('')
const platforms = computed(() => [
  { key: 'wechat', name: t('agentWechat'), badge: '微', color: '#07c160', bg: 'rgba(7,193,96,.16)' },
  { key: 'qq', name: t('agentQq'), badge: 'Q', color: '#12b7f5', bg: 'rgba(18,183,245,.16)' },
  { key: 'feishu', name: t('agentFeishu'), badge: '飞', color: '#3370ff', bg: 'rgba(51,112,255,.16)' },
])
const gatewayToken = ref('')
const tokenLast4 = computed(() => gatewayToken.value ? gatewayToken.value.slice(-4) : '—')
const gatewayIp = ref('—')

/** Pull read-only values from the device. Missing values stay as placeholders. */
async function loadLiveSummary() {
  if (!agentLive.value) return
  const [bal, token, ip] = await Promise.all([
    callAgent<string>('GetApiKeyBalance'),
    callAgent<string>('GetOpenClawToken'),
    callAgent<string>('GetIPV4'),
  ])
  if (bal != null && String(bal).trim() !== '') {
    const amount = Number(bal)
    balance.value = Number.isFinite(amount) ? amount.toFixed(2) : '—'
  }
  if (token != null && String(token).trim() !== '') gatewayToken.value = String(token)
  if (ip != null && String(ip).trim() !== '') gatewayIp.value = String(ip)
  await loadAccount()
}

function money(v: number): string {
  return Number.isFinite(v) ? v.toFixed(2) : '—'
}

function count(v: number): string {
  return Number.isFinite(v) ? String(Math.round(v)) : '—'
}

/** Balance, recharge/consumption totals, token usage, referral code and the
 * API Key suffix all come from /app/agent/account. The full API Key is never
 * requested by the App any more — our server resolves it internally. */
async function loadAccount(): Promise<AgentAccount | null> {
  const id = agentIdentity()
  if (!agentLive.value || !id) return null
  try {
    const a = await api.agentAccount(id)
    accountLoaded.value = true
    balance.value = money(a.balance)
    stats.value = {
      recharged: money(a.total_recharged),
      consumed: money(a.total_consumed),
      tokens: count(a.total_tokens),
      requests: count(a.requests),
    }
    boundReferral.value = a.referral_code || ''
    if (a.api_key_last4) apiKeyLast4.value = a.api_key_last4
    return a
  } catch {
    accountLoaded.value = false
    return null
  }
}

/** Top banner text reflects the real backend state once agentInfo resolves. */
const previewText = computed(() => {
  if (agentLive.value) return t('agentLiveTip')
  const reason = agentInfo.value?.reason
  if (reason === 'not_configured') return t('agentReasonNotConfigured')
  if (reason === 'not_bound') return t('agentReasonNotBound')
  if (reason === 'disabled') return t('agentReasonDisabled')
  return t('agentFeatureDev')
})

function goBack() {
  if (window.history.length > 1) router.back()
  else router.replace({ name: 'home' })
}

// ---------- popups ----------
const showQr = ref(false)
const qrTitle = ref('')
const qrDataUrl = ref('')
const qrLoading = ref(false)
const qrError = ref(false)
const qrPayload = ref('')
const showLog = ref(false)
const logTitle = ref('')
const logContent = ref('')
const showGateway = ref(false)
const gatewayTitle = ref('')
const gatewayValue = ref('')
const gatewayCopyValue = ref('')
const showRecharge = ref(false)
const payMethod = ref<'wechat' | 'alipay'>('wechat')
const selectedAmount = ref(50)
const customAmount = ref('')
const rechargeSubmitting = ref(false)
const amounts = [10, 50, 100, 200, 500]
const showRechargeQr = ref(false)
const rechargeQr = ref('')
const rechargeQrLoading = ref(false)
const rechargeQrError = ref(false)
const rechargeAmount = ref(0)
const showReferral = ref(false)
const referralInput = ref('')

async function makeQr(text: string): Promise<string> {
  return QRCode.toDataURL(text, {
    width: 260,
    margin: 1,
    errorCorrectionLevel: 'M',
    color: { dark: '#242733', light: '#ffffff' },
  })
}

async function generatePlatformQr() {
  if (!qrPayload.value) return
  qrLoading.value = true
  qrError.value = false
  qrDataUrl.value = ''
  try {
    qrDataUrl.value = await makeQr(qrPayload.value)
  } catch {
    qrError.value = true
  } finally {
    qrLoading.value = false
  }
}

/** Map our platform key to the OpenClaw channel API name prefix. */
function channelPrefix(key: string): string {
  if (key === 'wechat') return 'ChannelWechat'
  if (key === 'qq') return 'ChannelQQ'
  return 'ChannelFeishu'
}

const qrPlatformKey = ref('')
const qrLoginStarted = ref(false)

function qrFromStatus(status: unknown): string {
  if (!status || typeof status !== 'object') return ''
  const qr = (status as { qrCode?: unknown }).qrCode
  return typeof qr === 'string' ? qr.trim() : ''
}

async function loadPlatformQr() {
  if (!agentLive.value || !qrPlatformKey.value) {
    qrError.value = true
    qrLoading.value = false
    return
  }
  qrLoading.value = true
  qrError.value = false
  qrDataUrl.value = ''
  qrPayload.value = ''
  const prefix = channelPrefix(qrPlatformKey.value)
  // Only Add starts/restarts a login. Retry must keep the existing task,
  // otherwise a slow WeChat CLI would be cancelled on every retry.
  if (!qrLoginStarted.value) {
    await callAgent(prefix + 'Add', null, 'POST')
    qrLoginStarted.value = true
  }

  // Status exposes the QR as soon as the platform CLI prints it. WeChat's
  // ilink helper is slower than QQ/Feishu, so poll instead of failing after
  // one fixed two-second delay.
  let url = ''
  for (let attempt = 0; attempt < 12 && !url; attempt++) {
    const status = await callAgent<unknown>(prefix + 'Status', null, 'POST')
    url = qrFromStatus(status)
    if (!url && attempt < 11) {
      await new Promise((resolve) => setTimeout(resolve, 1000))
    }
  }
  // Older device versions may not include qrCode in Status; Url remains the
  // compatible fallback and waits briefly on the device itself.
  if (!url) {
    const fallback = await callAgent<string>(prefix + 'Url', null, 'POST')
    if (fallback != null) url = String(fallback).trim()
  }
  if (!url) {
    qrError.value = true
    qrLoading.value = false
    return
  }
  qrPayload.value = url
  await generatePlatformQr()
}

async function openPlatformQr(p: { key: string }) {
  qrTitle.value = platforms.value.find((item) => item.key === p.key)?.name || p.key
  qrPlatformKey.value = p.key
  qrLoginStarted.value = false
  qrPayload.value = ''
  qrDataUrl.value = ''
  qrError.value = false
  showQr.value = true
  await loadPlatformQr()
}

function retryQr() {
  void loadPlatformQr()
}

async function openLog(p: { key: string; name: string }) {
  logTitle.value = `${p.name} ${t('agentLogTitle')}`
  logContent.value = agentLive.value ? t('agentLogLoading') : t('agentLogUnavailable')
  showLog.value = true
  if (!agentLive.value) return
  const tail = await callAgent<{ logs?: string[] } | string>(channelPrefix(p.key) + 'LogsTail', { tail: 100 }, 'POST')
  if (tail == null) {
    logContent.value = t('agentLogUnavailable')
  } else if (typeof tail === 'string') {
    logContent.value = tail
  } else if (Array.isArray(tail.logs)) {
    logContent.value = tail.logs.join('\n')
  } else {
    logContent.value = t('agentLogUnavailable')
  }
}

function openGateway(kind: 'token' | 'ip') {
  gatewayTitle.value = kind === 'token' ? t('agentGatewayToken') : t('agentGatewayIp')
  gatewayValue.value = kind === 'token' ? `•••• •••• •••• ${tokenLast4.value}` : gatewayIp.value
  gatewayCopyValue.value = kind === 'token' ? gatewayToken.value : gatewayIp.value
  showGateway.value = true
}

let lastRecharge: { method: 'wechat' | 'alipay'; amount: number } | null = null
let orderPollTimer: ReturnType<typeof setInterval> | null = null
let orderPollTicks = 0

function stopOrderPoll() {
  if (orderPollTimer !== null) {
    clearInterval(orderPollTimer)
    orderPollTimer = null
  }
}

/** Poll the order through our server; stop on paid/closed or after ~5 minutes. */
function startOrderPoll(orderId: string) {
  stopOrderPoll()
  orderPollTicks = 0
  orderPollTimer = setInterval(async () => {
    const id = agentIdentity()
    if (!id || orderPollTicks++ > 100) {
      stopOrderPoll()
      return
    }
    try {
      const res = await api.agentRechargeOrder({ ...id, order_id: orderId })
      if (res.status === 'paid') {
        stopOrderPoll()
        showRechargeQr.value = false
        showToast(t('agentRechargePaid'))
        await loadAccount()
      } else if (res.status === 'closed') {
        stopOrderPoll()
      }
    } catch {
      // a transient poll failure must not fake a result; keep polling
    }
  }, 3000)
}

function openRecharge() {
  if (!agentLive.value) {
    showToast(t('agentFeatureUnavailable'))
    return
  }
  payMethod.value = 'wechat'
  selectedAmount.value = 50
  customAmount.value = ''
  rechargeQr.value = ''
  rechargeQrError.value = false
  showRecharge.value = true
}

function rechargeAmountValue(): number | null {
  const raw = customAmount.value !== '' ? customAmount.value : String(selectedAmount.value)
  if (!/^\d+(\.\d{1,2})?$/.test(raw)) return null
  const amount = Number(raw)
  if (!Number.isFinite(amount) || amount <= 0 || amount > 10000) return null
  return amount
}

async function submitRecharge() {
  const amount = rechargeAmountValue()
  if (amount === null) {
    showToast(t('agentAmountInvalid'))
    return
  }
  const id = agentIdentity()
  if (!agentLive.value || !id) {
    showToast(t('agentFeatureUnavailable'))
    return
  }
  rechargeSubmitting.value = true
  try {
    const order = await api.agentRecharge({ ...id, method: payMethod.value, amount })
    lastRecharge = { method: payMethod.value, amount }
    rechargeAmount.value = Number.isFinite(order.amount) && order.amount > 0 ? order.amount : amount
    rechargeQr.value = order.qr_code
    rechargeQrError.value = false
    rechargeQrLoading.value = false
    showRecharge.value = false
    showRechargeQr.value = true
    startOrderPoll(order.order_id)
  } catch (e) {
    rechargeQr.value = ''
    rechargeQrError.value = true
    showToast(agentErr(e))
  } finally {
    rechargeSubmitting.value = false
  }
}

/** Retry recreates the order with the same method and amount. */
async function createRechargeQr() {
  const id = agentIdentity()
  if (!id || !agentLive.value || !lastRecharge) {
    rechargeQrError.value = true
    rechargeQrLoading.value = false
    return
  }
  rechargeQrLoading.value = true
  rechargeQrError.value = false
  try {
    const order = await api.agentRecharge({ ...id, ...lastRecharge })
    rechargeAmount.value = Number.isFinite(order.amount) && order.amount > 0 ? order.amount : lastRecharge.amount
    rechargeQr.value = order.qr_code
    startOrderPoll(order.order_id)
  } catch (e) {
    rechargeQr.value = ''
    rechargeQrError.value = true
    showToast(agentErr(e))
  } finally {
    rechargeQrLoading.value = false
  }
}

function openReferral() {
  if (!agentLive.value) {
    showToast(t('agentFeatureUnavailable'))
    return
  }
  if (boundReferral.value) {
    showToast(t('agentReferralAlreadyBound'))
    return
  }
  referralInput.value = ''
  showReferral.value = true
}

async function confirmReferral() {
  const code = referralInput.value.trim()
  if (!code) {
    showToast(t('agentReferralRequired'))
    return
  }
  const id = agentIdentity()
  if (!agentLive.value || !id) {
    showToast(t('agentFeatureUnavailable'))
    return
  }
  try {
    const res = await api.agentReferral({ ...id, code })
    boundReferral.value = res.code || code
    if (Number.isFinite(res.balance)) balance.value = res.balance.toFixed(2)
    showReferral.value = false
    showToast(t('agentReferralSuccess'))
    await loadAccount()
  } catch (e) {
    showToast(agentErr(e))
  }
}

onUnmounted(stopOrderPoll)

async function copy(text: string) {
  if (!text) return
  try {
    await copyText(text)
    showToast(t('agentCopied'))
  } catch {
    showToast(t('copyFail'))
  }
}
</script>

<style scoped>
.agentTop {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: calc(46px + env(safe-area-inset-top));
  padding: env(safe-area-inset-top) 12px 0;
  background: rgba(27, 29, 38, .96);
  backdrop-filter: blur(12px);
}
.leftIcon {
  width: 52px;
  height: 42px;
  display: grid;
  place-items: start center;
  padding: 0;
  border: 0;
  background: transparent;
  color: #fff;
  cursor: pointer;
}
.leftIcon svg { transform: rotate(180deg); }
.title_text {
  max-width: 52%;
  overflow: hidden;
  color: #f2f2f5;
  text-align: center;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 18px;
  font-weight: 700;
  line-height: 22px;
}
.rightText {
  width: 72px;
  overflow: hidden;
  color: #b6b8c3;
  text-align: right;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 12px;
}
.agentPage {
  min-height: calc(100vh - 46px - env(safe-area-inset-top));
  padding: 14px 14px calc(28px + env(safe-area-inset-bottom));
  background: #1b1d26;
  color: #fff;
}
.previewTip {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
  padding: 9px 10px;
  border: 1px solid rgba(238, 78, 115, .28);
  border-radius: 9px;
  background: rgba(238, 78, 115, .09);
  color: #f19aaf;
  font-size: 11px;
  line-height: 1.4;
}
.previewTip.liveTip {
  border-color: rgba(55, 198, 160, .35);
  background: rgba(55, 198, 160, .1);
  color: #6fe0bd;
}
.heroSwipe {
  height: 162px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 30px rgba(0, 0, 0, .24);
}
.heroSlide {
  position: relative;
  height: 100%;
  padding: 20px;
  overflow: hidden;
}
.heroGlow { position: absolute; border-radius: 50%; filter: blur(2px); opacity: .3; }
.heroGlow1 { width: 140px; height: 140px; right: -30px; top: -55px; background: #fff; }
.heroGlow2 { width: 90px; height: 90px; right: 70px; bottom: -60px; background: #ffd1df; }
.heroContent { position: relative; z-index: 2; max-width: calc(100% - 74px); }
.heroBadge {
  display: inline-block;
  padding: 3px 8px;
  border: 1px solid rgba(255, 255, 255, .35);
  border-radius: 20px;
  background: rgba(255, 255, 255, .12);
  font-size: 10px;
  letter-spacing: .5px;
}
.heroContent h1 { margin: 10px 0 5px; font-size: 20px; line-height: 1.25; }
.heroContent p {
  display: -webkit-box;
  margin: 0;
  overflow: hidden;
  color: rgba(255, 255, 255, .86);
  font-size: 11px;
  line-height: 1.5;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
.heroDots { display: flex; gap: 5px; margin-top: 14px; }
.heroDots span { width: 5px; height: 5px; border-radius: 50%; background: rgba(255, 255, 255, .42); transition: width .2s; }
.heroDots span.active { width: 16px; border-radius: 4px; background: #fff; }
.heroOrb {
  position: absolute;
  right: 18px;
  top: 46px;
  width: 60px;
  height: 60px;
  display: grid;
  place-items: center;
  border: 1px solid rgba(255, 255, 255, .4);
  border-radius: 19px;
  background: rgba(255, 255, 255, .14);
  box-shadow: inset 0 0 24px rgba(255, 255, 255, .12), 0 10px 30px rgba(0, 0, 0, .16);
  transform: rotate(-8deg);
  backdrop-filter: blur(6px);
}
.heroOrb span { font-size: 21px; font-weight: 700; transform: rotate(8deg); }
.panel {
  margin-top: 14px;
  padding: 16px;
  border: 1px solid rgba(255, 255, 255, .06);
  border-radius: 15px;
  background: var(--fb-card, #242733);
  box-shadow: 0 8px 20px rgba(0, 0, 0, .12);
}
.apiRow { display: flex; flex-wrap: wrap; align-items: center; gap: 7px 8px; min-height: 32px; font-size: 11px; }
.apiLabel { color: #b0b3c0; }
.apiValue { color: #e0e2e9; font-family: monospace; }
.referralBtn {
  min-height: 32px;
  margin-left: auto;
  padding: 5px 0 5px 10px;
  border: 0;
  background: transparent;
  color: #ff8ea9;
  font-size: 11px;
  cursor: pointer;
}
.balanceDivider { height: 1px; margin: 12px 0 14px; background: rgba(255, 255, 255, .07); }
.balanceMain { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
.balanceLabel { color: #b0b3c0; font-size: 12px; }
.balanceValue { margin-top: 4px; font-size: 30px; font-weight: 700; letter-spacing: -.5px; }
.balanceValue span { margin-right: 3px; font-size: 17px; font-weight: 500; color: #d3d5dd; }
.rechargeBtn {
  flex-shrink: 0;
  min-height: 40px;
  padding: 9px 20px;
  border: 0;
  border-radius: 20px;
  background: linear-gradient(135deg, #f45f86, #ee4e73);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 6px 16px rgba(238, 78, 115, .28);
}
.usageHead { display: flex; align-items: center; justify-content: space-between; margin: 22px 0 14px; color: #d3d5dd; font-size: 12px; }
.usagePreview { padding: 2px 7px; border-radius: 10px; background: rgba(255, 255, 255, .06); color: #aeb1bf; font-size: 10px; }
.statsGrid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 10px 8px; }
.statItem { display: flex; min-width: 0; flex-direction: column; gap: 5px; }
.statValue { overflow: hidden; font-size: 13px; font-weight: 600; color: #fff; text-overflow: ellipsis; white-space: nowrap; }
.statLabel { color: #a7aab7; font-size: 10px; line-height: 1.35; }
.sectionHead { display: flex; align-items: center; justify-content: space-between; gap: 10px; margin-bottom: 14px; }
.sectionHead h2 { margin: 0; font-size: 15px; }
.sectionHead p { margin: 4px 0 0; color: #a7aab7; font-size: 11px; }
.sectionCount { display: grid; flex-shrink: 0; place-items: center; width: 24px; height: 24px; border-radius: 8px; background: rgba(238, 78, 115, .12); color: #ff8ea9; font-size: 11px; }
.platformList { display: flex; flex-direction: column; gap: 10px; }
.platformCard { overflow: hidden; border: 1px solid rgba(255, 255, 255, .07); border-radius: 12px; background: #20222d; }
.platformMain {
  width: 100%;
  min-height: 66px;
  display: flex;
  align-items: center;
  padding: 12px 13px;
  border: 0;
  background: transparent;
  color: inherit;
  text-align: left;
  cursor: pointer;
}
.platformMain:active { background: rgba(255, 255, 255, .03); }
.platformIcon {
  width: 40px;
  height: 40px;
  display: grid;
  flex-shrink: 0;
  place-items: center;
  margin-right: 12px;
  border-radius: 12px;
  background: var(--platform-bg);
  color: var(--platform-color);
  font-size: 18px;
  font-weight: 700;
}
.platformInfo { display: flex; flex: 1; min-width: 0; flex-direction: column; gap: 3px; }
.platformInfo strong { font-size: 13px; }
.platformInfo span { color: #a7aab7; font-size: 11px; }
.platformFoot {
  width: 100%;
  min-height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px;
  border: 0;
  border-top: 1px solid rgba(255, 255, 255, .06);
  background: transparent;
  color: #b6b8c3;
  font-size: 11px;
  cursor: pointer;
}
.platformFoot:active { background: rgba(255, 255, 255, .03); }
.gatewayGrid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px; }
.gatewayCard {
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 7px;
  padding: 13px;
  border: 1px solid rgba(255, 255, 255, .07);
  border-radius: 12px;
  background: #20222d;
  color: inherit;
  text-align: left;
  cursor: pointer;
}
.gatewayCard:active { border-color: rgba(238, 78, 115, .4); }
.gatewayIcon { color: #ff8ea9; }
.gatewayCard > span:not(.gatewayIcon) { font-size: 12px; color: #d3d5dd; }
.gatewayCard small { max-width: 100%; overflow: hidden; color: #a7aab7; text-overflow: ellipsis; white-space: nowrap; font-family: monospace; font-size: 11px; }
.footerTip { display: flex; align-items: flex-start; gap: 7px; margin: 18px 5px 0; color: #a0a3b1; font-size: 11px; line-height: 1.6; }
.footerTip .van-icon { flex-shrink: 0; margin-top: 1px; }
.qrPopup, .logPopup, .gatewayPopup, .rechargePopup {
  width: min(320px, calc(100vw - 40px));
  max-height: calc(100vh - 48px);
  padding: 18px;
  overflow-y: auto;
  border-radius: 16px;
  background: #2b2830;
  color: #fff;
}
.popupHead { display: flex; align-items: flex-start; justify-content: space-between; gap: 12px; }
.popupHead h3 { margin: 0; font-size: 16px; line-height: 1.4; }
.popupHead p { margin: 5px 0 0; color: #bbb6c1; font-size: 11px; line-height: 1.5; }
.popupClose {
  width: 36px;
  height: 36px;
  display: grid;
  flex-shrink: 0;
  place-items: center;
  margin: -8px -8px 0 0;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: transparent;
  color: #ddd9e1;
  cursor: pointer;
}
.popupClose:active { background: rgba(255, 255, 255, .08); }
.qrBox {
  width: min(240px, 100%);
  aspect-ratio: 1;
  display: grid;
  place-items: center;
  margin: 16px auto 10px;
  overflow: hidden;
  border-radius: 12px;
  background: #fff;
}
.qrBox img { width: 100%; height: 100%; }
.qrError { display: flex; flex-direction: column; align-items: center; gap: 10px; padding: 20px; color: #77717e; text-align: center; font-size: 12px; }
.qrRetry { margin-bottom: 10px; }
.demoQrTip { color: #b3adba; text-align: center; font-size: 11px; }
.logTerminal {
  height: 220px;
  margin: 16px 0;
  padding: 12px;
  overflow: auto;
  border: 1px solid rgba(255, 255, 255, .08);
  border-radius: 10px;
  background: #171921;
  color: #9be8b1;
  font: 11px/1.8 monospace;
  white-space: pre-wrap;
}
.outlineBtn, .primaryBtn {
  width: 100%;
  min-height: 42px;
  padding: 10px;
  border-radius: 10px;
  font-size: 13px;
  cursor: pointer;
}
.outlineBtn { border: 1px solid rgba(255, 255, 255, .2); background: transparent; color: #fff; }
.primaryBtn { border: 0; background: #ee4e73; color: #fff; font-weight: 600; }
.primaryBtn:disabled { opacity: .55; cursor: not-allowed; }
.gatewayValue { margin: 18px 0; padding: 14px 10px; border-radius: 10px; background: #1f2029; color: #e6e3ea; font: 12px/1.6 monospace; word-break: break-all; text-align: center; }
.formLabel { margin: 16px 0 9px; color: #d8d4dc; font-size: 12px; }
.methodRow { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
.methodBtn, .amountBtn { min-height: 42px; border: 1px solid rgba(255, 255, 255, .14); border-radius: 9px; background: #24222b; color: #ddd9e1; font-size: 12px; cursor: pointer; }
.methodBtn { padding: 10px; }
.methodBtn.active, .amountBtn.active { border-color: #ee4e73; background: rgba(238, 78, 115, .14); color: #ff9db3; }
.amountGrid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 9px; }
.amountBtn { padding: 11px 4px; }
.customAmount { margin: 12px 0 16px; padding: 10px 12px; border-radius: 9px; background: #24222b; }
button:focus-visible { outline: 2px solid #ff8ea9; outline-offset: 2px; }
@media (max-width: 360px) {
  .agentPage { padding-right: 12px; padding-left: 12px; }
  .panel { padding: 14px; }
  .statsGrid { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px 10px; }
  .heroSlide { padding: 17px; }
  .heroContent { max-width: calc(100% - 62px); }
  .heroContent h1 { font-size: 18px; }
  .heroOrb { right: 14px; width: 52px; height: 52px; border-radius: 17px; }
  .apiRow { font-size: 10px; }
  .referralBtn { font-size: 10px; }
}
@media (prefers-reduced-motion: reduce) {
  .heroDots span { transition: none; }
}
</style>
