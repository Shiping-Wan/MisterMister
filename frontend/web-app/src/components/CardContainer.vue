<script setup>
import Card from "./Card.vue";
import { topics } from "@/store/store";
import ModeToggleCard from "./ModeToggleCard.vue";
import DesiredHumidityCard from "./DesiredHumidityCard.vue";
import BoundaryInputCard from "./BoundaryInputCard.vue";

const filteredTopics = topics.slice(0, 2);

</script>

<template>
  <div class="cardContainer">
    <Card v-for="topic in filteredTopics" :topic="topic"/> <!-- vue for-each loop that creates one Card component for each topic stored in the topics array in store.ts -->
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