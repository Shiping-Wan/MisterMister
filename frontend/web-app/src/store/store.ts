import {reactive} from "vue";

export type Data = {
    temperature: number,
    humidity: number
};

export type DataWithDate = Data & {
    date: string;
}

export const store = reactive({
    temperature: "xx",
    humidity: "xx.x",
    changeValue({temperature, humidity}: Data) {
        this.temperature = temperature.toString();   // Unicode degree symbol
        this.humidity = humidity.toString();
    }
})

export const topics = ["temperature", "humidity"];