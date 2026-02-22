import { NavLink, Route, Routes, useLocation } from "react-router-dom";
import { HomePage } from "./pages/HomePage";
import { ResultsPage } from "./pages/ResultsPage";
import { SavedTripsPage } from "./pages/SavedTripsPage";

export default function App() {
  const location = useLocation();
  const isHome = location.pathname === "/";

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="brand">
          <span className="brand-mark" />
          <p className="brand-title">Travel Deals Explorer</p>
        </div>
        <nav className="nav-links">
          <NavLink to="/" end className={({ isActive }) => (isActive ? "active" : "")}>
            Search
          </NavLink>
          <NavLink to="/saved" className={({ isActive }) => (isActive ? "active" : "")}>
            Saved Trips
          </NavLink>
        </nav>
      </header>
      <main className={isHome ? "main-content main-content-home" : "main-content"}>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/results" element={<ResultsPage />} />
          <Route path="/saved" element={<SavedTripsPage />} />
        </Routes>
      </main>
    </div>
  );
}
