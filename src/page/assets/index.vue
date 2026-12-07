<template>
  <div class="page page--nav">
    <van-nav-bar :title="t('assets')" left-arrow @click-left="$router.back()" />

    <van-pull-refresh v-model="refreshing" @refresh="load">
      <div v-if="assets.length" class="asset-list">
        <div v-for="a in assets" :key="a.asset_id" class="card asset">
          <span class="asset-badge" :style="{ background: colorOf(a.name) }">{{ initial(a.name) }}</span>
          <div class="asset__meta">
            <b>{{ a.name }}</b>
            <p class="muted num">{{ shortId(a.asset_id) }}</p>
          </div>
          <div class="asset__right">
            <span class="num asset__amount">
              {{ a.balance_display.toLocaleString(undefined, { maximumFractionDigits: 2 }) }}
            </span>
            <span class="muted">{{ a.name }}</span>
          </div>
        </div>
      </div>
      <van-empty v-else-if="!loading" :description="t('noData')" />
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { onActivated, onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { api, errText } from '@/api'
import type { AssetBalanceItem } from '@/api/types'
import { useDeviceStore } from '@/stores/device'
import { showToast } from 'vant'
import { assetColor, assetInitial } from '@/utils/device'

const { t } = useI18n()
const deviceStore = useDeviceStore()

const assets = ref<AssetBalanceItem[]>([])
const loading = ref(false)
const refreshing = ref(false)

const colorOf = (name: string) => assetColor(name)
const initial = (name: string) => assetInitial(name)

function shortId(id: string): string {
  return id.length > 16 ? `${id.slice(0, 8)}…${id.slice(-6)}` : id
}

async function load() {
  if (!deviceStore.device) return
  loading.value = true
  try {
    assets.value = await api.assetBalance({
      mc: deviceStore.device.mc,
      pubkey: deviceStore.device.pubkey || undefined,
    })
  } catch (e) {
    showToast(errText(e))
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

onMounted(load)
onActivated(load)
</script>

<style scoped>
.asset {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
}
.asset-badge {
  width: 42px;
  height: 42px;
  border-radius: 13px;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.asset__meta {
  flex: 1;
  min-width: 0;
}
.asset__meta b {
  font-size: 15px;
}
.asset__meta p {
  margin: 4px 0 0;
}
.asset__right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
}
.asset__amount {
  font-size: 17px;
  font-weight: 600;
}
</style>
