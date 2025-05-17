<script setup>
import { store } from '@/store/store'

defineProps({
  topic: String,
})
</script>

<template>
  <div class="card">
    <div style="display: flex">
      <h2>Current {{ topic.charAt(0).toUpperCase() + topic.slice(1) }}</h2>
    </div>
    <div id="subContainer">
      <img
        v-if="topic === 'temperature'"
        class="icon"
        id="temperatureIcon"
        src="../assets/icons/temperature.svg"
      />
      <img
        v-else-if="topic === 'humidity'"
        class="icon"
        id="humidityIcon"
        src="../assets/icons/humidity.svg"
      />
      <h1 id="measurement" v-if="topic === 'temperature'">{{ store[topic] + '\u00B0C' }}</h1>
      <h1 id="measurement" v-if="topic === 'humidity'">{{ store[topic] + '%' }}</h1>
    </div>
  </div>
</template>

<style>
.card {
  height: 200px;
  min-width: 420px;
  max-width: 500px;
  margin: 20px;
  box-shadow: -10px 10px 16px rgba(0, 0, 0, 0.2);
  border: 2px solid var(--color-black);
  border-radius: 12px; /* Bend border in corners */
  background-color: var(--color-silver);
  color: var(--color-black);

  display: flex;
  flex-direction: column; /* Display elements of card on top of one another */
  flex: 1;
}

#subContainer {
  display: flex;
  flex: 1;
  flex-direction: row; /* Display the icon and measurement next to each other */
  justify-content: center;
  align-items: center;
}

.icon {
  margin-left: -50px;
  height: 150px;
}

/* filter was generated using a website to get the desired color on the icons */
#temperatureIcon {
  margin-left: -50px; /* Temperature .svg file has more whitespace to the left */
  filter: invert(12%) sepia(93%) saturate(7147%) hue-rotate(358deg) brightness(93%) contrast(116%)
    drop-shadow(0px 10px 14px var(--color-temperature-glow));
}

#humidityIcon {
  filter: invert(80%) sepia(33%) saturate(645%) hue-rotate(166deg) brightness(93%) contrast(98%)
    drop-shadow(0px 10px 14px var(--color-humidity-glow));
}

h2 {
  text-align: left;
  margin-left: 10%;
  margin-top: 5px;
  font-weight: 100;
}

#measurement {
  font-size: 85px;
}
</style>
