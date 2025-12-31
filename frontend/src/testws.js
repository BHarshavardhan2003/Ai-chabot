//import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";

export function testWs() {
  //const socket = new SockJS("http://localhost:8080/ws");

  const client = new Client({
   brokerURL: "ws://localhost:8080/ws",
    debug: (str) => console.log("STOMP:", str),
    onConnect: () => {
      console.log("✅ CONNECTED TO BACKEND WS");

      client.subscribe("/topic/chat/1", (msg) => {
        console.log("📩 MESSAGE FROM BACKEND:", msg.body);
      });
    },
  });

  client.activate();
}
