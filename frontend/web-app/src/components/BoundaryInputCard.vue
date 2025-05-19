<!-- <script setup> automatically makes it available in our HTML part (<template>), so we don’t need to register it manually -->
<script setup>
import BoundaryInput from "./BoundaryInput.vue";

</script>

<template>
    <div class="BoundaryInputCard">
        <div class="BoundaryInput-Settings">
            <BoundaryInput/>
        </div>
    </div>
</template>

<style>
.BoundaryInputCard {
  height: 100px;
  min-width: 420px;
  max-width: 500px;
  margin: 20px;
  box-shadow: -10px 10px 16px rgba(0, 0, 0, 0.2);
  border: 2px solid var(--color-black);
  border-radius: 12px;  
  background-color: var(--color-silver);
  color: var(--color-black);

  display: flex;        
  justify-content: center;
  align-items: center;
  flex-direction: column;     
  flex: 1;                    
}
.BoundaryInputCard-Settings{
    margin: 5px;
    width: 150px;
}
</style>
