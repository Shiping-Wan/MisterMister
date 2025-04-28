import {reactive} from "vue";

export const store = reactive({
    temperature: "",
    humidity: "",
    changeValue(topic: string, value: string){
        switch(topic){
            case "temperature": 
                this.temperature = value;
                break;
            case "humidity": 
                this.humidity = value;
                break;
        }
    }
})