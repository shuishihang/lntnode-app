import { createRouter, createWebHashHistory } from 'vue-router'
import { useDeviceStore } from '@/stores/device'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/page/login/index.vue'),
    },
    {
      path: '/',
      component: () => import('@/components/Layout.vue'),
      children: [
        { path: '', redirect: '/home' },
        { path: 'home', name: 'home', component: () => import('@/page/home/index.vue') },
        { path: 'agent', name: 'agent', component: () => import('@/page/agent/index.vue') },
        { path: 'btc', name: 'btc', component: () => import('@/page/btc/index.vue') },
        { path: 'assets', name: 'assets', component: () => import('@/page/assets/index.vue') },
        { path: 'pushes', name: 'pushes', component: () => import('@/page/pushes/index.vue') },
        { path: 'setup', name: 'setup', component: () => import('@/page/setup/index.vue') },
      ],
    },
    {
      path: '/account',
      name: 'account',
      component: () => import('@/page/account/index.vue'),
    },
    {
      path: '/devicesetup',
      name: 'devicesetup',
      component: () => import('@/page/devicesetup/index.vue'),
    },
    {
      path: '/asset',
      name: 'asset',
      component: () => import('@/page/asset/index.vue'),
    },
    {
      path: '/receive',
      name: 'receive',
      component: () => import('@/page/receive/index.vue'),
    },
    {
      path: '/new-address',
      name: 'newAddress',
      component: () => import('@/page/new-address/index.vue'),
    },
    {
      path: '/send',
      name: 'send',
      component: () => import('@/page/send/index.vue'),
    },
  ],
  scrollBehavior() {
    return { top: 0 }
  },
})

router.beforeEach((to) => {
  const device = useDeviceStore()
  // 首页(账号列表)与登录(扫码绑定)、设置始终可达;其余页面需要已绑定设备
  const publicNames = ['home', 'login', 'setup']
  if (!publicNames.includes(String(to.name)) && !device.bound) {
    return { name: 'home' }
  }
  // 已绑定设备也允许进入 login 页——首页加号添加第二台设备就是走这里
  return true
})

export default router
