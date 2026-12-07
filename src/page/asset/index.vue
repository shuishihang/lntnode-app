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
    <span class="title_text">{{ t('detailTitle') }}</span>
    <div class="rightLattice"></div>
  </header>

  <div class="property">
    <!-- 资产卡(仿旧 App amountBox) -->
    <div class="amountBox">
      <div class="amount1">
        <div class="amount1_left">
          <div class="iconBox">
            <img :src="which === 'btc' ? btcIcon : lntIcon" alt="" />
          </div>
          <span>{{ which === 'btc' ? t('btcSats') : 'LNT' }}</span>
        </div>
        <div class="amount1_right">
          <div class="amount1_value num">{{ amountValue }}</div>
          <div class="amount1_price">${{ priceValue.toFixed(2) }}</div>
        </div>
        <div class="details_top_right" @click="onDetails" v-if="which !== 'btc'">
          <span>{{ t('detailBtn') }}</span>
          <img src="@/static/home/details.svg" alt="" />
        </div>
      </div>
    </div>

    <!-- 总余额详情(仿旧 App priceList 折叠表格) -->
    <div class="priceList">
      <div class="collapse">
        <div class="collapse__title" @click="tableOpen = !tableOpen">
          <span>{{ t('balDetail') }}</span>
          <svg viewBox="0 0 1024 1024" width="12" height="12" fill="#fff"
            :style="{ transform: tableOpen ? 'rotate(180deg)' : 'none', transition: 'transform .2s' }">
            <path d="M474.4 737.6c10.6 10.6 27.8 10.6 38.4 0l352-352c10.6-10.6 10.6-27.8 0-38.4l-21.8-21.8c-10.6-10.6-27.8-10.6-38.4 0L512 617.9 219.4 325.4c-10.6-10.6-27.8-10.6-38.4 0l-21.8 21.8c-10.6 10.6-10.6 27.8 0 38.4l315.2 352z" />
          </svg>
        </div>
        <div class="collapse__content" v-show="tableOpen">
          <div class="table">
            <div class="bg-w">
              <div class="th">{{ t('balHead') }}</div>
              <div class="th">{{ t('localBal') }}</div>
              <div class="th">{{ t('remoteBal') }}</div>
            </div>
            <div class="bg-g" v-if="which !== 'btc'">
              <div class="td">LNT</div>
              <div class="td">{{ fmt(lntLocal) }}</div>
              <div class="td">{{ fmt(lntRemote) }}</div>
            </div>
            <div class="bg-g">
              <div class="td">sats</div>
              <div class="td">
                {{ which === 'btc'
                  ? (btcVisible ? BTC_SATS_LOCAL : 0)
                  : (assetVisible ? LNT_SATS_LOCAL : 0) }}
              </div>
              <div class="td">
                {{ which === 'btc'
                  ? (btcVisible ? BTC_SATS_REMOTE : 0)
                  : (assetVisible ? LNT_SATS_REMOTE : 0) }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 记录区(仿旧 App recordBox):BTC 暂不显示记录 -->
    <div class="recordBox" v-if="which !== 'btc'">
      <div class="recordBox_top">
        <div class="timeBox">
          <div class="creation_date_start">
            <span class="demonstration">{{ t('dateQuery') }}</span>
            <div class="dateBtn" @click="openDatePop">
              <span :class="selectedDate ? 'dateBtn__val' : 'dateBtn__ph'">{{ selectedDate || t('datePick') }}</span>
              <van-icon v-if="!selectedDate" name="arrow-down" class="dateBtn__icon" />
              <van-icon v-else name="clear" class="dateBtn__icon dateBtn__clear" @click.stop="clearDate" />
            </div>
          </div>
          <div class="creation_date_start">
            <span class="demonstrationText">{{ t('todayTotal') }}{{ tab === 'in' ? t('income') : t('outcome') }}：{{ fmt(statAmount) }} LNT</span>
            <span class="demonstrationText">{{ t('freqLabel') }}：{{ statCount }} {{ t('freqUnit') }}</span>
          </div>
        </div>
        <div class="menuList">
          <div :class="tab === 'in' ? 'Selected' : 'mentText'" @click="tab = 'in'">
            <span>{{ t('inTab') }}</span>
          </div>
          <div :class="tab === 'out' ? 'Selected' : 'mentText'" @click="tab = 'out'">
            <span>{{ t('outTab') }}</span>
          </div>
        </div>
      </div>

      <div class="recordList">
        <template v-if="tab === 'in'">
          <div class="recordAlone" v-for="r in displayedPushes" :key="r.id">
            <div class="recordAlone_left">
              <div class="assetsId">{{ showKey(r.pubkey || deviceStore.device?.pubkey || '') }}</div>
              <div class="timeText">{{ formatTime(r.created_at) }}</div>
            </div>
            <div class="recordAlone_right">
              <div class="copyIcon" v-if="r.pubkey || deviceStore.device?.pubkey" @click="bantCopy(r.pubkey || deviceStore.device?.pubkey || '')">
                <img src="@/static/home/copy.svg" alt="" />
              </div>
              <div class="satsNum">{{ fmt(r.amount_sats / 1_000_000) }}LNT</div>
            </div>
          </div>
          <div v-if="!displayedPushes.length && !loading" class="recordList__none">{{ t('noRecord') }}</div>
        </template>
        <template v-else>
          <div class="recordAlone" v-for="r in displayedPushes" :key="r.id">
            <div class="recordAlone_left">
              <div class="assetsId">{{ showKey(r.pubkey || deviceStore.device?.pubkey || '') }}</div>
              <div class="timeText">{{ formatTime(r.created_at) }}</div>
            </div>
            <div class="recordAlone_right">
              <div class="copyIcon" v-if="r.pubkey || deviceStore.device?.pubkey" @click="bantCopy(r.pubkey || deviceStore.device?.pubkey || '')">
                <img src="@/static/home/copy.svg" alt="" />
              </div>
              <div class="satsNum satsNum--out">-{{ fmt(Math.abs(r.amount_sats) / 1_000_000) }}LNT</div>
            </div>
          </div>
          <div v-if="!displayedPushes.length && !loading" class="recordList__none">{{ t('noRecord') }}</div>
        </template>
      </div>
    </div>

    <!-- 日期选择弹层(仿旧 App el-date-picker:白底日历网格,点选某一天) -->
    <van-popup v-model:show="showDatePop" position="bottom" round>
      <div class="calPanel">
        <div class="calPanel__head">
          <span class="calPanel__nav calPanel__nav--prev" @click="calPrevMonth">‹</span>
          <span class="calPanel__title">{{ calYear }} 年 {{ calMonth + 1 }} 月</span>
          <span class="calPanel__nav calPanel__nav--next" @click="calNextMonth">›</span>
        </div>
        <div class="calPanel__week">
          <span v-for="w in ['日','一','二','三','四','五','六']" :key="w">{{ w }}</span>
        </div>
        <div class="calPanel__grid">
          <template v-for="(d, i) in calDays" :key="i">
            <span v-if="!d" class="calPanel__cell calPanel__cell--empty"></span>
            <span
              v-else
              class="calPanel__cell"
              :class="{
                'is-sel': d === tempDate,
                'is-today': d === todayKey,
                'is-disabled': d > todayKey,
              }"
              @click="onCalPick(d)"
            >{{ Number(d.slice(-2)) }}</span>
          </template>
        </div>
        <div class="calPanel__foot">
          <span class="calPanel__clear" @click="clearDate">{{ t('dateClear') }}</span>
          <span class="calPanel__ok" @click="onDateConfirm">{{ t('dateOk') }}</span>
        </div>
      </div>
    </van-popup>

    <!-- 底部操作(仿旧 App buttonBox:转账/地址管理) -->
    <div class="buttonBox">
      <div class="transfer" @click="$router.push({ name: 'send', query: { asset: which } })">
        <img src="@/static/home/transfer.svg" alt="" />
        <span>{{ t('send') }}</span>
      </div>
      <div class="address" @click="$router.push({ name: 'receive', query: { asset: which } })">
        <img src="@/static/home/address.svg" alt="" />
        <span>{{ t('addressMgr') }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { showSuccessToast, showFailToast } from 'vant'
import { api, errText } from '@/api'
import type { AppDeviceInfo, PushRecord } from '@/api/types'
import { useDeviceStore } from '@/stores/device'
import { dateKey, formatTime } from '@/utils/device'
import { copyText } from '@/utils/clipboard'
import lntIcon from '@/static/home/lnt.png'
import btcIcon from '@/static/home/btc.png'

defineOptions({ name: 'AssetDetail' })

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const deviceStore = useDeviceStore()

const info = ref<AppDeviceInfo | null>(null)
const pushes = ref<PushRecord[]>([])
const loading = ref(false)
let timer: number | undefined

type Tab = 'in' | 'out'
const tab = ref<Tab>('in')
const tableOpen = ref(true)

const which = computed(() => (route.query.asset === 'btc' ? 'btc' : 'lnt'))

// ---- 余额规则(按用户定义) ----
// LNT 通道容量固定 10000(App 显示值),与后台设定的推送总量上限(L=10000/N=9000/T=8000)无关。
// 远程初始 10000;每次推送 X:远程 -X、本地 +X;转出 X:本地 -X、远程 +X。
// 因此本地 + 远程恒等于 10000,不会因为转账或推送而变化。
// sats:LNT 页固定 本地 10000 / 远程 8825;BTC 页固定 本地 9056 / 远程 10000
const LNT_TOTAL = 10000
const LNT_SATS_LOCAL = 10000
const LNT_SATS_REMOTE = 8825
const BTC_SATS_LOCAL = 9056
const BTC_SATS_REMOTE = 10000
const BTC_PRICE_USD = 97000
const LNT_PRICE_USD = 0.12

// 激活阶段:付款确认后经过模拟区块才逐步显示(未到账前一切显示 0)
const btcVisible = computed(() => info.value?.btc_visible ?? false)
const assetVisible = computed(() => info.value?.asset_visible ?? false)

// balance_display 只由「推送累计 - 转出 + 转入」决定,与推送总量上限是两回事。
// 夹到 0..10000 保证本地+远程永远是 10000,不会多也不会少。
const lntLocal = computed(() => {
  if (!assetVisible.value) return 0
  return Math.min(LNT_TOTAL, Math.max(0, info.value?.balance_display ?? 0))
})
const lntRemote = computed(() =>
  assetVisible.value ? LNT_TOTAL - lntLocal.value : 0,
)

const fmt = (v: number) => Number(v.toFixed(2)).toLocaleString(undefined, { maximumFractionDigits: 2 })

// 外层金额卡:BTC 显示 9056 + 换算价格;LNT 显示本地推送余额 + 换算价格
// 未到对应阶段时显示 0
const amountValue = computed(() => {
  if (which.value === 'btc') return btcVisible.value ? BTC_SATS_LOCAL.toLocaleString() : '0'
  return assetVisible.value ? fmt(lntLocal.value) : '0'
})
const priceValue = computed(() => {
  if (which.value === 'btc') return btcVisible.value ? (BTC_SATS_LOCAL / 1e8) * BTC_PRICE_USD : 0
  return assetVisible.value ? lntLocal.value * LNT_PRICE_USD : 0
})

// 截断显示:前 8 + *** + 后 8(旧 App showAddress 方式)
function showKey(val: string) {
  if (!val) return ''
  return val.length > 20 ? val.slice(0, 8) + '***' + val.slice(-8) : val
}

// ---- 查询日期(仿旧 App el-date-picker:白底日历网格,点选某一天) ----
const showDatePop = ref(false)
const selectedDate = ref('') // 已选日期 YYYY-MM-DD(补零,与 dateKey 一致)
const tempDate = ref('') // 弹层内暂存
const _now = new Date()
const calYear = ref(_now.getFullYear())
const calMonth = ref(_now.getMonth()) // 0-based
const todayKey = dateKey(_now.toISOString())
const pad2 = (n: number) => String(n).padStart(2, '0')

// 打开弹层时定位到已选日期(否则今天)
function openDatePop() {
  const base = selectedDate.value ? new Date(selectedDate.value + 'T00:00:00') : _now
  calYear.value = base.getFullYear()
  calMonth.value = base.getMonth()
  tempDate.value = selectedDate.value || todayKey
  showDatePop.value = true
}

// 当月日历格子:前面补空到周日,后面补齐 6*7;未来日期禁用
const calDays = computed(() => {
  const first = new Date(calYear.value, calMonth.value, 1).getDay()
  const total = new Date(calYear.value, calMonth.value + 1, 0).getDate()
  const cells: string[] = []
  for (let i = 0; i < first; i++) cells.push('')
  for (let d = 1; d <= total; d++) {
    cells.push(`${calYear.value}-${pad2(calMonth.value + 1)}-${pad2(d)}`)
  }
  while (cells.length % 7 !== 0) cells.push('')
  return cells
})
function calPrevMonth() {
  if (calMonth.value === 0) {
    calYear.value -= 1
    calMonth.value = 11
  } else {
    calMonth.value -= 1
  }
}
function calNextMonth() {
  // 不允许翻到未来月份
  const now = new Date()
  if (calYear.value > now.getFullYear() ||
      (calYear.value === now.getFullYear() && calMonth.value >= now.getMonth())) return
  if (calMonth.value === 11) {
    calYear.value += 1
    calMonth.value = 0
  } else {
    calMonth.value += 1
  }
}
function onCalPick(d: string) {
  if (d > todayKey) return
  tempDate.value = d
}
function onDateConfirm() {
  selectedDate.value = tempDate.value
  showDatePop.value = false
}
function clearDate() {
  selectedDate.value = ''
  tempDate.value = ''
}

// 按所选日期+页签过滤记录(转入=正数,转出=负数)
const displayedPushes = computed(() => {
  const dateFiltered = selectedDate.value
    ? pushes.value.filter((p) => dateKey(p.created_at) === selectedDate.value)
    : pushes.value
  return tab.value === 'in'
    ? dateFiltered.filter((p) => p.amount_sats >= 0)
    : dateFiltered.filter((p) => p.amount_sats < 0)
})

// 汇总跟随所选日期+页签(未选默认当天)
const statDate = computed(() => selectedDate.value || dateKey(new Date().toISOString()))
const statPushes = computed(() =>
  pushes.value.filter(
    (p) =>
      dateKey(p.created_at) === statDate.value &&
      (tab.value === 'in' ? p.amount_sats >= 0 : p.amount_sats < 0),
  ),
)
const statAmount = computed(() =>
  statPushes.value.reduce((s, p) => s + Math.abs(p.amount_sats) / 1_000_000, 0),
)
const statCount = computed(() => statPushes.value.length)

// 复制
async function bantCopy(val: string) {
  try {
    await copyText(val)
    showSuccessToast(t('copied'))
  } catch {
    showFailToast(t('copyFail'))
  }
}

// 详情入口(演示)
function onDetails() {
  showSuccessToast(t('devFeature'))
}

// 当天汇总已由 statDate/statAmount/statCount 按所选日期计算

// BTC 暂不显示记录,假流水逻辑已移除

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
  } catch (e) {
    if (!info.value) console.warn(errText(e))
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadAll()
  timer = window.setInterval(loadAll, 15000)
})
onUnmounted(() => {
  if (timer) window.clearInterval(timer)
  timer = undefined
})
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
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  z-index: 10;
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

