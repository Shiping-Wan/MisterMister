import {reactive} from "vue";

export const store = reactive({
    temperature: "xx\u00B0C",
    humidity: "xx.x%",
    changeValue(topic: string, value: string){
        switch(topic){
            case "temperature": 
                this.temperature = value + "\u00B0C";   // Unicode degree symbol
                break;
            case "humidity": 
                this.humidity = value + "%";
                break;
        }
    }
})

export const topics = ["temperature", "humidity"];