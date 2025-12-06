import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import './Places.css';

const Places = () => {
  const [places, setPlaces] = useState([]);
  const [searchKeyword, setSearchKeyword] = useState('');
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    loadPlaces();
  }, []);

  const loadPlaces = async () => {
    try {
      const response = await api.get('/places');
      setPlaces(response.data);
    } catch (error) {
      console.error('Error loading places:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    if (!searchKeyword.trim()) {
      loadPlaces();
      return;
    }

    try {
      const response = await api.get(`/places/search?keyword=${encodeURIComponent(searchKeyword)}`);
      setPlaces(response.data);
    } catch (error) {
      console.error('Error searching places:', error);
    }
  };

  const handlePlaceClick = (id) => {
    navigate(`/places/${id}`);
  };

  if (loading) {
    return <div className="container"><div className="loading">Loading...</div></div>;
  }

  return (
    <div className="container">
      <h1>Explore Places</h1>
      <div className="search-container">
        <input
          type="text"
          className="search-bar"
          placeholder="Search places, locations, categories..."
          value={searchKeyword}
          onChange={(e) => setSearchKeyword(e.target.value)}
          onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
        />
        <button onClick={handleSearch} className="btn btn-primary">
          Search
        </button>
      </div>
      {places.length === 0 ? (
        <div className="no-results">
          <p>No places found. Try a different search term.</p>
        </div>
      ) : (
        <div className="grid">
          {places.map(place => (
            <div key={place.id} className="place-card" onClick={() => handlePlaceClick(place.id)}>
              {place.images && place.images.length > 0 && (
                <img src={place.images[0].url} alt={place.name} />
              )}
              <div className="place-card-content">
                <h3>{place.name}</h3>
                <p className="place-location">📍 {place.location}</p>
                {place.category && <p className="place-category">🏷️ {place.category}</p>}
                <p className="place-description">{place.description?.substring(0, 100)}...</p>
                <div className="place-card-meta">
                  <span>By {place.guideUsername}</span>
                  {place.averageRating && (
                    <span className="rating">
                      ⭐ {place.averageRating.toFixed(1)} ({place.totalRatings})
                    </span>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default Places;

