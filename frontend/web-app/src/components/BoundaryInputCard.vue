<template>
    <div class="smallCard">
        <div class="BoundaryInput-Settings">
            <BoundaryInput/>
        </div>
    </div>
</template>

<!-- <script setup> automatically makes it available in our HTML part (<template>), so we don’t need to register it manually -->
<script setup>
import BoundaryInput from "./BoundaryInput.vue";

</script>
<style src="@/assets/smallCard.css"></style>
<style>
.BoundaryInputCard-Settings{
    margin: 5px;
    width: 150px;
}
</style>
