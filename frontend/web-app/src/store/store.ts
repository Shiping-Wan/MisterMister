import {reactive} from "vue";

export type Data = {
    temperature: number,
    humidity: number
};

export type DataWithDate = Data & {
    date: string;
}

export const store = reactive({
    temperature: "xx\u00B0C",
    humidity: "xx.x%",
    changeValue({temperature, humidity}: Data) {
        this.temperature = temperature + "\u00B0C";   // Unicode degree symbol
        this.humidity = humidity + "%";
    }
})

export const topics = ["temperature", "humidity"];