<script setup>
    import Card from "./Card.vue";
    import { topics } from "@/store/store";
</script>

<template>
<div class="cardContainer">
    <Card v-for="topic in topics" :topic="topic"/> 
</div>
</template>

<style>
.cardContainer {
    display: flex; 
    flex-wrap: wrap;  /* Make the cards wrap to a new line if Window shrinks */   
    gap: 0px;
    justify-content: start;
}
</style>