import {reactive} from "vue";

export const store = reactive({
    temperature: "xx",
    humidity: "xx",
    boundary: "xx",
    changeValue(topic: string, value: string){
        switch(topic){
            case "temperature": 
                this.temperature = value;   // Unicode degree symbol
                break;
            case "humidity": 
                this.humidity = value;
                break;
             case "boundary": 
                this.boundary = value;
                break;
        }
    }
})

export const topics = ["temperature", "humidity","boundary"];