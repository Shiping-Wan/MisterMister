<template>
  <!-- Direct style for easier visibility -->
  <div style="padding: 5px; justify-content: center; align-items: center">
    <!-- Shows the value of BoundaryText -->
    <div class="boundary-display">Please enter the desired boundary: {{ BoundaryText }}</div>

    <div class="input-bar">
      <!-- Input box for typing numbers (0–100) -->
      <input v-model="assignedValue" type="number" placeholder="0-100" @input="validateInput" />

      <!-- Button sends data -->
      <!-- :disabled="!isValid" is a Vue way to bind
         "!isValid" means true when isValid is false.
         So, the button will be disabled (unclickable) when isValid is false. 
         And the button will be enabled (clickable) only when isValid is true. -->
      <button @click="assignValue" :disabled="!isValid">
        <div class="img-wrapper">
          <img
            src="https://www.svgrepo.com/show/533306/send.svg"
            class="send-icon"
            width="28"
            height="28"
          />
        </div>
        <span>Assign</span>
      </button>
    </div>

    <!-- Show message after send -->
    <div class="assigned-value-display" v-if="assignedValue">
      {{ assignedValue }}
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import mqtt from 'mqtt'

// Reactive variables (work like data() in old style)
const assignedValue = ref('')
const BoundaryText = ref('')
const isValid = ref(false)
const mqttTopic = 'mistermister/topic/boundary'
const mqttBroker = 'wss://broker.emqx.io:8084/mqtt'

const mqttClient = mqtt.connect(mqttBroker)

// Validate number input
function validateInput() {
  const num = Number(assignedValue.value, 10)

  if (typeof num === 'number' && num >= 0 && num <= 100 && Number.isInteger(num)) {
    isValid.value = true
    assignedValue.value = num // To prevent the user from typing letters, we check the input and if letters are found, we assign assignedValue.value to 0
  } else {
    isValid.value = false
    assignedValue.value = 'Please type integer between 0-100'
  }
}

// Send value to MQTT
function assignValue() {
  if (mqttClient && mqttClient.connected && isValid.value) {
    mqttClient.publish(mqttTopic, String(assignedValue.value))
    BoundaryText.value = assignedValue.value
    assignedValue.value = 'Successfully Sent : ' + BoundaryText.value
    console.log(`Assigned Value Sent: ${BoundaryText.value}`)
    isValid.value = false
  } else {
    assignedValue.value = 'Error'
    console.error('MQTT Connection Lost or Invalid Value!')
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Share+Tech&family=Space+Grotesk:wght@300..700&display=swap');

.boundary-display,
.assigned-value-display {
  font-family: 'Space Grotesk', sans-serif;
  font-size: 15px;
  margin-bottom: 0.2px;
}

/* This container arranges the input and button in a row */
.input-bar {
  display: flex;
  align-items: center;
}

/* Make the input fill available space */
.input-bar input {
  margin-right: 0.2em;
  padding: 0.5em;
  font-size: 15px;
  border: 1px solid #ccc;
  border-radius: 5px;
  outline: none;
}

/* Adjust button style so it connects to the input */
.input-bar button {
  height: 100%;
  font-size: 15px;
  background: #212121;
  color: white;
  fill: rgb(155, 153, 153);
  display: flex;
  align-items: center;
  cursor: pointer;
  border: none;
  border-radius: 5px;
  padding: 0.5em 1em;
}

/* Gray icon in normal mode */
img.send-icon {
  filter: brightness(0) invert(0.7);
  transition:
    transform 0.3s ease-in-out,
    filter 0.3s ease-in-out;
}

/* Hover effects on button */
.input-bar button:hover {
  background: #000;
}
.input-bar button:hover .img-wrapper {
  transform: scale(1.25);
  transition: transform 0.5s linear;
}
.input-bar button:hover img.send-icon {
  transform: translateX(1.1em) scale(1.1);
  filter: brightness(0) invert(1);
}

/* Makes the text of the button invisible */
.input-bar button:hover span {
  opacity: 0;
  transition: opacity 0.5s linear;
}

.input-bar button span {
  opacity: 1;
  transition: opacity 0.5s linear;
}
</style>
