<template>
  <!-- 顶部:返回 + 智能体 + 当前设备编码 -->
  <header class="topTitle agentTop">
    <div class="leftIcon" @click="router.back()">
      <svg viewBox="0 0 1024 1024" width="20" height="20">
        <path d="M360.2 806.97c-7.3 0-14.61-2.79-20.18-8.36L72.98 531.58c-11.15-11.15-11.15-29.22 0-40.37 11.15-11.15 29.22-11.15 40.37 0l267.03 267.03c5.58 5.58 12.88 8.36 20.18 8.36s14.61-2.79 20.18-8.36l267.03-267.03c11.15-11.15 11.15-29.22 0-40.37-11.15-11.15-29.22-11.15-40.37 0L380.38 798.6c-5.57 5.57-12.87 8.37-20.18 8.37z" fill="#fff" />
        <path d="M930.83 540.24H93.46c-15.76 0-28.55-12.79-28.55-28.55s12.79-28.55 28.55-28.55h837.37c15.76 0 28.55 12.79 28.55 28.55s-12.79 28.55-28.55 28.55z" fill="#fff" />
      </svg>
    </div>
    <span class="title_text">{{ t('agentTitle') }}</span>
    <div class="rightText">{{ deviceStore.device?.mc || '' }}</div>
  </header>

  <div class="agentPage">
    <!-- 预览提示:后端接入后移除 -->
    <div class="previewTip">
      <van-icon name="info-o" size="14" />
      <span>{{ t('agentFeatureDev') }}</span>
    </div>

    <!-- Banner 轮播 -->
    <van-swipe class="heroSwipe" :autoplay="5000" indicator-color="white" :show-indicators="banners.length > 1">
      <van-swipe-item v-for="(b, i) in banners" :key="i">
        <div class="heroSlide" :style="{ background: b.bg }">
          <div class="heroGlow heroGlow1"></div>
          <div class="heroGlow heroGlow2"></div>
          <div class="heroContent">
            <div class="heroBadge">OpenClaw</div>
            <h1>{{ b.title }}</h1>
            <p>{{ b.desc }}</p>
            <div class="heroDots">
              <span v-for="(_, n) in banners" :key="n" :class="{ active: n === heroIndex }"></span>
            </div>
          </div>
          <div class="heroOrb"><span>AI</span></div>
        </div>
      </van-swipe-item>
    </van-swipe>

    <!-- 余额与用量 -->
    <section class="panel balancePanel">
      <div class="apiRow">
        <span class="apiLabel">{{ t('agentApiKey') }}</span>
        <span class="apiValue">sk-****-****-{{ apiKeyLast4 }}</span>
        <span class="referralBtn" @click="showReferral = true">
          {{ boundReferral ? t('agentBoundPrefix') + boundReferral : t('agentBindReferral') }}
        </span>
      </div>
      <div class="balanceDivider"></div>
      <div class="balanceMain">
        <div>
          <div class="balanceLabel">{{ t('agentBalance') }}</div>
          <div class="balanceValue"><span>¥</span>{{ balance }}</div>
        </div>
        <button class="rechargeBtn" @click="openRecharge">{{ t('agentRecharge') }}</button>
      </div>
      <div class="usageHead">
        <span>{{ t('agentUsage') }}</span>
        <span class="usageLive"><i></i> Live</span>
      </div>
      <div class="statsGrid">
        <div class="statItem">
          <span class="statValue">¥{{ stats.recharged }}</span>
          <span class="statLabel">{{ t('agentTotalRecharged') }}</span>
        </div>
        <div class="statItem">
          <span class="statValue">¥{{ stats.consumed }}</span>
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

    <!-- 平台连接 -->
    <section class="panel platformPanel">
      <div class="sectionHead">
        <div>
          <h2>{{ t('agentPlatforms') }}</h2>
          <p>{{ t('agentPlatformsSub') }}</p>
        </div>
        <span class="sectionCount">3</span>
      </div>
      <div class="platformList">
        <div v-for="p in platforms" :key="p.key" class="platformCard" :style="{ '--platform-color': p.color, '--platform-bg': p.bg }">
          <div class="platformMain" @click="openPlatformQr(p)">
            <div class="platformIcon">{{ p.badge }}</div>
            <div class="platformInfo">
              <strong>{{ p.name }}</strong>
              <span>{{ t('agentConnect') }}</span>
            </div>
            <van-icon name="arrow" color="#AFAFAF" size="16" />
          </div>
          <div class="platformFoot" @click="openLog(p)">
            <van-icon name="description" size="14" />
            <span>{{ t('agentViewLog') }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 网关信息 -->
    <section class="panel gatewayPanel">
      <div class="sectionHead">
        <div>
          <h2>{{ t('agentGateway') }}</h2>
        </div>
      </div>
      <div class="gatewayGrid">
        <div class="gatewayCard" @click="openGateway('token')">
          <div class="gatewayIcon"><van-icon name="lock" size="20" /></div>
          <span>{{ t('agentGatewayToken') }}</span>
          <small>•••• {{ tokenLast4 }}</small>
        </div>
        <div class="gatewayCard" @click="openGateway('ip')">
          <div class="gatewayIcon"><van-icon name="desktop" size="20" /></div>
          <span>{{ t('agentGatewayIp') }}</span>
          <small>{{ gatewayIp }}</small>
        </div>
      </div>
    </section>

    <div class="footerTip">
      <van-icon name="info-o" size="16" />
      <span>{{ t('agentFooterTip') }}</span>
    </div>
  </div>

  <!-- 平台连接二维码 -->
  <van-popup v-model:show="showQr" position="center" round :close-on-click-overlay="true"
    :overlay-style="{ background: 'rgba(0,0,0,.65)' }">
    <div class="qrPopup">
      <div class="popupHead">
        <div>
          <h3>{{ qrTitle }}</h3>
          <p>{{ t('agentQrHint') }}</p>
        </div>
        <van-icon name="cross" size="20" @click="showQr = false" />
      </div>
      <div class="qrBox">
        <van-loading v-if="!qrDataUrl" color="#ee4e73" />
        <img v-else :src="qrDataUrl" alt="QR" />
      </div>
      <div class="demoQrTip">{{ t('agentDemoQr') }}</div>
    </div>
  </van-popup>

  <!-- 日志 -->
  <van-popup v-model:show="showLog" position="center" round :close-on-click-overlay="true"
    :overlay-style="{ background: 'rgba(0,0,0,.65)' }">
    <div class="logPopup">
      <div class="popupHead">
        <h3>{{ logTitle }}</h3>
        <van-icon name="cross" size="20" @click="showLog = false" />
      </div>
      <div class="logTerminal">{{ logContent }}</div>
      <button class="outlineBtn" @click="copy(logContent)">{{ t('agentCopy') }}</button>
    </div>
  </van-popup>

  <!-- 网关信息 -->
  <van-popup v-model:show="showGateway" position="center" round :close-on-click-overlay="true"
    :overlay-style="{ background: 'rgba(0,0,0,.65)' }">
    <div class="gatewayPopup">
      <div class="popupHead">
        <h3>{{ gatewayTitle }}</h3>
        <van-icon name="cross" size="20" @click="showGateway = false" />
      </div>
      <div class="gatewayValue">{{ gatewayValue }}</div>
      <button class="outlineBtn" @click="copy(gatewayValue)">{{ t('agentCopy') }}</button>
    </div>
  </van-popup>

  <!-- 充值 -->
  <van-popup v-model:show="showRecharge" position="center" round :close-on-click-overlay="true"
    :overlay-style="{ background: 'rgba(0,0,0,.65)' }">
    <div class="rechargePopup">
      <div class="popupHead">
        <h3>{{ t('agentRechargeTitle') }}</h3>
        <van-icon name="cross" size="20" @click="showRecharge = false" />
      </div>
      <div class="formLabel">{{ t('agentPayMethod') }}</div>
      <div class="methodRow">
        <button :class="['methodBtn', { active: payMethod === 'wechat' }]" @click="payMethod = 'wechat'">微信支付</button>
        <button :class="['methodBtn', { active: payMethod === 'alipay' }]" @click="payMethod = 'alipay'">支付宝</button>
      </div>
      <div class="formLabel">{{ t('agentRecharge') }}</div>
      <div class="amountGrid">
        <button v-for="a in amounts" :key="a" :class="['amountBtn', { active: !customAmount && selectedAmount === a }]"
          @click="selectedAmount = a; customAmount = ''">¥{{ a }}</button>
      </div>
      <van-field v-model="customAmount" type="number" :placeholder="t('agentCustomAmount')" class="customAmount" />
      <button class="primaryBtn" @click="submitRecharge">{{ t('agentSubmitRecharge') }}</button>
    </div>
  </van-popup>

  <!-- 充值二维码(演示) -->
  <van-popup v-model:show="showRechargeQr" position="center" round :close-on-click-overlay="true"
    :overlay-style="{ background: 'rgba(0,0,0,.65)' }">
    <div class="qrPopup">
      <div class="popupHead">
        <h3>{{ t('agentRechargeTitle') }} ¥{{ rechargeAmount }}</h3>
        <van-icon name="cross" size="20" @click="showRechargeQr = false" />
      </div>
      <div class="qrBox">
        <van-loading v-if="!rechargeQr" color="#ee4e73" />
        <img v-else :src="rechargeQr" alt="QR" />
      </div>
      <div class="demoQrTip">{{ t('agentDemoQr') }}</div>
    </div>
  </van-popup>

  <!-- 推荐码 -->
  <van-popup v-model:show="showReferral" position="center" round :close-on-click-overlay="true"
    :overlay-style="{ background: 'rgba(0,0,0,.65)' }">
    <div class="rechargePopup">
      <div class="popupHead">
        <h3>{{ t('agentBindReferral') }}</h3>
        <van-icon name="cross" size="20" @click="showReferral = false" />
      </div>
      <van-field v-model="referralInput" :placeholder="t('agentReferralPlaceholder')" class="customAmount" />
      <button class="primaryBtn" @click="confirmReferral">{{ t('agentConfirm') }}</button>
    </div>
  </van-popup>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import QRCode from 'qrcode'
import { showToast } from 'vant'
import { useDeviceStore } from '@/stores/device'
import { copyText } from '@/utils/clipboard'

defineOptions({ name: 'AgentView' })

const { t } = useI18n()
const router = useRouter()
const deviceStore = useDeviceStore()

// ---------- mock data (backend not connected yet) ----------
const banners = computed(() => [
  { title: t('agentHeroTitle'), desc: t('agentHeroDesc'), bg: 'linear-gradient(135deg,#3b2a63 0%,#71459a 48%,#ee4e73 100%)' },
  { title: t('agentSlide2Title'), desc: t('agentSlide2Desc'), bg: 'linear-gradient(135deg,#123f4a 0%,#137f83 55%,#37c6a0 100%)' },
  { title: t('agentSlide3Title'), desc: t('agentSlide3Desc'), bg: 'linear-gradient(135deg,#3a2b18 0%,#8a5a24 55%,#eea84e 100%)' },
])
const heroIndex = ref(0)
const balance = ref('128.50')
const apiKeyLast4 = 'a1b2'
const stats = { recharged: '500.00', consumed: '371.50', tokens: '1,284,930', requests: '8,642' }
const boundReferral = ref('A2A')
const platforms = [
  { key: 'wechat', name: t('agentWechat'), badge: '微', color: '#07c160', bg: 'rgba(7,193,96,.16)' },
  { key: 'qq', name: t('agentQq'), badge: 'Q', color: '#12b7f5', bg: 'rgba(18,183,245,.16)' },
  { key: 'feishu', name: t('agentFeishu'), badge: '飞', color: '#3370ff', bg: 'rgba(51,112,255,.16)' },
]
const gatewayToken = 'oc_live_7f3a9c2e8b1d4a6f0c5e2d9b7a3f1e8c6d4b2a'
const tokenLast4 = gatewayToken.slice(-4)
const gatewayIp = '192.168.10.12'

// ---------- popups ----------
const showQr = ref(false)
const qrTitle = ref('')
const qrDataUrl = ref('')
const showLog = ref(false)
const logTitle = ref('')
const logContent = ref('')
const showGateway = ref(false)
const gatewayTitle = ref('')
const gatewayValue = ref('')
const showRecharge = ref(false)
const payMethod = ref('wechat')
const selectedAmount = ref(50)
const customAmount = ref('')
const amounts = [10, 50, 100, 200, 500]
const showRechargeQr = ref(false)
const rechargeQr = ref('')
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

async function openPlatformQr(p: { key: string; name: string }) {
  qrTitle.value = p.name
  qrDataUrl.value = ''
  showQr.value = true
  qrDataUrl.value = await makeQr(`https://example.com/openclaw/connect?platform=${p.key}&demo=1`)
}

function openLog(p: { key: string; name: string }) {
  logTitle.value = `${p.name} ${t('agentViewLog')}`
  logContent.value = [
    `[${new Date().toLocaleTimeString()}] ${p.name} channel agent starting...`,
    `[${new Date().toLocaleTimeString()}] OpenClaw version: 2026.12.7`,
    `[${new Date().toLocaleTimeString()}] Gateway: ws://127.0.0.1:18789`,
    `[${new Date().toLocaleTimeString()}] Channel status: waiting for scan`,
    `[${new Date().toLocaleTimeString()}] Heartbeat: ok`,
  ].join('\n')
  showLog.value = true
}

function openGateway(kind: 'token' | 'ip') {
  gatewayTitle.value = kind === 'token' ? t('agentGatewayToken') : t('agentGatewayIp')
  gatewayValue.value = kind === 'token' ? gatewayToken : gatewayIp
  showGateway.value = true
}

function openRecharge() {
  payMethod.value = 'wechat'
  selectedAmount.value = 50
  customAmount.value = ''
  showRecharge.value = true
}

async function submitRecharge() {
  const amount = customAmount.value ? Number(customAmount.value) : selectedAmount.value
  if (!amount || amount <= 0) return
  rechargeAmount.value = amount
  rechargeQr.value = ''
  showRecharge.value = false
  showRechargeQr.value = true
  rechargeQr.value = await makeQr(`https://example.com/openclaw/recharge?amount=${amount}&method=${payMethod.value}&demo=1`)
  showToast(t('agentRechargeSuccess'))
}

function confirmReferral() {
  const code = referralInput.value.trim()
  if (!code) return
  boundReferral.value = code.slice(-6)
  referralInput.value = ''
  showReferral.value = false
  showToast(t('agentCopied'))
}

async function copy(text: string) {
  await copyText(text)
  showToast(t('agentCopied'))
}

onMounted(() => {
  // UI preview: no network calls yet.
})
</script>

<style scoped>
.agentPage {
  min-height: 100vh;
  padding: 14px 16px 32px;
  background: #1b1d26;
  color: #fff;
}
.agentTop {
  position: sticky;
  top: 0;
  z-index: 20;
}
.previewTip {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
  padding: 8px 10px;
  border: 1px solid rgba(238, 78, 115, .28);
  border-radius: 9px;
  background: rgba(238, 78, 115, .09);
  color: #f19aaf;
  font-size: 11px;
}
.heroSwipe {
  height: 158px;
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
.heroGlow {
  position: absolute;
  border-radius: 50%;
  filter: blur(2px);
  opacity: .35;
}
.heroGlow1 { width: 140px; height: 140px; right: -30px; top: -55px; background: #fff; }
.heroGlow2 { width: 90px; height: 90px; right: 70px; bottom: -60px; background: #ffd1df; }
.heroContent { position: relative; z-index: 2; max-width: 72%; }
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
.heroContent p { margin: 0; color: rgba(255, 255, 255, .78); font-size: 11px; line-height: 1.5; }
.heroDots { display: flex; gap: 5px; margin-top: 16px; }
.heroDots span { width: 5px; height: 5px; border-radius: 50%; background: rgba(255, 255, 255, .35); }
.heroDots span.active { width: 16px; border-radius: 4px; background: #fff; }
.heroOrb {
  position: absolute;
  right: 22px;
  top: 42px;
  width: 68px;
  height: 68px;
  display: grid;
  place-items: center;
  border: 1px solid rgba(255, 255, 255, .4);
  border-radius: 22px;
  background: rgba(255, 255, 255, .14);
  box-shadow: inset 0 0 24px rgba(255, 255, 255, .12), 0 10px 30px rgba(0, 0, 0, .16);
  transform: rotate(-8deg);
  backdrop-filter: blur(6px);
}
.heroOrb span { font-size: 23px; font-weight: 700; transform: rotate(8deg); }
.panel {
  margin-top: 14px;
  padding: 16px;
  border: 1px solid rgba(255, 255, 255, .055);
  border-radius: 15px;
  background: #242733;
  box-shadow: 0 8px 20px rgba(0, 0, 0, .12);
}
.apiRow { display: flex; align-items: center; font-size: 11px; }
.apiLabel { color: #9fa3b2; }
.apiValue { margin-left: 8px; color: #d8dae2; font-family: monospace; }
.referralBtn { margin-left: auto; color: #ee4e73; }
.balanceDivider { height: 1px; margin: 14px 0; background: rgba(255, 255, 255, .06); }
.balanceMain { display: flex; align-items: center; justify-content: space-between; }
.balanceLabel { color: #9fa3b2; font-size: 12px; }
.balanceValue { margin-top: 4px; font-size: 30px; font-weight: 700; letter-spacing: -.5px; }
.balanceValue span { margin-right: 3px; font-size: 17px; font-weight: 500; color: #cfd1da; }
.rechargeBtn {
  padding: 9px 22px;
  border: none;
  border-radius: 20px;
  background: linear-gradient(135deg, #f45f86, #ee4e73);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 6px 16px rgba(238, 78, 115, .28);
}
.usageHead { display: flex; align-items: center; justify-content: space-between; margin: 20px 0 12px; color: #cfd1da; font-size: 12px; }
.usageLive { display: flex; align-items: center; gap: 5px; color: #6fbf8a; font-size: 10px; }
.usageLive i { width: 5px; height: 5px; border-radius: 50%; background: #55c97a; box-shadow: 0 0 8px #55c97a; }
.statsGrid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; }
.statItem { display: flex; flex-direction: column; gap: 5px; }
.statValue { font-size: 13px; font-weight: 600; color: #fff; white-space: nowrap; }
.statLabel { font-size: 9px; color: #8f93a3; }
.sectionHead { display: flex; align-items: center; justify-content: space-between; margin-bottom: 14px; }
.sectionHead h2 { margin: 0; font-size: 15px; }
.sectionHead p { margin: 4px 0 0; color: #8f93a3; font-size: 10px; }
.sectionCount { display: grid; place-items: center; width: 24px; height: 24px; border-radius: 8px; background: rgba(238, 78, 115, .12); color: #ee4e73; font-size: 11px; }
.platformList { display: flex; flex-direction: column; gap: 10px; }
.platformCard { overflow: hidden; border: 1px solid rgba(255, 255, 255, .06); border-radius: 12px; background: #20222d; }
.platformMain { display: flex; align-items: center; padding: 13px; cursor: pointer; }
.platformIcon {
  width: 40px;
  height: 40px;
  display: grid;
  place-items: center;
  margin-right: 12px;
  border-radius: 12px;
  background: var(--platform-bg);
  color: var(--platform-color);
  font-size: 18px;
  font-weight: 700;
}
.platformInfo { display: flex; flex: 1; flex-direction: column; gap: 3px; }
.platformInfo strong { font-size: 13px; }
.platformInfo span { color: #8f93a3; font-size: 10px; }
.platformFoot {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 8px;
  border-top: 1px solid rgba(255, 255, 255, .05);
  color: #9fa3b2;
  font-size: 10px;
  cursor: pointer;
}
.gatewayGrid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
.gatewayCard {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 7px;
  padding: 13px;
  border: 1px solid rgba(255, 255, 255, .06);
  border-radius: 12px;
  background: #20222d;
  cursor: pointer;
}
.gatewayIcon { color: #ee4e73; }
.gatewayCard span { font-size: 11px; color: #cfd1da; }
.gatewayCard small { max-width: 100%; overflow: hidden; text-overflow: ellipsis; color: #777c8e; font-family: monospace; font-size: 10px; }
.footerTip { display: flex; align-items: flex-start; gap: 7px; margin: 18px 6px 0; color: #777c8e; font-size: 10px; line-height: 1.6; }
.footerTip .van-icon { flex-shrink: 0; margin-top: 1px; }
.qrPopup, .logPopup, .gatewayPopup, .rechargePopup {
  width: 300px;
  padding: 18px;
  border-radius: 16px;
  background: #2b2830;
  color: #fff;
}
.popupHead { display: flex; align-items: flex-start; justify-content: space-between; gap: 12px; }
.popupHead h3 { margin: 0; font-size: 16px; }
.popupHead p { margin: 5px 0 0; color: #a9a4b0; font-size: 10px; line-height: 1.5; }
.popupHead .van-icon { flex-shrink: 0; color: #cfcfcf; cursor: pointer; }
.qrBox {
  width: 240px;
  height: 240px;
  display: grid;
  place-items: center;
  margin: 18px auto 10px;
  overflow: hidden;
  border-radius: 12px;
  background: #fff;
}
.qrBox img { width: 100%; height: 100%; }
.demoQrTip { color: #8f8998; text-align: center; font-size: 10px; }
.logTerminal {
  height: 220px;
  margin: 16px 0;
  padding: 12px;
  overflow: auto;
  border: 1px solid rgba(255, 255, 255, .07);
  border-radius: 10px;
  background: #171921;
  color: #8fe3a8;
  font: 10px/1.8 monospace;
  white-space: pre-wrap;
}
.outlineBtn, .primaryBtn {
  width: 100%;
  padding: 10px;
  border-radius: 10px;
  font-size: 13px;
  cursor: pointer;
}
.outlineBtn { border: 1px solid rgba(255, 255, 255, .18); background: transparent; color: #fff; }
.primaryBtn { border: none; background: #ee4e73; color: #fff; font-weight: 600; }
.gatewayValue { margin: 18px 0; padding: 14px 10px; border-radius: 10px; background: #1f2029; color: #e6e3ea; font: 11px/1.6 monospace; word-break: break-all; text-align: center; }
.formLabel { margin: 16px 0 9px; color: #cfcfcf; font-size: 11px; }
.methodRow { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
.methodBtn, .amountBtn { border: 1px solid rgba(255, 255, 255, .12); border-radius: 9px; background: #24222b; color: #cfcfcf; font-size: 12px; cursor: pointer; }
.methodBtn { padding: 10px; }
.methodBtn.active, .amountBtn.active { border-color: #ee4e73; background: rgba(238, 78, 115, .12); color: #ff8ea9; }
.amountGrid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 9px; }
.amountBtn { padding: 11px 4px; }
.customAmount { margin: 12px 0 16px; padding: 10px 12px; border-radius: 9px; background: #24222b; }
</style>
