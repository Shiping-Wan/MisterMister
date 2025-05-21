<template>
  <div>
    <label>
      From:
      <input type="date" v-model="startDate" />
    </label>
    <label>
      To:
      <input type="date" v-model="endDate" />
    </label>
    <button @click="fetchData">Send</button>
    <ApexCharts type="area" height="350" :options="chartOptions" :series="series" />
  </div>
</template>

<script lang="ts" setup>

import ApexCharts from 'vue3-apexcharts';
import { ref } from 'vue';
import { getPosts } from '@/helpers/HttpClient.ts';

const startDate = ref('');
const endDate = ref('');

interface DataItem {
  temperature: string;
  humidity: string;
  date: string;
}
//Series is a reactive state that we use to update the webpage
// (in this case, the way a graph looks) automatically once
// the value of this reactive state is changed.
// The value is changed every time we send an HTTP request and
// receive a response(temperature and humidity values that are stored inside this reactive state)
const series = ref([
  { name: "Temperature", data: [] },
  { name: "Humidity", data: [] },
]);

const chartOptions = ref<any>({
  chart: { type: "area", height: 350 },
  dataLabels: { enabled: false },
  stroke: { curve: "smooth" },
  fill: {
    colors: ['#ff0015', '#00ffeb']
  },
  xaxis: {
    type: "datetime",
    categories: [],
  },
  tooltip: {
    x: { format: "dd/MM/yy HH:mm" },
  },
});

async function fetchData() {
  if (!startDate.value || !endDate.value) {
    alert("Please choose date from - to :");
    return;
  }

  const start = new Date(startDate.value + "T00:00:00");
  const end = new Date(endDate.value + "T23:59:59");

  try {
    const data: any = await getPosts(start, end);
    console.log("Received:", data);

    const temperatureSeries = data.map((d: DataItem) => ({
      x: d.date,
      y: parseFloat(d.temperature),
    }));

    const humiditySeries = data.map((d: DataItem) => ({
      x: d.date,
      y: parseFloat(d.humidity),
    }));

    series.value = [
      { name: "Temperature", data: temperatureSeries },
      { name: "Humidity", data: humiditySeries },
    ];

    chartOptions.value.xaxis = {
      type: "datetime",
    };
  } catch (error) {
    alert("Can't find any data");
    console.error(error);
  }
}

</script>