<template>
  <!-- 顶部(复刻旧 App TopTitle mode1,旧版标题"地址管理") -->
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
    <span class="title_text">{{ t('addressMgr') }}</span>
    <div class="rightLattice"></div>
  </header>

  <div class="dialogContent">
    <!-- 说明卡(复刻旧 App introduce) -->
    <div class="introduce">
      <div class="introduceAlone">
        <div class="punctuation"><span></span></div>
        <div class="introduceText">
          {{ t('addrIntro1a') }}<span>{{ t('addrIntro1b') }}</span>{{ t('addrIntro1c') }}
        </div>
      </div>
      <div class="introduceAlone">
        <div class="punctuation"><span></span></div>
        <div class="introduceText">{{ t('addrIntro2') }}</div>
      </div>
    </div>

    <!-- 主根地址(Taproot) -->
    <div class="addressTitle">{{ t('addrTypeTaproot') }}</div>
    <div class="addressBox" @click="generate('p2tr')">
      <div class="addressBox_Text" :class="{ placeholder: !gen.p2tr }">{{ gen.p2tr || t('addrTapToGen') }}</div>
      <div class="format">{{ ADDR_PATHS.p2tr }}</div>
    </div>

    <!-- 隔离见证地址 -->
    <div class="addressTitle">{{ t('addrTypeP2wkh') }}</div>
    <div class="addressBox" @click="generate('p2wkh')">
      <div class="addressBox_Text" :class="{ placeholder: !gen.p2wkh }">{{ gen.p2wkh || t('addrTapToGen') }}</div>
      <div class="format">{{ ADDR_PATHS.p2wkh }}</div>
    </div>

    <!-- 嵌套隔离见证地址 -->
    <div class="addressTitle">{{ t('addrTypeNp2wkh') }}</div>
    <div class="addressBox" @click="generate('np2wkh')">
      <div class="addressBox_Text" :class="{ placeholder: !gen.np2wkh }">{{ gen.np2wkh || t('addrTapToGen') }}</div>
      <div class="format">{{ ADDR_PATHS.np2wkh }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useDeviceStore } from '@/stores/device'
import { ADDR_PATHS, fakeBtcAddr, saveExtraAddr } from '@/utils/device'

defineOptions({ name: 'NewAddressView' })

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const deviceStore = useDeviceStore()

// 页面内已生成的示例地址(每类一条)
const gen = reactive<{ p2tr: string; p2wkh: string; np2wkh: string }>({
  p2tr: '',
  p2wkh: '',
  np2wkh: '',
})

// 点击地址框:BTC 提示开发中不真生成;LNT 生成假地址并加入地址列表
function generate(kind: 'p2tr' | 'p2wkh' | 'np2wkh') {
  const asset = (route.query.asset as string) || 'lnt'
  if (asset === 'btc') {
    showToast(t('devFeature'))
    return
  }
  const mc = deviceStore.device?.mc || ''
  if (!mc) return
  const addr = fakeBtcAddr(mc, Date.now() % 100000, kind)
  saveExtraAddr(mc, { address: addr, path: ADDR_PATHS[kind] })
  gen[kind] = addr
  showToast(t('addrGenerated'))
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

/* ===== 新增地址(复刻旧 App newAddress) ===== */
.dialogContent {
  width: 100%;
  display: flex;
  align-items: center;
  flex-direction: column;
  padding-bottom: 40px;
}
.introduce {
  width: 360px;
  max-width: calc(100vw - 30px);
  display: flex;
  padding: 10px 0;
  margin-top: 20px;
  border-radius: 6px;
  align-items: center;
  background: #232223;
  flex-direction: column;
  justify-content: center;
}
.introduceAlone {
  width: 340px;
  max-width: calc(100vw - 50px);
  display: flex;
  margin-top: 3px;
}
.introduceAlone:first-child {
  margin-top: 0;
}
.punctuation {
  width: 6px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.punctuation span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background-color: #e54c70;
}
.introduceText {
  width: 330px;
  color: #fff;
  font-size: 13px;
  font-weight: 400;
  line-height: 22px;
  margin-left: 9px;
  letter-spacing: -0.408px;
}
.introduceText span {
  color: #e54c70;
  font-size: 16px;
  font-weight: 600;
  line-height: 22px;
}
.addressTitle {
  width: 360px;
  max-width: calc(100vw - 30px);
  color: #e54c70;
  font-size: 15px;
  font-weight: 600;
  line-height: 22px;
  margin-top: 20px;
  letter-spacing: -0.408px;
}
.addressBox {
  width: 360px;
  max-width: calc(100vw - 30px);
  display: flex;
  cursor: pointer;
  margin-top: 8px;
  border-radius: 6px;
  align-items: center;
  background: #232223;
  padding: 13px 0 22px 0;
  flex-direction: column;
}
.addressBox:active {
  opacity: 0.85;
}
.addressBox_Text {
  width: 341px;
  max-width: calc(100vw - 50px);
  color: #fff;
  font-size: 15px;
  font-weight: 400;
  line-height: 22px;
  letter-spacing: -0.408px;
  word-break: break-all;
}
.addressBox_Text.placeholder {
  color: #9f9f9f;
}
.format {
  width: 341px;
  max-width: calc(100vw - 50px);
  margin-top: 3px;
  color: #9f9f9f;
  font-size: 15px;
  font-weight: 400;
  line-height: 22px;
  letter-spacing: -0.408px;
}
</style>