/* ===== 主体(仿旧 App property) ===== */
.property {
  width: 100%;
  display: flex;
  padding-top: 42px;
  align-items: center;
  flex-direction: column;
  padding-bottom: 110px;
}

/* 资产卡 amountBox */
.amountBox {
  width: 100%;
  max-width: 390px;
  margin-top: 10px;
  display: flex;
  align-items: center;
  flex-direction: column;
}
.amount1 {
  width: calc(100% - 10px);
  max-width: 380px;
  display: flex;
  padding: 10px 0;
  align-items: center;
  border-radius: 8px;
  background: #242733;
  justify-content: space-between;
}
.amount1_left {
  display: flex;
  margin-left: 10px;
  align-items: center;
}
.iconBox {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.iconBox img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
}
.amount1_left span {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  margin-left: 13px;
}
.amount1_right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  margin-left: auto;
  margin-right: 10px;
}
.amount1_value {
  color: #e0e0e0;
  font-size: 14px;
  font-weight: 600;
  line-height: 20px;
}
.amount1_price {
  margin-top: 2px;
  color: #787878;
  font-size: 10px;
  font-weight: 400;
  line-height: 14px;
}
.details_top_right {
  display: flex;
  margin-right: 10px;
  align-items: center;
  cursor: pointer;
  flex-shrink: 0;
}
.details_top_right span {
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  line-height: 22px;
}
.details_top_right img {
  width: 12px;
  height: 12px;
  margin-left: 4px;
}

