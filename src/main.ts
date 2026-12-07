import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPersist from 'pinia-plugin-persistedstate'
import Vant from 'vant'
import App from './App.vue'
import router from './router'
import { i18n } from './i18n'
import 'vant/lib/index.css'
import './styles/global.css'

const app = createApp(App)
const pinia = createPinia()
pinia.use(piniaPersist)

app.use(pinia).use(router).use(i18n).use(Vant)
app.mount('#app')
