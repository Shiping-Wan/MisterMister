import axios from 'axios'
import type {DataWithDate} from "@/store/store.ts";


const url = "http://localhost:8000/api"

export async function getPosts(startDate: Date, endDate: Date): Promise<DataWithDate[]> {
    const response = await axios.get(url, {
        params: {
            startDate: startDate.toISOString(),
            endDate: endDate.toISOString()
        }
    });
    return response.data;
}