/* 总余额详情 priceList(仿旧 App 折叠表格) */
.priceList {
  width: calc(100% - 10px);
  max-width: 380px;
  margin-top: 10px;
}
.collapse {
  width: 100%;
  border-radius: 8px;
  background: #242733;
  overflow: hidden;
}
.collapse__title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  line-height: 20px;
  cursor: pointer;
}
.collapse__content {
  padding: 0 0 6px;
}
.table {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
}
.bg-w,
.bg-g {
  width: 100%;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.th,
.td {
  width: 30%;
  color: #fff;
  font-size: 13px;
  font-weight: 400;
  line-height: 40px;
  text-align: center;
}

/* 记录区 recordBox(仿旧 App) */
.recordBox {
  width: 100%;
  max-width: 390px;
  margin-top: 15px;
}
.recordBox_top {
  width: 100%;
  display: flex;
  align-items: center;
  background: #242733;
  flex-direction: column;
}
.timeBox {
  width: 100%;
  display: flex;
  align-items: center;
  flex-direction: column;
  justify-content: space-between;
}
.creation_date_start {
  width: calc(100% - 50px);
  max-width: 340px;
  display: flex;
  margin-top: 10px;
  margin-bottom: 6px;
  align-items: center;
  justify-content: space-between;
}
.demonstrationText {
  color: #fff;
  font-size: 14px;
  font-weight: 400;
  line-height: 22px;
  letter-spacing: -0.408px;
}
/* 查询日期行(复刻旧 App el-date-picker 白底) */
.demonstration {
  color: #fff;
  font-size: 16px;
  font-weight: 400;
  line-height: 22px;
  letter-spacing: -0.408px;
}
.dateBtn {
  min-width: 180px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #ffffff;
  border-radius: 4px;
  padding: 0 10px;
  cursor: pointer;
}
.dateBtn__val {
  color: #303133;
  font-size: 14px;
  font-weight: 400;
}
.dateBtn__ph {
  color: #a8abb2;
  font-size: 14px;
  font-weight: 400;
}
.dateBtn__icon {
  color: #a8abb2;
  font-size: 14px;
  margin-left: 6px;
}
.dateBtn__clear {
  color: #c0c4cc;
}

/* 日历网格面板(复刻旧版 el-date-picker 白底日历) */
.calPanel {
  padding: 16px 16px 12px;
  background: #fff;
  user-select: none;
}
.calPanel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 36px;
  margin-bottom: 6px;
}
.calPanel__nav {
  width: 36px;
  height: 36px;
  line-height: 32px;
  text-align: center;
  font-size: 26px;
  color: #606266;
  cursor: pointer;
}
.calPanel__nav--next {
  color: #303133;
}
.calPanel__title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}
.calPanel__week,
.calPanel__grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
}
.calPanel__week span {
  height: 34px;
  line-height: 34px;
  text-align: center;
  font-size: 13px;
  color: #909399;
}
.calPanel__cell {
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 2px auto;
  width: 36px;
  border-radius: 4px;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
}
.calPanel__cell--empty {
  cursor: default;
}
.calPanel__cell.is-today {
  color: #409eff;
  font-weight: 600;
}
.calPanel__cell.is-disabled {
  color: #c0c4cc;
  cursor: not-allowed;
}
.calPanel__cell.is-sel {
  background: #409eff;
  color: #fff;
  font-weight: 600;
}
.calPanel__foot {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}
.calPanel__clear {
  font-size: 14px;
  color: #606266;
  cursor: pointer;
}
.calPanel__ok {
  font-size: 14px;
  color: #fff;
  background: #409eff;
  padding: 6px 18px;
  border-radius: 4px;
  cursor: pointer;
}
.menuList {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 6px;
}
.Selected,
.mentText {
  width: 50%;
  height: 60px;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  text-align: center;
  justify-content: center;
  cursor: pointer;
}
.Selected {
  color: #ffffff;
}
.mentText {
  color: #cfcfcf;
}
.Selected span,
.mentText span {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 4px solid transparent;
}
.Selected span {
  border-bottom: 4px solid #fff;
}

