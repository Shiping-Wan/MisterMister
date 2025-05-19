import {type Data, store} from "@/store/store";
import {WebSocket} from "vite";

const socket = new WebSocket('ws://localhost:8080/ws');

socket.onopen = () => {
    console.log('WebSocket connected');
};

socket.onmessage = (event) => {
    console.log('Message received');

    const data: Data = JSON.parse(event.data.toString());

    store.changeValue(data);
};

socket.onerror = (error) => {
    console.error('WebSocket error:', error);
};

socket.onclose = () => {
    console.log('WebSocket closed');
};

export default socket