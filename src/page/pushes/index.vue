<template>
  <div class="page page--nav">
    <van-nav-bar :title="t('pushes')" left-arrow @click-left="$router.back()" />

    <van-pull-refresh v-model="refreshing" @refresh="load">
      <template v-if="groups.length">
        <div v-for="g in groups" :key="g.key" class="push-group">
          <div class="section-title"><span>{{ g.label }}</span></div>
          <div class="card push-list">
            <div v-for="p in g.items" :key="p.id" class="push">
              <span class="push__icon">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor"
                  stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M12 4v14M6 12l6 6 6-6" />
                </svg>
              </span>
              <div class="push__body">
                <b class="num">+{{ (p.amount_sats / 1_000_000).toFixed(2) }}</b>
                <p>{{ formatTime(p.created_at).slice(11) }}</p>
              </div>
              <span class="push__no num">#{{ p.id }}</span>
            </div>
          </div>
        </div>
      </template>
      <van-empty v-else-if="!loading" :description="t('noData')" />
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { computed, onActivated, onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { showToast } from 'vant'
import { api, errText } from '@/api'
import type { PushRecord } from '@/api/types'
import { useDeviceStore } from '@/stores/device'
import { formatTime, dateKey } from '@/utils/device'

const { t } = useI18n()
const deviceStore = useDeviceStore()

const pushes = ref<PushRecord[]>([])
const loading = ref(false)
const refreshing = ref(false)

interface Group {
  key: string
  label: string
  items: PushRecord[]
}

const groups = computed<Group[]>(() => {
  const map = new Map<string, PushRecord[]>()
  for (const p of pushes.value) {
    const k = dateKey(p.created_at) || '-'
    if (!map.has(k)) map.set(k, [])
    map.get(k)!.push(p)
  }
  const today = dateKey(new Date().toISOString())
  return Array.from(map.entries()).map(([key, items]) => ({
    key,
    label: key === today ? t('today') : key,
    items,
  }))
})

async function load() {
  if (!deviceStore.device) return
  loading.value = true
  try {
    const r = await api.devicePushes({
      mc: deviceStore.device.mc,
      pubkey: deviceStore.device.pubkey || undefined,
    })
    pushes.value = (r.pushes || []).slice().reverse()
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
.push-list {
  padding: 4px 16px;
}
.push {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-top: 1px solid var(--fb-divider);
}
.push:first-child {
  border-top: none;
}
.push__icon {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: rgba(16, 185, 129, 0.12);
  color: var(--fb-success);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.push__body {
  flex: 1;
  min-width: 0;
}
.push__body b {
  font-size: 15px;
  color: var(--fb-success);
}
.push__body p {
  margin: 3px 0 0;
  font-size: 12px;
  color: var(--fb-text-2);
}
.push__no {
  font-size: 11px;
  color: var(--fb-text-3);
}
</style>
