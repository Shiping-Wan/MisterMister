<template>
  <!-- I didn’t use a CSS class here because our <style> section already has too many styles, 
  so I added the styles directly in the tag instead. -->
  <div style="padding: 10px; justify-content: center; align-items: center">
    <div class="mode-display">Mode: {{ modeText }}</div>
    <!--We use <label> as a wrapper (container) for:
      The checkbox (<input type="checkbox">)
      The slider (<div class="slider">)
    When we wrap the <input> inside a <label>, the browser understands:“If the user clicks anywhere inside this <label>, I should toggle the checkbox”
      Clicking directly on the input works as usual — it turns on/off
      
      Why not <div>?
        Because a div is not linked to the <input> in any way. It doesn’t know that it should control the checkbox
        But <label> does, !!!the div has no automatic connection to form inputs!!!
      But if we click on the slider, and it's inside the <label>, the browser thinks:“Okay, we're still clicking inside the <label>, and there's an input inside — so I will toggle it-->
    <label class="switch">
      <!--v-model is perfect for binding -->
      <!--@change is reacting on any changes from the attribute-->
      <input type="checkbox" v-model="isChecked" @change="toggleMode" />
      <!-- :style (or v-bind:style) dynamically sets inline styles based on the property state -->
      <!-- If isChecked is true, set the background color to green; if it is false, set the background color to red-->
      <!-- ? <- if ; : <- else -->
      <!-- Only class="slider" changes the button label color-->
      <div class="slider" :style="{ backgroundColor: isChecked ? 'green' : 'red' }"></div>
    </label>
  </div>
</template>

<script>
import mqtt from 'mqtt'

// In Vue, export default is used to export the component object so other parts of your app can use it
export default {
  // data() is a function that returns an object with the component’s reactive(object state) data
  data() {
    return {
      // it returns this obj to Vue itself
      isChecked: false, // This will control if the mode is Automatic or Manual
      client: null,
      mqttTopic: 'mistermister/topic/mode',
      mqttBroker: 'wss://broker.emqx.io:8084/mqtt',
    }
  },
  // computed properties are like "smart variables"
  // They automatically update when one of the values they use changes (in this case: isChecked)
  computed: {
    modeText() {
      // This function will run only when isChecked changes
      return this.isChecked ? 'Automatic' : 'Manual'
    },
  },
  // It's like a "when ready, do this" block
  // It happens automatically and asynchronously (doesn't block other things)
  mounted() {
    this.client = mqtt.connect(this.mqttBroker)
    this.client.on('connect', () => {
      console.log('Connected to MQTT')
    })
    this.client.publish(this.mqttTopic, 'false')
  },
  // methods: for creating own methods
  methods: {
    toggleMode() {
      if (this.client && this.client.connected) {
        const msg = this.isChecked ? 'true' : 'false'
        this.client.publish(this.mqttTopic, msg)
        console.log(`MQTT Message Sent: ${msg}`)
      } else {
        console.error('MQTT Connection Lost!')
      }
    },
  },
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Share+Tech&family=Space+Grotesk:wght@300..700&display=swap');
.mode-display {
  font-family: 'Space Grotesk', sans-serif;
  width: 130px;
  text-align: center;
  font-size: 15px;
}
.switch {
  margin: 10px;
  font-size: 17px;
  position: relative; /* This element will be the reference point for any absolutely positioned children inside it*/
  display: inline-block; /*It behaves like text but we can set width and height so that we can scale it*/
  width: 100px;
  height: 2em;
}

.slider {
  font-family: 'Space Grotesk', sans-serif;
  font-weight: 600;
  position: absolute; /* Be positioned relative to the closest parent + get acces to use top , left , right .... */
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #fff;
  color: #000;
  font-weight: 600;
  border-radius: 30px;
  display: flex;
  justify-content: space-around;
  align-items: center;
  transition: 0.4s; /*makes changes (like color or position) smooth over 0.4 seconds*/
}

.slider:before { /*Creates a small box inside .slider before any content*/
  position: absolute; /* Be positioned relative to the closest parent + get acces to use top , left , right .... */
  content: 'OFF'; /*Button text*/
  height: 90%;
  width: 48%;
  left: 2%;
  border-radius: 20px;
  background-color: white;
  color: red;
  display: grid; /*another way to centralize objects*/
  align-content: center;
  justify-content: center;
  box-shadow:
    0 1px 1px 0 rgba(0, 0, 0, 0.2),
    0 2px 4px 0 rgba(0, 0, 0, 0.2),
    0 -1px 0 0 rgba(0, 0, 0, 0.1) inset,
    0 -1.31em 1.31em -1.31em rgba(0, 0, 0, 0.3) inset,
    0 0 1px 0 rgba(0, 0, 0, 0.1);
  text-shadow: 0 -1px 0 rgba(0, 0, 0, 0.15);
  transition: 0.4s;
}

.switch input:checked + .slider:before { /*input:checked checks if the user pressed the button*/
  content: 'ON';
  transform: translateX(100%);
  color: #16bb7c;
}

.switch input { /*Hides the actual checkbox input. This is because the slider is the visible switch, and the checkbox only handles the logic.*/
  display: none;
}
</style>
