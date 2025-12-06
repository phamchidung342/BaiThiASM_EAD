import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Home.css';

const Home = () => {
  const { isAuthenticated } = useAuth();

  return (
    <div className="home">
      <div className="hero">
        <h1>Discover Amazing Places</h1>
        <p>Share your travel experiences and explore destinations around the world</p>
        <div className="hero-buttons">
          <Link to="/places" className="btn btn-primary">
            Explore Places
          </Link>
          {!isAuthenticated() && (
            <Link to="/register" className="btn btn-secondary">
              Get Started
            </Link>
          )}
        </div>
      </div>
      <div className="features">
        <div className="feature-card">
          <h3>🔍 Search</h3>
          <p>Search for places, images, and information</p>
        </div>
        <div className="feature-card">
          <h3>⭐ Rate & Comment</h3>
          <p>Share your thoughts and rate your experiences</p>
        </div>
        <div className="feature-card">
          <h3>📸 Share</h3>
          <p>Guides can add places and share images</p>
        </div>
      </div>
    </div>
  );
};

export default Home;

