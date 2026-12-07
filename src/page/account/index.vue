<template>
  <!-- 顶部(复刻旧 App TopTitle mode4:返回箭头 + 居中标题 + 右侧文字) -->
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
    <span class="title_text">{{ navTitle }}</span>
    <div class="rightLatticeText" @click="$router.push({ name: 'devicesetup', query: { mc: deviceStore.device?.mc } })">
      {{ deviceStore.device?.mc || '' }}
    </div>
  </header>

  <van-pull-refresh v-model="refreshing" @refresh="loadAll" class="account__scroll">
    <div class="assetsBox">
      <!-- 付款状态横幅:已激活(绿色) / 检测到转账待确认(蓝色) / 待付款(橙色)。
           付款确认后(asset_visible)横幅整体隐藏。 -->
      <div class="account__banners">
        <div v-if="info && info.asset_visible" class="account__ok-banner">
          <van-icon name="checked" class="account__ok-icon" />
          <div class="account__pay-body">
            <strong>{{ t('activated') }}</strong>
            <p>{{ t('activatedTip') }}</p>
          </div>
        </div>
        <div v-else-if="info && (info.pending_sats ?? 0) > 0" class="account__pay-banner account__pending-banner" @click="goReceive">
          <div class="account__pay-icon">
            <van-loading type="spinner" size="18" color="#3b9dff" />
          </div>
          <div class="account__pay-body">
            <strong>{{ t('pendingBannerTitle') }}</strong>
            <p>{{ t('pendingBannerTip', { c: pendingConfirms, n: minConfirms }) }}</p>
          </div>
          <van-icon name="arrow" class="account__pay-arrow" />
        </div>
        <div v-else-if="info && !info.paid" class="account__pay-banner" @click="goReceive">
          <div class="account__pay-icon">
            <van-icon name="warning-o" />
          </div>
          <div class="account__pay-body">
            <strong>{{ t('unpaid') }}</strong>
            <p>{{ t('payPrompt') }}</p>
          </div>
          <van-icon name="arrow" class="account__pay-arrow" />
        </div>
      </div>

      <!-- 资产列表(复刻旧 App nodeDetails.assetsList.assetsAlone) -->
      <div class="assetsList">
        <div class="assetsAlone" v-for="a in assetRows" :key="a.name" @click="onAsset(a)">
          <div class="assetsAlone_left">
            <div class="iconBox">
              <span class="iconCircle" :style="{ background: a.bg }">{{ a.badge }}</span>
            </div>
            <div class="name">{{ a.name }}</div>
          </div>
          <div class="assetsAlone_right">
            <div class="numText">{{ a.amount.toLocaleString(undefined, { maximumFractionDigits: a.decimals }) }}</div>
            <div class="valueText">${{ a.price.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 }) }}</div>
          </div>
        </div>
      </div>

      <!-- 推送统计:仅保留今日推送次数与今日推送数量 -->
      <div class="account__today">
        <div class="today-item">
          <span class="today-item__label">{{ t('todayPushCount') }}</span>
          <span class="today-item__value num">{{ info?.daily_count ?? 0 }}<em>/{{ info?.daily_limit ?? '-' }} {{ t('pushUnit') }}</em></span>
        </div>
        <div class="today-item">
          <span class="today-item__label">{{ t('todayPushAmount') }}</span>
          <span class="today-item__value num">+{{ todayAmount.toLocaleString(undefined, { maximumFractionDigits: 2 }) }} LNT</span>
        </div>
      </div>

      <!-- 智能体入口(UI 预览,后端未接入) -->
      <div class="account__agent" @click="router.push({ name: 'agent' })">
        <div class="account__agent-icon">AI</div>
        <div class="account__agent-body">
          <strong>{{ t('agentTitle') }} <span class="account__agent-badge">{{ t('agentBadge') }}</span></strong>
          <small>{{ t('agentHeroDesc') }}</small>
        </div>
        <van-icon name="arrow" color="#AFAFAF" size="16" />
      </div>
    </div>
  </van-pull-refresh>
</template>

