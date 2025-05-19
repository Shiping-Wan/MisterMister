<script setup>
import Card from "./Card.vue";
import { topics } from "@/store/store";
import ModeToggleCard from "./ModeToggleCard.vue";
import DesiredHumidityCard from "./DesiredHumidityCard.vue";
import BoundaryInputCard from "./BoundaryInputCard.vue";

// Thanks to slicing, we take only two values from the object in TypeScript — temperature and humidity. If we don’t use slicing, we will also get boundary (which we don’t need).
// `.slice(0, 2)` takes a part of the topics array - starting from index 0 (the first element) and ending before index 2 (not including the second index).
const filteredTopics = topics.slice(0, 2);

</script>

<template>
  <div class="cardContainer">
    <Card v-for="topic in filteredTopics" :topic="topic"/> <!-- vue for-each loop that creates one Card component for each topic stored in the filteredTopics array in store.ts -->
    <ModeToggleCard/>
    <DesiredHumidityCard/>
    <BoundaryInputCard/>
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