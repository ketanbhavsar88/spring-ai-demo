import React, { useState } from "react";
import "./TopicDiscussion.css";

function TopicDiscussion() {
  const [topic, setTopic] = useState("");
  const [steps, setSteps] = useState(3);
  const [discussion, setDiscussion] = useState([]);
  const [started, setStarted] = useState(false);

  const handleStart = async (e) => {
    e.preventDefault();
    setDiscussion([]);
    setStarted(true);

    // Initiate discussion
    const res = await fetch(
      "http://localhost:8080/ai/group/chat/initiate?topic=" +
        encodeURIComponent(topic),
      {
        method: "POST",
      }
    );
    const data = await res.json();
    const discussionId = data.data.discussionId;

    let messages = [];
    for (let i = 0; i < steps; i++) {
      // Show waiting indicator
      setDiscussion([
        ...messages,
        { speaker: "System", text: "Waiting for response..." },
      ]);
      // Call continue API for each step
      const stepRes = await fetch(
        `http://localhost:8080/ai/group/chat/continue/${discussionId}`
      );
      const stepData = await stepRes.json();
      const resData = stepData.data;
      messages.push({
        speaker: resData.user.assistant, // e.g., "Perplexity" or "Mistral"
        text: resData.message,
      });
      setDiscussion([...messages]); // Update UI after each response
      await new Promise((resolve) => setTimeout(resolve, 500)); // Optional: add delay for effect
    }
  };

  return (
    <div className="topic-discussion-container">
      <h2>AI Topic Discussion</h2>
      <form className="topic-form" onSubmit={handleStart}>
        <textarea
          placeholder="Enter topic..."
          value={topic}
          onChange={(e) => setTopic(e.target.value)}
          required
          rows={3}
          cols={50}
        ></textarea>
        <input
          type="number"
          min="1"
          max="20"
          value={steps}
          onChange={(e) => setSteps(Number(e.target.value))}
          required
        />
        <button type="submit">Start Discussion</button>
      </form>
      <div className="discussion-area">
        {discussion.map((msg, idx) => (
          <div key={idx} className={`message ${msg.speaker.toLowerCase()}`}>
            <span className="speaker">{msg.speaker}:</span>
            <span className="text">{msg.text}</span>
          </div>
        ))}
      </div>
    </div>
  );
}

export default TopicDiscussion;