<script setup lang="ts">
import { computed, onActivated, onDeactivated, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { api, errText } from '@/api'
import type { AppDeviceInfo, PushRecord } from '@/api/types'
import { useDeviceStore } from '@/stores/device'
import { dateKey } from '@/utils/device'

defineOptions({ name: 'AccountView' })

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const deviceStore = useDeviceStore()

const info = ref<AppDeviceInfo | null>(null)
const pushes = ref<PushRecord[]>([])
const loading = ref(false)
const refreshing = ref(false)
let timer: number | undefined

const navTitle = computed(() => {
  const d = deviceStore.device
  return d ? `${d.name || d.mc}/${d.mc}` : ''
})

// 激活阶段:付款确认后需经过模拟区块才逐步显示余额
// (未到账/未确认时 BTC、LNT 都显示 0;BTC 只是装饰,推送只针对 LNT)
const BTC_DECO_SATS = 9056
const btcVisible = computed(() => info.value?.btc_visible ?? false)
const assetVisible = computed(() => info.value?.asset_visible ?? false)

// 待确认进度:服务端已扫到交易但未达确认数时展示
const pendingConfirms = computed(() => info.value?.pending_confirmations ?? 0)
const minConfirms = computed(() => info.value?.min_confirmations ?? 3)

const assetRows = computed(() => {
  const lnt = assetVisible.value ? (info.value?.balance_display ?? 0) : 0
  // BTC 为装饰余额:直接显示 sats 数量(9056),与资产详情页外层一致
  const btc = btcVisible.value ? BTC_DECO_SATS : 0
  return [
    { name: t('btcSats'), badge: '₿', bg: '#f7931a', amount: btc, price: (btc / 1e8) * 97000, decimals: 2 },
    { name: 'LNT', badge: 'L', bg: '#008ee5', amount: lnt, price: lnt * 0.12, decimals: 2 },
  ]
})

// 今日推送数量:汇总今天的推送记录
const todayAmount = computed(() => {
  const today = dateKey(new Date().toISOString())
  return pushes.value
    .filter((p) => dateKey(p.created_at) === today)
    .reduce((s, p) => s + p.amount_sats / 1_000_000, 0)
})

// 资产行点击:进入对应资产详情页
function onAsset(a: { name: string }) {
  const which = a.name === 'LNT' ? 'lnt' : 'btc'
  router.push({ name: 'asset', query: { asset: which } })
}

function goReceive() {
  // 待付款/确认中 → 设备的链上 BTC 充值地址页(固定 btc_addr + 二维码),
  // 不是闪电发票页;发票在 BTC 页内的「立即付款」入口生成。
  router.push({ name: 'btc' })
}

async function loadAll() {
  if (!deviceStore.device) return
  loading.value = true
  try {
    const req = {
      mc: deviceStore.device.mc,
      pubkey: deviceStore.device.pubkey || undefined,
    }
    const [i, p] = await Promise.all([
      api.deviceInfo(req),
      api.devicePushes(req).catch(() => ({ pushes: [] as PushRecord[] })),
    ])
    info.value = i
    pushes.value = p.pushes || []
    // 盒子改编码后(服务端按 pubkey 识别同一设备)自动更新本地绑定的编码,
    // 用户无需重新绑定。
    const cur = deviceStore.device
    if (i.mc && cur && i.mc !== cur.mc) {
      deviceStore.bind({ ...cur, mc: i.mc, pubkey: i.pubkey || cur.pubkey })
    }
  } catch (e) {
    if (!info.value) console.warn(errText(e))
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

// 从列表页带着 ?mc=xxx 进入时,切换到对应设备
watch(
  () => route.query.mc,
  (mc) => {
    if (typeof mc === 'string' && mc && mc !== deviceStore.activeMc) {
      deviceStore.setActive(mc)
      info.value = null
      pushes.value = []
      loadAll()
    }
  },
  { immediate: true },
)

onMounted(() => {
  loadAll()
  timer = window.setInterval(loadAll, 15000)
})
onActivated(() => {
  loadAll()
  if (!timer) timer = window.setInterval(loadAll, 15000)
})
onDeactivated(() => {
  if (timer) window.clearInterval(timer)
  timer = undefined
})
</script>

<style scoped>
/* ===== TopTitle mode4(复刻旧 App) ===== */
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
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.rightLatticeText {
  width: 80px;
  text-align: right;
  color: #e2e2e2;
  font-size: 14px;
  line-height: 15px;
  letter-spacing: -0.408px;
  margin-right: 10px;
  cursor: pointer;
}

/* ===== assetsBox(复刻旧 App nodeDetails) ===== */
.account__scroll {
  min-height: calc(100vh - 42px);
  padding-bottom: calc(24px + env(safe-area-inset-bottom));
}
.assetsBox {
  width: 362px;
  max-width: calc(100vw - 28px);
  margin: 18px auto 0;
}

/* 状态横幅 */
.account__banners {
  padding: 0 0 14px;
}
.account__pay-banner {
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(245, 158, 11, 0.1);
  border: 1px solid rgba(245, 158, 11, 0.3);
  border-radius: 8px;
  padding: 12px 14px;
  cursor: pointer;
}
.account__pay-icon {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  background: rgba(245, 158, 11, 0.12);
  color: #f5a623;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}
.account__pay-body {
  flex: 1;
  min-width: 0;
}
.account__pay-body strong {
  font-size: 14px;
  color: #fff;
}
.account__pay-body p {
  margin: 3px 0 0;
  font-size: 12px;
  color: #787878;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.account__pay-arrow {
  color: #787878;
}
.account__pending-banner {
  background: rgba(59, 157, 255, 0.1);
  border-color: rgba(59, 157, 255, 0.3);
}
.account__pending-banner .account__pay-icon {
  background: rgba(59, 157, 255, 0.12);
}
.account__ok-banner {
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(34, 197, 94, 0.1);
  border: 1px solid rgba(34, 197, 94, 0.3);
  border-radius: 8px;
  padding: 12px 14px;
}
.account__ok-icon {
  font-size: 20px;
  color: #22c55e;
  flex-shrink: 0;
}

/* 资产列表(旧 App assetsAlone 精确规格) */
.assetsList {
  display: flex;
  flex-direction: column;
  margin-top: 0;
}
.assetsAlone {
  height: 59px;
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  border-radius: 8px;
  background: #242733;
  justify-content: space-between;
  cursor: pointer;
}
.assetsAlone:active {
  transform: scale(0.99);
}
.assetsAlone_left {
  display: flex;
  align-items: center;
  margin-left: 7px;
}
.iconBox {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.iconCircle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}
.name {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  margin-left: 13px;
}
.assetsAlone_right {
  display: flex;
  margin-right: 9px;
  justify-content: flex-end;
  flex-direction: column;
}
.numText {
  color: #e0e0e0;
  text-align: right;
  font-size: 14px;
  font-weight: 600;
}
.valueText {
  text-align: right;
  font-size: 10px;
  font-weight: 400;
  color: #787878;
}

/* 今日推送统计 */
.account__today {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-top: 4px;
}
.today-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  background: #242733;
  border-radius: 8px;
  padding: 12px 14px;
}
.today-item__label {
  font-size: 12px;
  color: #787878;
}
.today-item__value {
  font-size: 16px;
  font-weight: 700;
  color: #008ee5;
}
.today-item__value em {
  font-style: normal;
  font-size: 12px;
  font-weight: 400;
  color: #787878;
}

/* 智能体入口 */
.account__agent {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  padding: 14px;
  border: 1px solid rgba(238, 78, 115, .22);
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(238, 78, 115, .16), rgba(113, 69, 154, .16));
  cursor: pointer;
}
.account__agent-icon {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  flex-shrink: 0;
  border-radius: 13px;
  background: linear-gradient(135deg, #71459a, #ee4e73);
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  box-shadow: 0 6px 16px rgba(238, 78, 115, .22);
}
.account__agent-body {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}
.account__agent-body strong {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 14px;
}
.account__agent-body small {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #9fa3b2;
  font-size: 10px;
}
.account__agent-badge {
  padding: 2px 5px;
  border-radius: 4px;
  background: rgba(238, 78, 115, .18);
  color: #f19aaf;
  font-size: 8px;
  font-weight: 400;
}
</style>
