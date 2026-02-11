<template>
  <div class="test-container">
    <h1>Vue 3 测试页面</h1>
    <p>如果你能看到这个页面，说明 Vue 已经正常工作了！</p>
    <p>当前时间: {{ currentTime }}</p>
    <button @click="updateTime">更新时间</button>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const currentTime = ref(new Date().toLocaleString())

const updateTime = () => {
  currentTime.value = new Date().toLocaleString()
}
</script>

<style scoped>
.test-container {
  padding: 40px;
  font-family: Arial, sans-serif;
}

h1 {
  color: #0071E3;
}

button {
  padding: 10px 20px;
  background: #0071E3;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  margin-top: 20px;
}

button:hover {
  opacity: 0.9;
}
</style>
