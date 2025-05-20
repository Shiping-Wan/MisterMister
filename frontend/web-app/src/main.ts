import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
import VueApexCharts from "vue3-apexcharts";

//createApp(App).mount('#app')
const app = createApp(App);

app.use(VueApexCharts);
app.component("apexchart", VueApexCharts);
app.mount("#app");
