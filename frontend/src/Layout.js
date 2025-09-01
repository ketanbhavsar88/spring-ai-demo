import { Outlet, Link } from "react-router-dom";
import "./App.css";

const Layout = () => {
  return (
    <div className="app-container">
      <nav className="left-menu">
        <ul>
          <li>
            <Link to="/">Chatbot</Link>
          </li>
          <li>
            <Link to="/topic-discussion-between-ai">
              Topic Discussion Between AI
            </Link>
          </li>
          {/* Add more menu items here */}
        </ul>
      </nav>

      <main className="content-area">
        <Outlet /> {/* This is where routed components will render */}
      </main>
    </div>
  );
};

export default Layout;
