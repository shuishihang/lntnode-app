<template>
  <!-- 顶部(复刻旧 App TopTitle mode3:42px #242733 深色条 + 居中标题 + 右侧国旗语言选择) -->
  <header class="topTitle">
    <div class="leftIcon2"></div>
    <span class="title_text">{{ t('appName') }}</span>
    <div class="languageBox">
      <van-popover v-model:show="showLangPop" :offset="[0, 6]">
        <van-grid square clickable :border="false" column-num="1" style="width: 56px" class="langGrid">
          <van-grid-item v-for="item in langData" :key="item.id" @click="setLang(item)">
            <img :src="item.icon" alt="" class="lang-flag" />
          </van-grid-item>
        </van-grid>
        <template #reference>
          <div class="buttonBox" @click="showLangPop = !showLangPop">
            <img :src="currentLangIcon" alt="" />
          </div>
        </template>
      </van-popover>
    </div>
  </header>

  <div class="home">
    <div class="nodeBox">
      <!-- 搜索条(复刻旧 App:30px 高 18px 圆角 #242733 + 粉色放大镜) -->
      <div class="search">
        <div class="icon">
          <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 12 12" fill="none">
            <path
              d="M5.04958 0C2.26095 0 0 2.26095 0 5.04958C0 7.83821 2.26095 10.0992 5.04958 10.0992C6.20909 10.0992 7.29664 9.6895 8.14938 9.03243L10.9077 11.8154C11.1545 12.0615 11.5686 12.0615 11.8154 11.8154C12.0615 11.5686 12.0615 11.1545 11.8154 10.9077L9.03433 8.1456C9.6914 7.29348 10.0992 6.20909 10.0992 5.04958C10.0992 2.26095 7.83821 0 5.04958 0ZM5.04958 1.26239C7.14136 1.26239 8.83676 2.95779 8.83676 5.04958C8.83676 7.14136 7.14136 8.83676 5.04958 8.83676C2.95779 8.83676 1.26239 7.14136 1.26239 5.04958C1.26239 2.95779 2.95779 1.26239 5.04958 1.26239Z"
              fill="#EE4E73" />
          </svg>
        </div>
        <div class="amount_content">
          <van-field v-model="keyword" :placeholder="t('searchPh')" clearable />
        </div>
      </div>

      <!-- menuBox(复刻旧 App:节点列表 + 细线圆圈加号) -->
      <div class="menuBox">
        <div class="titleBox">{{ t('myDevices') }}</div>
        <div class="addIcon" @click="onAddDevice">
          <svg viewBox="0 0 14 14" width="7" height="7" fill="none" stroke="#AFAFAF" stroke-width="1.4"
            stroke-linecap="round">
            <path d="M7 1.5v11M1.5 7h11" />
          </svg>
        </div>
      </div>

      <!-- 节点列表(复刻旧 App nodeList.alone) -->
      <div v-if="rescanMcs.length" class="rescanTip" @click="onAddDevice">
        {{ t('rescanTip') }}
      </div>
      <van-pull-refresh v-model="refreshing" @refresh="loadAll">
        <div class="nodeList">
          <div v-for="row in filtered" :key="row.d.mc" class="alone" @click="openAccount(row.d)">
            <div class="alone_left">
              <div class="name">{{ t('nameLabel') }} {{ row.d.name || row.d.mc }}</div>
              <div class="number">{{ t('codeLabel') }} {{ row.d.mc }}</div>
              <div class="number" style="color: #008EE5;">
                {{ t('balanceLabel') }}
                {{ row.info ? row.info.balance_display.toLocaleString(undefined, { maximumFractionDigits: 2 }) : '…' }}
              </div>
              <div class="pubkeyBox">
                pubkey: {{ row.d.pubkey ? shortPub(row.d.pubkey) : t('noPubkey') }}
                <div v-if="row.d.pubkey" class="copyIcon" @click.stop="copyPubkey(row.d.pubkey)">
                  <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#AFAFAF" stroke-width="2"
                    stroke-linecap="round" stroke-linejoin="round">
                    <rect x="9" y="9" width="12" height="12" rx="2" />
                    <path d="M5 15V5a2 2 0 0 1 2-2h10" />
                  </svg>
                </div>
              </div>
            </div>
            <div class="alone_right">
              <div class="setUp" @click.stop="openMore(row.d)">
                <svg viewBox="0 0 1024 1024" width="20" height="20" fill="#AFAFAF">
                  <path d="M810.666667 277.333333h-85.333334a21.333333 21.333333 0 0 1 0-42.666666h85.333334a21.333333 21.333333 0 0 1 0 42.666666zM597.333333 277.333333H213.333333a21.333333 21.333333 0 0 1 0-42.666666h384a21.333333 21.333333 0 0 1 0 42.666666z" />
                  <path d="M661.333333 341.333333a85.333333 85.333333 0 1 1 85.333334-85.333333 85.333333 85.333333 0 0 1-85.333334 85.333333z m0-128a42.666667 42.666667 0 1 0 42.666667 42.666667 42.666667 42.666667 0 0 0-42.666667-42.666667zM810.666667 533.333333H426.666667a21.333333 21.333333 0 0 1 0-42.666666h384a21.333333 21.333333 0 0 1 0 42.666666zM298.666667 533.333333h-85.333334a21.333333 21.333333 0 0 1 0-42.666666h85.333334a21.333333 21.333333 0 0 1 0 42.666666z" />
                  <path d="M362.666667 597.333333a85.333333 85.333333 0 1 1 85.333333-85.333333 85.333333 85.333333 0 0 1-85.333333 85.333333z m0-128a42.666667 42.666667 0 1 0 42.666666 42.666667 42.666667 42.666667 0 0 0-42.666666-42.666667zM810.666667 789.333333h-85.333334a21.333333 21.333333 0 0 1 0-42.666666h85.333334a21.333333 21.333333 0 0 1 0 42.666666zM597.333333 789.333333H213.333333a21.333333 21.333333 0 0 1 0-42.666666h384a21.333333 21.333333 0 0 1 0 42.666666z" />
                  <path d="M661.333333 853.333333a85.333333 85.333333 0 1 1 85.333334-85.333333 85.333333 85.333333 0 0 1-85.333334 85.333333z m0-128a42.666667 42.666667 0 1 0 42.666667 42.666667 42.666667 42.666667 0 0 0-42.666667-42.666667z" />
                </svg>
              </div>
            </div>
            <div class="alone_status">
              <span :style="{ backgroundColor: dotColor(row) }"></span>
            </div>
          </div>
        </div>
      </van-pull-refresh>
    </div>
  </div>

  <!-- 密码弹窗(复刻旧 App popup:深色头部+关闭图标+#232223 输入框+粉色确定按钮) -->
  <van-popup v-model:show="showPwd" position="center" round :close-on-click-overlay="false"
    :overlay-style="{ background: 'rgba(0, 0, 0, 0.4)' }">
    <div class="popup-content">
      <div class="my_header">
        <div class="closeIcon"></div>
        <div class="dialogTitle">{{ t('enterPwdTitle') }}</div>
        <div class="closeIcon" @click="showPwd = false">
          <van-icon name="cross" size="20" color="#fff" />
        </div>
      </div>
      <div class="dialogContentPwd">
        <div class="inputBox">
          <div class="fieldBox">
            <input v-model="gatePwd" :type="pwdVisible ? 'text' : 'password'" :placeholder="t('enterPwdPh')"
              @keyup.enter="onPwdSubmit" />
          </div>
          <div class="checkBox" @click="pwdVisible = !pwdVisible">
            <van-icon :name="pwdVisible ? 'eye-o' : 'closed-eye'" size="18" color="#AFAFAF" />
          </div>
        </div>
        <div class="submitBox">
          <button @click="onPwdSubmit" :disabled="gateLoading">
            {{ gateLoading ? '…' : t('enterPwdOk') }}
          </button>
        </div>
      </div>
    </div>
  </van-popup>
</template>

<script setup lang="ts">
import { computed, onActivated, onDeactivated, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { showToast } from 'vant'
import { api, errText } from '@/api'
import type { AppDeviceInfo } from '@/api/types'
import { useDeviceStore } from '@/stores/device'
import zhFlag from '@/static/language/zh.svg'
import enFlag from '@/static/language/en.svg'
import { copyText } from '@/utils/clipboard'

defineOptions({ name: 'HomeView' })

const { t, locale } = useI18n()
const router = useRouter()
const deviceStore = useDeviceStore()

// 语言切换(旧 App TopTitle mode3 右侧国旗 + 弹出选择)
const langData = [
  { icon: zhFlag, id: 'zh-CN', text: '简体中文' },
  { icon: enFlag, id: 'en', text: 'English' },
]
const showLangPop = ref(false)
const isZh = computed(() => locale.value.startsWith('zh'))
const currentLangIcon = computed(() => (isZh.value ? zhFlag : enFlag))
function setLang(item: { icon: string; id: string }) {
  locale.value = item.id
  localStorage.setItem('fb_lang', item.id)
  showLangPop.value = false
}

const keyword = ref('')
const loading = ref(false)
const refreshing = ref(false)
const infos = ref<Record<string, AppDeviceInfo | null>>({})
// 需要重新扫码绑定的设备(已认领但本地绑定没有 pubkey)
const rescanMcs = ref<string[]>([])
let timer: number | undefined

interface Row {
  d: { mc: string; name: string; pubkey: string; pwdHash?: string }
  info: AppDeviceInfo | null
}

const rows = computed<Row[]>(() =>
  deviceStore.devices.map((d) => ({
    d: { mc: d.mc, name: d.name, pubkey: d.pubkey, pwdHash: d.pwdHash },
    info: infos.value[d.mc] || null,
  })),
)

const filtered = computed(() => {
  const k = keyword.value.trim().toLowerCase()
  if (!k) return rows.value
  return rows.value.filter(
    (r) => r.d.mc.toLowerCase().includes(k) || (r.d.name || '').toLowerCase().includes(k) || (r.d.pubkey || '').toLowerCase().includes(k),
  )
})

// 与旧 App 一致:前 8 位 + **** + 后 8 位
const shortPub = (k: string) => (k.length > 20 ? `${k.slice(0, 8)}****${k.slice(-8)}` : k)

// 状态点颜色(旧 App:绿/黄/红/灰)
// 灰 = App 请求服务端失败/无数据(服务器侧问题,不是设备问题);
// 红 = 设备离线(心跳超过 5 分钟未刷新,无论是否已付款);
// 橙 = 设备在线但尚未完全激活(未付款 32000sats,或付款已确认但区块阶段未走完);
// 绿 = 完全激活(asset_visible)且在线
function dotColor(row: Row): string {
  const i = row.info
  if (!i) return 'grey' // 请求失败/无数据(服务器请求问题)
  if (!i.online) return 'red' // 设备不在线
  if (!i.paid || !i.asset_visible) return '#f59e0b' // 在线但未完全激活(待付款/确认中)
  return 'green' // 激活完成且在线
}

async function openAccount(d: Row['d']) {
  if (d.pwdHash) {
    // Password remembered from a previous successful entry: skip the gate.
    const saved = deviceStore.getRememberedPwd(d.mc)
    if (saved !== null && (await deviceStore.verifyPwd(d.mc, saved))) {
      enter(d.mc)
      return
    }
    pending.value = d
    gatePwd.value = ''
    showPwd.value = true
    return
  }
  enter(d.mc)
}

function enter(mc: string) {
  deviceStore.setActive(mc)
  router.push({ name: 'account', query: { mc } })
}

const showPwd = ref(false)
const gateLoading = ref(false)
const gatePwd = ref('')
const pwdVisible = ref(false)
const pending = ref<Row['d'] | null>(null)

async function onPwdSubmit() {
  if (!pending.value || !gatePwd.value) return
  gateLoading.value = true
  try {
    const ok = await deviceStore.verifyPwd(pending.value.mc, gatePwd.value)
    if (!ok) {
      showToast(t('pwdWrong'))
      return
    }
    // Remember it so next entries skip this dialog.
    deviceStore.rememberPwd(pending.value.mc, gatePwd.value)
    showPwd.value = false
    enter(pending.value.mc)
  } finally {
    gateLoading.value = false
  }
}

function onAddDevice() {
  router.push({ name: 'login' })
}

// 更多操作:与旧 App 一致,跳转到该设备的独立设置页
function openMore(d: Row['d']) {
  router.push({ name: 'devicesetup', query: { mc: d.mc } })
}

async function copyPubkey(k: string) {
  try {
    await copyText(k)
    showToast(t('copied'))
  } catch {
    showToast(t('copyFail'))
  }
}

async function loadAll() {
  if (!deviceStore.devices.length) {
    loading.value = false
    refreshing.value = false
    return
  }
  loading.value = true
  try {
    const results = await Promise.all(
      deviceStore.devices.map(async (d) => {
        try {
          const info = await api.deviceInfo({ mc: d.mc, pubkey: d.pubkey || undefined })
          // 盒子改编码后自动同步本地绑定的编码(pubkey 是设备身份)
          if (info.mc && info.mc !== d.mc && d.pubkey && info.pubkey === d.pubkey) {
            deviceStore.bind({ ...d, mc: info.mc })
          }
          // 老绑定补全 pubkey:绑定时尚无 pubkey 字段的设备,
          // 从服务端响应回填,后续请求恢复按身份精确匹配
          if (info.pubkey && !d.pubkey) {
            deviceStore.bind({ ...d, pubkey: info.pubkey })
          }
          rescanMcs.value = rescanMcs.value.filter((x) => x !== d.mc)
          return [d.mc, info] as const
        } catch (e) {
          // 已认领设备 + 本地绑定无 pubkey:需要重新扫码绑定
          if (/pubkey required/i.test(errText(e))) rescanMcs.value = [...new Set([...rescanMcs.value, d.mc])]
          return [d.mc, null] as const
        }
      }),
    )
    const next: Record<string, AppDeviceInfo | null> = {}
    for (const [mc, info] of results) next[mc] = info
    infos.value = next
  } catch (e) {
    console.warn(errText(e))
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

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
/* ===== TopTitle(复刻旧 App) ===== */
.topTitle {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: calc(42px + env(safe-area-inset-top));
  padding: env(safe-area-inset-top) 0 0;
  background: #242733;
}
.leftIcon2 {
  width: 60px;
  flex-shrink: 0;
  height: 20px;
  margin-left: 10px;
}
.title_text {
  flex: 1;
  min-width: 0;
  color: #e2e2e2;
  text-align: center;
  font-family: Inter, sans-serif;
  font-size: 18px;
  font-weight: 700;
  line-height: 22px;
  letter-spacing: -0.408px;
  white-space: nowrap;
  overflow: hidden;
}
.languageBox {
  width: 60px;
  flex-shrink: 0;
  text-align: right;
  margin-right: 10px;
}
.languageBox .buttonBox {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 23px;
  height: 23px;
  cursor: pointer;
}
.languageBox .buttonBox img {
  width: 23px;
  height: 23px;
  border-radius: 50%;
}
.langGrid :deep(.van-grid-item__content) {
  background: #fff;
  border-radius: 8px;
  padding: 8px 0;
}
.lang-flag {
  width: 26px;
  height: 26px;
  border-radius: 50%;
}

/* ===== home 主体(复刻旧 App) ===== */
.home {
  display: flex;
  justify-content: center;
  padding-bottom: calc(24px + env(safe-area-inset-bottom));
}
.nodeBox {
  width: 362px;
  max-width: calc(100vw - 28px);
  margin-top: 18px;
}

/* 搜索条 */
.search {
  height: 30px;
  display: flex;
  align-items: center;
  border-radius: 18px;
  background: #242733;
}
.search .icon {
  width: 30px;
  height: 30px;
  display: flex;
  margin-left: 6px;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.amount_content {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
}
.amount_content :deep(.van-cell) {
  padding: 0;
  background: transparent;
  font-size: 14px;
}
.amount_content :deep(.van-field__control) {
  color: #fff;
}

/* menuBox */
.menuBox {
  height: 29px;
  display: flex;
  margin-top: 18px;
  align-items: center;
  justify-content: space-between;
}
.titleBox {
  height: 29px;
  margin-left: 12px;
  color: #cfcfcf;
  font-size: 14px;
  font-weight: 500;
  line-height: 29px;
}
.addIcon {
  width: 14px;
  height: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: 1px solid #afafaf;
  cursor: pointer;
}
.addIcon:active {
  transform: scale(0.9);
}

/* 节点列表 */
.rescanTip {
  width: 100%;
  margin-top: 8px;
  padding: 8px 12px;
  border-radius: 8px;
  background: rgba(255, 168, 0, 0.12);
  color: #FFA800;
  font-size: 12px;
  line-height: 1.5;
}
.nodeList {
  margin-top: 10px;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.alone {
  width: 100%;
  padding: 8px 0;
  display: flex;
  position: relative;
  align-items: center;
  margin-bottom: 10px;
  border-radius: 8px;
  background: #242733;
  justify-content: space-between;
  cursor: pointer;
}
.alone:active {
  transform: scale(0.99);
}
.alone_left {
  width: 260px;
  display: flex;
  margin-left: 16px;
  flex-direction: column;
  justify-content: flex-start;
}
.alone_left .name,
.alone_left .number {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  line-height: 22px;
}
.pubkeyBox {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  white-space: nowrap;
}
.copyIcon {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: 6px;
  cursor: pointer;
}
.copyIcon:active {
  opacity: 0.6;
}
.alone_right {
  display: flex;
  align-items: center;
  margin-right: 8px;
}
.setUp {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
.setUp:active {
  opacity: 0.6;
}
.alone_status {
  width: 10px;
  height: 10px;
  display: flex;
  position: absolute;
  right: 8px;
  top: 8px;
  align-items: center;
  justify-content: center;
}
.alone_status span {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

/* ===== 密码弹窗(复刻旧 App) ===== */
.popup-content {
  width: 360px;
  max-width: calc(100vw - 30px);
}
.my_header {
  width: 100%;
  height: 50px;
  display: flex;
  align-items: center;
  background: #282828;
  justify-content: space-between;
  border-radius: 6px 6px 0 0;
}
.my_header .closeIcon {
  width: 22px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.my_header .closeIcon:first-child {
  margin-left: 20px;
}
.my_header .closeIcon:last-child {
  cursor: pointer;
  margin-right: 20px;
}
.dialogTitle {
  color: #fff;
  text-align: center;
  font-size: 16px;
  font-weight: 600;
  line-height: 22px;
  letter-spacing: -0.408px;
}
.dialogContentPwd {
  width: 100%;
  display: flex;
  align-items: center;
  padding: 18px 0 35px;
  flex-direction: column;
  justify-content: center;
  background: linear-gradient(180deg, #353435 0%, #2a282f 100%);
}
.inputBox {
  width: 320px;
  max-width: calc(100vw - 70px);
  height: 48px;
  display: flex;
  flex-shrink: 0;
  margin-top: 2px;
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
}
.fieldBox input {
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
.checkBox {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  cursor: pointer;
}
.submitBox {
  width: 320px;
  max-width: calc(100vw - 70px);
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
.submitBox button {
  display: flex;
  width: 100%;
  height: 45px;
  justify-content: center;
  align-items: center;
  border: none;
  color: #fff;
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
</style>
