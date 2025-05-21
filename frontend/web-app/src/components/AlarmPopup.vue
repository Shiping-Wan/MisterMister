<script>
import mqtt from 'mqtt';
  export default {
  data() {
    return {
      humidity: null,
      boundary: null,
      client: null
    };
  },
  mounted() {
    // Connect to EMQX WebSocket endpoint
    this.client = mqtt.connect('wss://broker.emqx.io:8084/mqtt');

    this.client.on('connect', () => {
      console.log('Connected to EMQX');

      // Subscribe to your topics
      this.client.subscribe('mistermister/topic/humidity', (err) => {
        if (!err) console.log('Subscribed to humidity');
      });
      this.client.subscribe('mistermister/topic/boundary', (err) => {
        if (!err) console.log('Subscribed to boundary');
      });
    });

    this.client.on('message', (topic, message) => {
      const value = parseFloat(message.toString());
      
      if (topic === 'mistermister/topic/humidity') {
        this.humidity = value;
      } else if (topic === 'mistermister/topic/boundary') {
        this.boundary = value;
      }
    });
  },
  beforeUnmount() {
    if (this.client) this.client.end();
  }
};
</script>
<!-- Humidity and Boundary Display -->
<template>
  <!-- Warning Block with transition -->
  <div class="banner">
    <transition name="slide-fade">
      <!-- To make the banner appears, disappears, or change -->
      <div v-if="humidity < boundary" class="warning-block"> Humidity is Low!</div>
    </transition>
  </div>
</template>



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
