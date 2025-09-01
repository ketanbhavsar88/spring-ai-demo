import logo from "./logo.svg";
import Chatbot from "./Chatbot";
import Layout from "./Layout";
import { BrowserRouter, Routes, Route } from "react-router-dom";
import TopicDiscussion from "./TopicDiscussion";

function App() {
  return (
    <div className="App">
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<Layout />}>
            <Route index element={<Chatbot />} />
            <Route
              path="topic-discussion-between-ai"
              element={<TopicDiscussion />}
            />
            {/* Add more routes here as needed */}
          </Route>
        </Routes>
      </BrowserRouter>
    </div>
  );
}

export default App;
