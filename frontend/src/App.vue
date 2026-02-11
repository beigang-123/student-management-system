<template>
  <router-view />
</template>

<script setup>
</script>

<style>
:root {
  /* Apple Color Palette */
  --bg-body: #F5F5F7;
  --bg-card: #FFFFFF;
  --primary: #0071E3;
  --primary-hover: #0077ED;
  --text-main: #1D1D1F;
  --text-secondary: #86868B;
  --border-color: #D2D2D7;
  --success: #34C759;
  --warning: #FF9F0A;
  --danger: #FF3B30;

  /* Spacing & Radius */
  --radius-l: 18px;
  --radius-m: 12px;
  --radius-s: 8px;
  --shadow: 0 4px 20px rgba(0,0,0,0.04);
}

* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Text", "Helvetica Neue", sans-serif;
  background-color: var(--bg-body);
  color: var(--text-main);
  -webkit-font-smoothing: antialiased;
}

#app {
  min-height: 100vh;
}
</style>
