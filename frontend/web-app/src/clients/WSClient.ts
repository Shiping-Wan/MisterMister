import {type Data, store} from "@/store/store";

const socket = new WebSocket('ws://localhost:8080/ws');

socket.onopen = () => {
    console.log('WebSocket connected');
};

socket.onmessage = (event) => {
    console.log('Message received');
// Data that comes from the websocket comes in JSON form,
// and we declare data type Data to convert JSON into type Data
// so it is easier for us to work with the received messages.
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