.recordList {
  display: flex;
  overflow: auto;
  margin-top: 10px;
  align-items: center;
  flex-direction: column;
  width: 100%;
}
.recordAlone {
  width: calc(100% - 28px);
  max-width: 362px;
  min-height: 59px;
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  border-radius: 8px;
  background: #242733;
  justify-content: space-between;
}
.recordAlone_left {
  width: 238px;
  max-width: 60%;
  display: flex;
  flex-direction: column;
}
.assetsId {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  margin-left: 15px;
  line-height: 22px;
}
.timeText {
  color: #797979;
  font-size: 12px;
  font-weight: 600;
  margin-left: 15px;
}
.recordAlone_right {
  width: 100px;
  display: flex;
  margin-right: 9px;
  justify-content: flex-end;
  flex-direction: column;
  align-items: flex-end;
}
.copyIcon {
  width: 100px;
  height: 24px;
  display: flex;
  cursor: pointer;
  align-items: center;
  justify-content: flex-end;
}
.copyIcon img {
  width: 24px;
  height: 24px;
}
.satsNum {
  width: 100px;
  color: #39a72a;
  text-align: right;
  font-size: 12px;
  font-weight: 600;
}
.satsNum--out {
  color: #e54c70;
}
.recordList__none {
  padding: 40px 0 100px;
  text-align: center;
  font-size: 13px;
  color: #787878;
}
.recordAlone:last-child {
  margin-bottom: 100px;
}

/* 底部操作 buttonBox(仿旧 App) */
.buttonBox {
  width: calc(100% - 28px);
  max-width: 362px;
  display: flex;
  position: fixed;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  align-items: center;
  justify-content: space-between;
  z-index: 10;
}
.transfer,
.address {
  width: 176px;
  max-width: calc(50% - 5px);
  height: 69px;
  display: flex;
  cursor: pointer;
  border-radius: 8px;
  align-items: center;
  justify-content: center;
  flex-direction: column;
}
.transfer {
  background: #2b3652;
}
.address {
  background: #e54c70;
}
.transfer img,
.address img {
  width: 24px;
  height: 24px;
}
.transfer span,
.address span {
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  line-height: 22px;
}
</style>
