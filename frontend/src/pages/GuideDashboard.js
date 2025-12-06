import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import './GuideDashboard.css';

const GuideDashboard = () => {
  const { isGuide, user } = useAuth();
  const navigate = useNavigate();
  const [places, setPlaces] = useState([]);
  const [showPlaceModal, setShowPlaceModal] = useState(false);
  const [showImageModal, setShowImageModal] = useState(false);
  const [selectedPlace, setSelectedPlace] = useState(null);
  const [placeForm, setPlaceForm] = useState({
    name: '',
    description: '',
    location: '',
    category: ''
  });
  const [imageForm, setImageForm] = useState({
    url: '',
    caption: ''
  });

  useEffect(() => {
    if (!isGuide()) {
      navigate('/');
      return;
    }
    loadPlaces();
  }, []);

  const loadPlaces = async () => {
    try {
      const response = await api.get('/guides/places');
      setPlaces(response.data);
    } catch (error) {
      console.error('Error loading places:', error);
    }
  };

  const handleCreatePlace = async (e) => {
    e.preventDefault();
    try {
      await api.post('/places', placeForm);
      setShowPlaceModal(false);
      setPlaceForm({ name: '', description: '', location: '', category: '' });
      loadPlaces();
    } catch (error) {
      console.error('Error creating place:', error);
      alert('Failed to create place');
    }
  };

  const handleAddImage = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/guides/places/${selectedPlace.id}/images`, imageForm);
      setShowImageModal(false);
      setImageForm({ url: '', caption: '' });
      setSelectedPlace(null);
      loadPlaces();
    } catch (error) {
      console.error('Error adding image:', error);
      alert('Failed to add image');
    }
  };

  const handleDeletePlace = async (id) => {
    if (!window.confirm('Are you sure you want to delete this place?')) return;
    try {
      await api.delete(`/places/${id}`);
      loadPlaces();
    } catch (error) {
      console.error('Error deleting place:', error);
      alert('Failed to delete place');
    }
  };

  const handleDeleteImage = async (imageId) => {
    if (!window.confirm('Are you sure you want to delete this image?')) return;
    try {
      await api.delete(`/guides/images/${imageId}`);
      loadPlaces();
    } catch (error) {
      console.error('Error deleting image:', error);
      alert('Failed to delete image');
    }
  };

  if (!isGuide()) {
    return null;
  }

  return (
    <div className="container">
      <div className="dashboard-header">
        <h1>Guide Dashboard</h1>
        <button onClick={() => setShowPlaceModal(true)} className="btn btn-primary">
          + Add New Place
        </button>
      </div>

      {places.length === 0 ? (
        <div className="no-places">
          <p>You haven't added any places yet. Create your first place!</p>
        </div>
      ) : (
        <div className="places-list">
          {places.map(place => (
            <div key={place.id} className="place-item">
              <div className="place-item-header">
                <h3>{place.name}</h3>
                <div className="place-item-actions">
                  <button
                    onClick={() => {
                      setSelectedPlace(place);
                      setShowImageModal(true);
                    }}
                    className="btn btn-success btn-sm"
                  >
                    + Add Image
                  </button>
                  <button
                    onClick={() => handleDeletePlace(place.id)}
                    className="btn btn-danger btn-sm"
                  >
                    Delete Place
                  </button>
                </div>
              </div>
              <p><strong>Location:</strong> {place.location}</p>
              {place.category && <p><strong>Category:</strong> {place.category}</p>}
              <p>{place.description}</p>
              {place.images && place.images.length > 0 && (
                <div className="place-images">
                  <h4>Images:</h4>
                  <div className="images-grid">
                    {place.images.map(image => (
                      <div key={image.id} className="image-item">
                        <img src={image.url} alt={image.caption} />
                        {image.caption && <p>{image.caption}</p>}
                        <button
                          onClick={() => handleDeleteImage(image.id)}
                          className="btn btn-danger btn-sm"
                        >
                          Delete
                        </button>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {showPlaceModal && (
        <div className="modal" onClick={() => setShowPlaceModal(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Add New Place</h2>
              <button className="close-btn" onClick={() => setShowPlaceModal(false)}>×</button>
            </div>
            <form onSubmit={handleCreatePlace}>
              <div className="form-group">
                <label>Name</label>
                <input
                  type="text"
                  value={placeForm.name}
                  onChange={(e) => setPlaceForm({ ...placeForm, name: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Location</label>
                <input
                  type="text"
                  value={placeForm.location}
                  onChange={(e) => setPlaceForm({ ...placeForm, location: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Category</label>
                <input
                  type="text"
                  value={placeForm.category}
                  onChange={(e) => setPlaceForm({ ...placeForm, category: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Description</label>
                <textarea
                  value={placeForm.description}
                  onChange={(e) => setPlaceForm({ ...placeForm, description: e.target.value })}
                  required
                />
              </div>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
                Create Place
              </button>
            </form>
          </div>
        </div>
      )}

      {showImageModal && selectedPlace && (
        <div className="modal" onClick={() => setShowImageModal(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Add Image to {selectedPlace.name}</h2>
              <button className="close-btn" onClick={() => setShowImageModal(false)}>×</button>
            </div>
            <form onSubmit={handleAddImage}>
              <div className="form-group">
                <label>Image URL</label>
                <input
                  type="url"
                  value={imageForm.url}
                  onChange={(e) => setImageForm({ ...imageForm, url: e.target.value })}
                  placeholder="https://example.com/image.jpg"
                  required
                />
              </div>
              <div className="form-group">
                <label>Caption</label>
                <input
                  type="text"
                  value={imageForm.caption}
                  onChange={(e) => setImageForm({ ...imageForm, caption: e.target.value })}
                />
              </div>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
                Add Image
              </button>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default GuideDashboard;

