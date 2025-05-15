<script setup>
import { ref } from "vue";
import mqtt from "mqtt";

// Create reactive variables. Reactive variable updates the UI automatically when the value of the variable changes.
const humidity = ref("");
const message = ref("");
const messageType = ref("");

// Publish via 8083 port but subscribe on 1883 port. Port 1883 is for standalone MQTT clients (like our Wio Terminal).
// Port 8083 is for MQTT over WebSockets. Under the hood, both ports use a different protocol.
const mqttClient = mqtt.connect("ws://broker.emqx.io:8083/mqtt");

function updateHumidity() {
  // Convert humidity's value to a number for comparison.
  const humidityValue = Number(humidity.value);

  if (0 <= humidityValue && humidityValue <= 100) {
    message.value = "The desired humidity is set to " + humidityValue + "%";
    messageType.value = "success";
    // Convert the number to string to fit the MQTT message format.
    mqttClient.publish("mistermister/topic/desired", humidityValue.toString());
  } else {
    message.value = "The update on desired humidity failed, please try again!";
    messageType.value = "fail";
  }
}
</script>

<template>
  <div class="desired-humidity-card">
    <h3>Please enter the desired humidity:</h3>
    <div class="input-row">
      <!-- v-model connects the input to the reactive variable -->
      <input type="number" v-model="humidity" placeholder="0-100" />
      <button @click="updateHumidity">Enter</button>
    </div>
    <p class="message" :class="messageType">{{ message }}</p>
  </div>
</template>

<!-- Scoped style only affects the current component -->
<style scoped>
.desired-humidity-card {
  height: 100px;
  min-width: 420px;
  max-width: 500px;
  margin: 20px;
  box-shadow: -10px 10px 16px rgba(0, 0, 0, 0.2);
  border: 2px solid var(--color-black);
  border-radius: 12px;     /* Bend border in corners */
  background-color: var(--color-silver);
  color: var(--color-black);
  display: flex;
  flex-direction: column;   /* Stack elements vertically */
  flex: 1;
}

.input-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 5px;
  gap: 10px; /* A small margin between the input field and the button */
}

h3 {
  text-align: center;
  margin-top: 5px;
  font-weight: 250;
}

.message {
  text-align: center;
  margin-top: 5px;
}

.message.success {
  color: dodgerblue;
  font-size: medium;
}

.message.fail {
  color: red;
  font-size: medium;
}
</style>
