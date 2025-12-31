import { useState, useEffect } from "react";
import "../styles/chat.css";
import { useChat } from "../hooks/useChat";

export default function Chat() {
  const username = localStorage.getItem("username") || "User";
  const token = localStorage.getItem("token");

  const [conversationId, setConversationId] = useState(null);
  const [text, setText] = useState("");

  const { messages, sendMessage, connected } =
    useChat(username, token, conversationId);

  // Create conversation once
  useEffect(() => {
    const createConversation = async () => {
      try {
        const res = await fetch("http://localhost:8080/api/conversations", {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
          },
          body: JSON.stringify([1]), // participant IDs
        });

        const data = await res.json();
        setConversationId(data.id);
      } catch (err) {
        console.error("Conversation error:", err);
      }
    };

    createConversation();
  }, [token]);

  const handleSend = () => {
    if (!text.trim() || !conversationId) return;
    sendMessage(text, conversationId);
    setText("");
  };

  return (
    <div className="chat-page">
      <div className="chat-container">
        <div className="chat-header">
          <span>AI Chat</span>
          <span className={`status ${connected ? "online" : "offline"}`}>
            {connected ? "Online" : "Offline"}
          </span>
        </div>

        <div className="chat-messages">
          {messages.map((m, i) => (
            <div
              key={i}
              className={`chat-bubble ${
                m.sender === "AI" ? "bot" : "user"
              }`}
            >
              {m.content}
            </div>
          ))}
        </div>

        <div className="chat-input">
          <input
            value={text}
            onChange={(e) => setText(e.target.value)}
            placeholder="Type your message..."
            onKeyDown={(e) => e.key === "Enter" && handleSend()}
          />
          <button onClick={handleSend}>Send</button>
        </div>
      </div>
    </div>
  );
}
