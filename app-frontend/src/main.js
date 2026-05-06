import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'

Vue.use(ElementUI)
Vue.config.productionTip = false

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')

// 应用启动时检查用户登录状态
store.dispatch('auth/checkAuth').then(user => {
  if (user) {
    console.log('用户已登录:', user);
  } else {
    console.log('用户未登录');
  }
}).catch(error => {
  console.error('检查登录状态失败:', error);
});
