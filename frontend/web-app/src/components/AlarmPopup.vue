<template>
  <!-- Warning Block with transition -->
  <div class="banner">
    <transition name="slide-fade">
      <!-- To make the banner appears, disappears, or change -->
      <div v-if="store.humidity < store.lowerBoundary" class="warning-block">Humidity is Low!</div>
    </transition>
  </div>
</template>

<script>
import { store } from '@/store/store'

  export default {
  setup() {
    return { store }
  },
  data() {
    return {
      humidity: null,
      boundary: null,
      client: null,
    }
  }
};
</script>

<!-- Only apply this style to elements in this Vue component. Don’t affect other components. -->
<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Share+Tech&family=Space+Grotesk:wght@300..700&display=swap');

/* Animation classes for transition */
.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: all 0.5s ease;
}
.slide-fade-enter-from,
.slide-fade-leave-to {
  opacity: 0;
  transform: translateX(100%);
}
.slide-fade-enter-to,
.slide-fade-leave-from {
  opacity: 1;
  transform: translateX(0);
}

/* Warning Block Style */
.warning-block {
  font-family: 'Space Grotesk', sans-serif;
  position: fixed;
  top: 10px;
  right: 10px;
  background-color: red;
  color: white;
  padding: 10px 100px;
  border-radius: 5px;
  font-weight: bold;
  font-size: 14px;
  overflow: hidden;
}

/* Data Display Block */
.data-display {
  margin-top: 20px;
  padding: 10px;
  background-color: #333;
  border-radius: 5px;
}

.data-display p {
  margin: 5px 0;
  font-size: 16px;
}
.banner {
  -webkit-user-select: none;
}
</style>
