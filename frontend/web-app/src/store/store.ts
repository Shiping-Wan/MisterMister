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
    lowerBoundary: 0,
    changeValue({temperature, humidity}: Data) {
        this.temperature = temperature.toString();
        this.humidity = humidity.toString();
    },
    setLowerBoundary(lowerBoundary: number) {
        this.lowerBoundary = lowerBoundary;
    }
})

export const topics = ["temperature", "humidity"];