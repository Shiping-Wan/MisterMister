<script setup>
import { store } from '@/store/store';

defineProps({
    topic: String
})
</script>

<template>
    <div>
      <h1>MQTT Data Viewer {{ topic }}</h1>
      <p>{{ store[topic] }}</p>
    </div>
</template>
