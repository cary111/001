<template>
  <div id="app">
    <nav class="navbar navbar-expand-lg mb-4">
      <div class="container">
        <router-link class="navbar-brand d-flex align-items-center" to="/">
          <span class="brand-icon">🛸</span>
          <span class="brand-text">无人机信息管理系统</span>
        </router-link>
        <div class="navbar-text text-light opacity-75 small">
          后台管理 v1.0
        </div>
      </div>
    </nav>
    <div class="container">
      <router-view />
    </div>
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
/* ===== 全局重置 ===== */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  background: #f0f2f5;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, 'Noto Sans SC', sans-serif;
  -webkit-font-smoothing: antialiased;
  min-height: 100vh;
}

#app {
  min-height: 100vh;
}

/* ===== 导航栏 ===== */
.navbar {
  background: linear-gradient(135deg, #1e1b4b 0%, #312e81 50%, #3730a3 100%);
  padding: 14px 0;
  box-shadow: 0 4px 20px rgba(30, 27, 75, 0.3);
}

.navbar-brand {
  text-decoration: none;
}

.brand-icon {
  font-size: 28px;
  margin-right: 10px;
}

.brand-text {
  color: #fff;
  font-weight: 700;
  font-size: 18px;
  letter-spacing: 0.5px;
}

.navbar-text {
  color: rgba(255, 255, 255, 0.7) !important;
}
</style>