<template>
    <div class="ModeToggleCard">
        <div class="ModeToggleCard-Settings">
            <ModeToggle/>
        </div>
    </div>
</template>

<script setup>
import ModeToggle from "./ModeToggle.vue";

</script>

<style>
.ModeToggleCard {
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


.ModeToggleCard-Settings{
    margin: 5px;
    width: 150px;
}
</style>
