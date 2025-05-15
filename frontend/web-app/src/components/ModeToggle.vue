<template>
  <div style="padding: 10px;justify-content: center;align-items: center;">
    <div class="mode-display">
      Mode: {{ modeText }}
    </div>
    <label class="switch">
      <!--v-model is perfect for binding -->
      <!--@change is reacting on any changes from the attribute-->
      <input type="checkbox" v-model="isChecked" @change="toggleMode">
      <div class="slider" :style="{ backgroundColor: isChecked ? 'green' : 'red' }">
      </div>
    </label>
  </div>
</template>

<script>
import mqtt from 'mqtt';

export default {
  data() {
    return {
      isChecked: false,
      client: null,
      mqttTopic: 'mistermister/topic/mode',
      mqttBroker: 'wss://broker.emqx.io:8084/mqtt'
    };
  },
  computed: {
    modeText() {
      return this.isChecked ? 'Automatic' : 'Manual';
    }
  },
  mounted() {
    this.client = mqtt.connect(this.mqttBroker);
    this.client.on('connect', () => {
      console.log('Connected to MQTT');
    });
    this.client.publish(this.mqttTopic, "false");
  },
  methods: {
    toggleMode() {
      if (this.client && this.client.connected) {
        const msg = this.isChecked ? "true" : "false";
        this.client.publish(this.mqttTopic,msg);
        console.log(`MQTT Message Sent: ${msg}`);
      } else {
        console.error('MQTT Connection Lost!');
      }
    }
  }
};
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Share+Tech&family=Space+Grotesk:wght@300..700&display=swap');
.mode-display{   
  font-family: "Space Grotesk", sans-serif; 
  width: 130px;
  text-align: center;        
  font-size: 15px;
}
.switch {
  margin: 10px;
  font-size: 17px;
  position: relative;
  display: inline-block;
  width: 100px;
  height: 2em;
}

.slider {
  font-family: "Space Grotesk", sans-serif;
  font-weight: 600;
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #fff;
  color: #000;
  font-weight: 600;
  border-radius: 30px;
  display: flex;
  justify-content: space-around;
  align-items: center;
  transition: .4s;
}

.slider:before {
  position: absolute;
  content: "OFF";
  height: 90%;
  width: 48%;
  left: 2%;
  border-radius: 20px;
  background-color: white;
  color: red;
  display: grid;
  align-content: center;
  justify-content: center;
  box-shadow: 0 1px 1px 0 rgba(0, 0, 0, 0.2),
              0 2px 4px 0 rgba(0, 0, 0, 0.2),
              0 -1px 0 0 rgba(0, 0, 0, 0.1) inset,
              0 -1.31em 1.31em -1.31em rgba(0, 0, 0, 0.3) inset,
              0 0 1px 0 rgba(0, 0, 0, 0.1);
  text-shadow: 0 -1px 0 rgba(0, 0, 0, 0.15);
  transition: .4s;
}

.slider:after {
  position: absolute;
  top: -7px;
  left: -7px;
  right: -7px;
  bottom: -7px;
  border-radius: 1.71em;
  background-image: linear-gradient(0deg, rgba(0, 0, 0, 0.06), rgba(0, 0, 0, 0.1));
  z-index: -1;
}

.switch input:checked + .slider {
  background-color: #21f3a3;
  color: #fff;
}

.switch input:checked + .slider:before {
  content: "ON";
  transform: translateX(100%);
  color: #16bb7c;
}

.switch input {
  display: none;
}
</style>
