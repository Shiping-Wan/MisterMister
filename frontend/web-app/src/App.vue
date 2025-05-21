<template>
<div class="dashboard">
  <h1 id="title">Climate Statistics Dashboard</h1>
  <CardContainer/>
  <AlarmPopup/>
  <Chart/>
</div>
</template>


<script setup>
import CardContainer from "./components/CardContainer.vue"
import AlarmPopup from "./components/AlarmPopup.vue"
import Chart from "./components/DatesSelectionForm.vue"

import "./assets/base.css"
import './helpers/WSClient.ts'
</script>

<style>
#title {
  font-weight: bold;
  padding-left: 30px;
}
</style>