<template>
  <div class="dsetup">
    <van-nav-bar
      :title="t('nodeSetup')"
      left-arrow
      fixed
      placeholder
      safe-area-inset-top
      class="dsetup__nav"
      @click-left="router.back()"
    />

    <div class="dsetup__body" v-if="dev">
      <!-- 节点ID -->
      <div class="dsetup__row">
        <span class="dsetup__label">{{ t('nodeId') }}</span>
        <span class="dsetup__value num">{{ dev.mc }}</span>
      </div>

      <!-- 节点名称 -->
      <div class="dsetup__row" @click="openRename">
        <span class="dsetup__label">{{ t('nodeName') }}</span>
        <span class="dsetup__value">{{ dev.name || '-' }}</span>
        <van-icon name="arrow" class="dsetup__arrow" />
      </div>

      <!-- 远程调试 -->
      <div class="dsetup__row">
        <span class="dsetup__label">{{ t('remoteDebug') }}</span>
        <van-switch
          :model-value="dev.remoteEnabled ?? false"
          size="24px"
          @update:model-value="onRemoteToggle"
        />
      </div>

      <!-- 重启节点 -->
      <div class="dsetup__row" @click="onRestart">
        <span class="dsetup__label">{{ t('restartNode') }}</span>
        <van-icon name="arrow" class="dsetup__arrow" />
      </div>

      <!-- 版本(内部可见) -->
      <div class="dsetup__row">
        <span class="dsetup__label">{{ t('version') }}</span>
        <span class="dsetup__value">v{{ appVersion }}</span>
      </div>

      <!-- 删除节点:底部通栏实心红 -->
      <div class="dsetup__footer">
        <button class="dsetup__delete" @click="onDelete">{{ t('deleteNode') }}</button>
      </div>
    </div>

    <div v-else-if="!loadingStore" class="devicesetup__empty">{{ t('notBound') }}</div>

    <!-- 改名弹窗 -->
    <van-dialog
      v-model:show="showRename"
      :title="t('nodeName')"
      show-cancel-button
      @confirm="saveName"
    >
      <div class="dsetup__dialog">
        <van-field v-model="nameInput" :placeholder="t('devNamePh')" clearable />
      </div>
    </van-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { showConfirmDialog, showToast } from 'vant'
import { useDeviceStore } from '@/stores/device'

defineOptions({ name: 'DeviceSetupView' })

// App 版本号,构建时由 apk-release.sh 从 build.gradle versionName 烘焙进来
const appVersion = (import.meta.env.VITE_APP_VERSION as string) || '2.2'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const deviceStore = useDeviceStore()

const loadingStore = ref(true)
const showRename = ref(false)
const nameInput = ref('')

// 支持 ?mc=xxx:从首页"···"或账号页右上角进入
const dev = computed(() => {
  const mc = typeof route.query.mc === 'string' ? route.query.mc : ''
  if (mc) return deviceStore.devices.find((d) => d.mc === mc) || null
  return deviceStore.device
})

watch(
  () => route.query.mc,
  () => {
    loadingStore.value = false
    nameInput.value = dev.value?.name || ''
  },
  { immediate: true },
)

function openRename() {
  nameInput.value = dev.value?.name || ''
  showRename.value = true
}

function saveName() {
  if (!dev.value) return
  const name = nameInput.value.trim()
  if (!name) return
  deviceStore.rename(dev.value.mc, name)
  showToast(t('saved'))
}

// 远程调试:与旧 App 一致,切换前弹确认框
async function onRemoteToggle(v: boolean) {
  if (!dev.value) return
  try {
    await showConfirmDialog({
      message: v ? t('confirmOpenRemote') : t('confirmCloseRemote'),
    })
  } catch {
    return // 取消:保持原状态
  }
  deviceStore.setRemote(dev.value.mc, v)
  showToast(v ? t('remoteOn') : t('remoteOff'))
}

function onRestart() {
  showToast(t('restartSent'))
}

async function onDelete() {
  if (!dev.value) return
  try {
    await showConfirmDialog({
      title: t('deleteNode'),
      message: t('deleteConfirmMsg', { name: dev.value.name || dev.value.mc }),
    })
  } catch {
    return
  }
  deviceStore.unbind(dev.value.mc)
  showToast(t('deleted'))
  // 回账号列表;列表为空时用 + 按钮添加设备
  router.replace({ name: 'home' })
}
</script>

<style scoped>
.dsetup {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.dsetup__nav {
  --van-nav-bar-background: var(--fb-card);
  --van-nav-bar-title-text-color: #fff;
  --van-nav-bar-icon-color: #fff;
}
.dsetup__body {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 14px 0 20px;
}

/* 每行独立一条,行间留缝(仿旧 App) */
.dsetup__row {
  display: flex;
  align-items: center;
  background: var(--fb-card);
  box-shadow: var(--fb-shadow);
  padding: 26px 18px;
  margin-bottom: 14px;
  cursor: pointer;
}
.dsetup__row:active {
  opacity: 0.85;
}
.dsetup__label {
  flex: 1;
  font-size: 15px;
  font-weight: 600;
  color: var(--fb-text);
}
.dsetup__value {
  font-size: 15px;
  font-weight: 600;
  color: var(--fb-text);
  max-width: 55%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.dsetup__arrow {
  margin-left: 8px;
  color: var(--fb-text-3);
  font-size: 15px;
}

/* 删除节点:贴底通栏实心红按钮 */
.dsetup__footer {
  margin-top: auto;
  padding: 24px 16px 0;
}
.dsetup__delete {
  width: 100%;
  height: 46px;
  border: none;
  border-radius: 10px;
  background: #ee4e73;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
  cursor: pointer;
}
.dsetup__delete:active {
  opacity: 0.85;
}

.dsetup__dialog {
  padding: 16px;
}

.devicesetup__empty {
  padding: 46px 0;
  text-align: center;
  font-size: 13px;
  color: var(--fb-text-3);
}
</style>
