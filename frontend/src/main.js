import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

import App from './App.vue'
import router from './router'
import pinia from './store'
import './assets/styles/global.css'

const app = createApp(App)

// 使用 Element Plus 并设置中文
app.use(ElementPlus, {
  locale: zhCn
})

// 使用 Pinia 状态管理
app.use(pinia)

// 使用路由
app.use(router)

// 挂载应用
app.mount('#app')
