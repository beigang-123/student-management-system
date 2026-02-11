<template>
  <div id="main-layout">
    <Sidebar />
    <router-view />
  </div>
</template>

<script setup>
import Sidebar from '../components/Sidebar.vue'
</script>

<style scoped>
#main-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}
</style>
