<template>
  <div class="layout">
    <main class="layout__main">
      <router-view v-slot="{ Component }">
        <keep-alive include="HomeView">
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </main>
  </div>
</template>

<style scoped>
.layout {
  min-height: 100vh;
}
.layout__main {
  min-height: 100vh;
}
</style>
