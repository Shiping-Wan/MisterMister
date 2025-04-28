<template>
<div>
  <Card topic="temperature"/>
  <Card topic="humidity"/>
</div>
</template>


<script setup>
import socket from "./helpers/WSClient";
import Card from "./components/Card.vue";
</script>