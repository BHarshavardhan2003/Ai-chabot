import { useEffect, useRef, useState } from "react";
import { Client } from "@stomp/stompjs";

const WS_URL = "ws://localhost:8080/ws";

export function useChat(username, token, conversationId) {
  const clientRef = useRef(null);
  const [messages, setMessages] = useState([]);
  const [connected, setConnected] = useState(false);

  useEffect(() => {
    if (!username || !token || !conversationId) return;

    const client = new Client({
      brokerURL: WS_URL,
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      debug: (str) => console.log("STOMP:", str),

      onConnect: () => {
        setConnected(true);
        client.subscribe(`/topic/chat/${conversationId}`, (msg) => {
          const message = JSON.parse(msg.body);
          setMessages((prev) => [...prev, message]);
        });
      },

      onDisconnect: () => setConnected(false),
      onStompError: (frame) =>
        console.error("Broker error:", frame.headers["message"]),
    });

    client.activate();
    clientRef.current = client;

    return () => client.deactivate();
  }, [username, token, conversationId]);

  // ✅ Fixed sendMessage
  const sendMessage = (content) => {
    if (!clientRef.current || !connected) return;

    clientRef.current.publish({
      destination: "/app/chat.send",
      body: JSON.stringify({
        sender: username,
        content,
        conversationId,
      }),
    });
  };

  return { messages, sendMessage, connected };
}
