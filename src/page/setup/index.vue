<template>
  <div class="page page--nav">
    <van-nav-bar :title="t('settings')" left-arrow @click-left="$router.back()" />

    <!-- 设备 -->
    <div v-if="deviceStore.device">
      <div class="section-title"><span>{{ t('deviceStatus') }}</span></div>
      <div class="card setup__group">
        <van-cell :title="t('devName')" :value="deviceStore.device.name || '-'" is-link @click="editingName = true" />
        <van-cell :title="t('mc')" :value="deviceStore.device.mc" class="num" />
        <van-cell :title="t('alias')" :value="deviceStore.device.alias || '-'" />
        <van-cell :title="t('pubkey')" :value="shortPub" class="num setup__pub" />
      </div>
    </div>

    <!-- 安全 -->
    <div v-if="deviceStore.device && deviceStore.device.pwdHash">
      <div class="section-title"><span>{{ t('setPwd') }}</span></div>
      <div class="card setup__group">
        <van-cell :title="t('changePwd')" is-link @click="showPwdEdit = true" />
      </div>
    </div>

    <!-- 通用 -->
    <div class="section-title"><span>{{ t('general') }}</span></div>
    <div class="card setup__group">
      <van-cell :title="t('language')" :value="lang === 'zh-CN' ? '简体中文' : 'English'" is-link @click="showLang = true" />
    </div>

    <div class="section-title"><span>{{ t('about') }}</span></div>
    <div class="card setup__group">
      <van-cell :title="t('version')" :value="appVersion" />
    </div>

    <div v-if="deviceStore.device" class="setup__unbind">
      <van-button type="danger" size="small" round plain @click="onUnbind">
        {{ t('unbind') }}
      </van-button>
    </div>

    <!-- 设备名称编辑 -->
    <van-dialog v-model:show="editingName" :title="t('devName')" show-cancel-button @confirm="saveName">
      <div class="setup__dialog">
        <van-field v-model="nameInput" :placeholder="t('devNamePh')" clearable />
      </div>
    </van-dialog>

    <!-- 修改密码 -->
    <van-popup v-model:show="showPwdEdit" round position="bottom" class="setup__popup">
      <div class="setup__popup-body">
        <h3 class="card-title">{{ t('changePwd') }}</h3>
        <van-field v-model="oldPwd" type="password" :label="t('oldPwd')" :placeholder="t('oldPwdPh')" />
        <van-field v-model="newPwd" type="password" :label="t('newPwd')" :placeholder="t('pwdPh')" />
        <van-field v-model="newPwd2" type="password" :label="t('pwdConfirm')" :placeholder="t('pwdConfirmPh')" />
        <van-button round block type="primary" class="setup__popup-btn" @click="changePwd">{{ t('save') }}</van-button>
      </div>
    </van-popup>

    <!-- 语言 -->
    <van-popup v-model:show="showLang" round position="bottom" class="setup__popup">
      <div class="setup__popup-body">
        <van-cell title="简体中文" clickable @click="setLang('zh-CN')">
          <template #right-icon><van-icon v-if="lang === 'zh-CN'" name="success" color="var(--fb-primary)" /></template>
        </van-cell>
        <van-cell title="English" clickable @click="setLang('en')">
          <template #right-icon><van-icon v-if="lang === 'en'" name="success" color="var(--fb-primary)" /></template>
        </van-cell>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { showConfirmDialog, showToast } from 'vant'
import { useDeviceStore } from '@/stores/device'

const { t, locale } = useI18n()
const router = useRouter()
const deviceStore = useDeviceStore()

// App version baked at build time by apk-release.sh (from build.gradle
// versionName); always matches the installed APK/web bundle.
const appVersion = (import.meta.env.VITE_APP_VERSION as string) || '2.2'

const nameInput = ref(deviceStore.device?.name || deviceStore.device?.alias || '')
const editingName = ref(false)
const showPwdEdit = ref(false)
const showLang = ref(false)
const lang = ref(localStorage.getItem('fb_lang') || 'zh-CN')

const oldPwd = ref('')
const newPwd = ref('')
const newPwd2 = ref('')

const shortPub = computed(() => {
  const k = deviceStore.device?.pubkey || ''
  return k.length > 24 ? `${k.slice(0, 12)}…${k.slice(-8)}` : k || '-'
})

function saveName() {
  if (!deviceStore.device) return
  const name = nameInput.value.trim()
  if (!name) return
  deviceStore.bind({ ...deviceStore.device, name })
  showToast(t('saved'))
}

async function changePwd() {
  const mc = deviceStore.device?.mc
  if (!mc) return
  if (!(await deviceStore.verifyPwd(mc, oldPwd.value))) {
    showToast(t('pwdWrong'))
    return
  }
  if (newPwd.value.length < 8) {
    showToast(t('pwdTooShort'))
    return
  }
  if (newPwd.value !== newPwd2.value) {
    showToast(t('pwdMismatch'))
    return
  }
  await deviceStore.setPwd(mc, newPwd.value)
  oldPwd.value = newPwd.value = newPwd2.value = ''
  showPwdEdit.value = false
  showToast(t('saved'))
}

function setLang(v: string) {
  lang.value = v
  locale.value = v
  localStorage.setItem('fb_lang', v)
  showLang.value = false
}

async function onUnbind() {
  try {
    await showConfirmDialog({ title: t('unbind'), message: t('unbindConfirm') })
  } catch {
    return
  }
  deviceStore.unbind()
  // 回到账号列表页;列表为空时用 + 按钮添加设备
  router.replace({ name: 'home' })
}

onMounted(() => {
  lang.value = localStorage.getItem('fb_lang') || 'zh-CN'
  nameInput.value = deviceStore.device?.name || deviceStore.device?.alias || ''
})
</script>

<style scoped>
.setup__group {
  padding: 0;
  overflow: hidden;
}
.setup__group :deep(.van-cell) {
  font-size: 14px;
  padding: 13px 16px;
}
.setup__group :deep(.van-cell)::after {
  left: 16px;
}
.setup__pub :deep(.van-cell__title) {
  flex: 2.4;
}
.setup__pub :deep(.van-cell__value) {
  font-size: 12px;
}
.setup__unbind {
  margin: 24px 0 12px;
  text-align: center;
}
.setup__dialog {
  padding: 16px;
}
.setup__popup {
  padding-bottom: env(safe-area-inset-bottom);
}
.setup__popup-body {
  padding: 20px 6px calc(20px + env(safe-area-inset-bottom));
}
.setup__popup-body .card-title {
  padding: 0 10px;
}
.setup__popup-btn {
  margin: 18px 16px 0;
  width: calc(100% - 32px);
}
.setup__cur {
  padding: 8px 16px 0;
  margin: 0;
}
</style>
