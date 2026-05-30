<script setup>
import { useRoute, useRouter } from 'vue-router'
import { computed } from 'vue'

const route = useRoute()
const router = useRouter()
const active = computed(() => route.path)

const navigate = (path) => router.push(path)
</script>

<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="brand">☕ 时光咖啡 · 座位预约</div>
      <el-menu
        mode="horizontal"
        :default-active="active"
        class="nav"
        @select="navigate"
        background-color="transparent"
        text-color="#fff"
        active-text-color="#ffd04b"
      >
        <el-menu-item index="/seats">座位预约</el-menu-item>
        <el-menu-item index="/my">我的预约</el-menu-item>
      </el-menu>
      <div class="user">当前用户：访客001</div>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
  </el-container>
</template>

<style scoped>
.layout {
  height: 100vh;
}
.header {
  display: flex;
  align-items: center;
  background: linear-gradient(90deg, #6f4e37, #a47148);
  color: #fff;
  padding: 0 24px;
}
.brand {
  font-size: 20px;
  font-weight: 600;
  margin-right: 32px;
  letter-spacing: 1px;
}
.nav {
  flex: 1;
  border-bottom: none !important;
}
.user {
  opacity: 0.85;
  font-size: 14px;
}
.main {
  background: #f5f7fa;
  padding: 20px;
}
</style>
