<script setup>
import Card from "./Card.vue";
import { topics } from "@/store/store";
import ModeToggleCard from "./ModeToggleCard.vue";
import DesiredHumidityCard from "./DesiredHumidityCard.vue";

</script>

<template>
  <div class="cardContainer">
    <Card v-for="topic in topics" :topic="topic"/> <!-- vue for-each loop that creates one Card component for each topic stored in the topics array in store.ts -->
    <ModeToggleCard/>
    <DesiredHumidityCard/>
  </div>
</template>

<style>
.cardContainer {
  display: flex;
  flex-wrap: wrap;  /* Make the cards wrap to a new line if Window shrinks */
  gap: 0px;
  justify-content: center;
}
</style>