import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import './PlaceDetail.css';

const PlaceDetail = () => {
  const { id } = useParams();
  const { isAuthenticated, user } = useAuth();
  const [place, setPlace] = useState(null);
  const [comment, setComment] = useState('');
  const [rating, setRating] = useState(5);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadPlace();
  }, [id]);

  const loadPlace = async () => {
    try {
      const response = await api.get(`/places/${id}`);
      setPlace(response.data);
    } catch (error) {
      console.error('Error loading place:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleAddComment = async (e) => {
    e.preventDefault();
    if (!comment.trim()) return;

    try {
      await api.post('/comments', {
        content: comment,
        placeId: parseInt(id)
      });
      setComment('');
      loadPlace();
    } catch (error) {
      console.error('Error adding comment:', error);
      alert('Failed to add comment');
    }
  };

  const handleAddRating = async () => {
    try {
      await api.post('/ratings', {
        score: rating,
        placeId: parseInt(id)
      });
      loadPlace();
    } catch (error) {
      console.error('Error adding rating:', error);
      alert('Failed to add rating');
    }
  };

  if (loading) {
    return <div className="container"><div className="loading">Loading...</div></div>;
  }

  if (!place) {
    return <div className="container"><div className="no-results">Place not found</div></div>;
  }

  return (
    <div className="container">
      <div className="place-detail">
        <h1>{place.name}</h1>
        <div className="place-meta">
          <span>📍 {place.location}</span>
          {place.category && <span>🏷️ {place.category}</span>}
          <span>By {place.guideUsername}</span>
          {place.averageRating && (
            <span className="rating">
              ⭐ {place.averageRating.toFixed(1)} ({place.totalRatings} ratings)
            </span>
          )}
        </div>
        <p className="place-description">{place.description}</p>

        {place.images && place.images.length > 0 && (
          <div className="images-section">
            <h2>Images</h2>
            <div className="images-grid">
              {place.images.map(image => (
                <div key={image.id} className="image-card">
                  <img src={image.url} alt={image.caption || place.name} />
                  {image.caption && <p>{image.caption}</p>}
                  {image.averageRating && (
                    <div className="image-rating">
                      ⭐ {image.averageRating.toFixed(1)} ({image.totalRatings})
                    </div>
                  )}
                  {isAuthenticated() && (
                    <div className="image-actions">
                      <select
                        value={rating}
                        onChange={(e) => setRating(parseInt(e.target.value))}
                        style={{ marginRight: '8px' }}
                      >
                        {[1, 2, 3, 4, 5].map(r => (
                          <option key={r} value={r}>{r} ⭐</option>
                        ))}
                      </select>
                      <button
                        onClick={() => handleAddRating()}
                        className="btn btn-primary btn-sm"
                      >
                        Rate Image
                      </button>
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>
        )}

        {isAuthenticated() && (
          <div className="rating-section">
            <h2>Rate this place</h2>
            <div className="rating-input">
              <select value={rating} onChange={(e) => setRating(parseInt(e.target.value))}>
                {[1, 2, 3, 4, 5].map(r => (
                  <option key={r} value={r}>{r} ⭐</option>
                ))}
              </select>
              <button onClick={handleAddRating} className="btn btn-primary">
                Submit Rating
              </button>
            </div>
          </div>
        )}

        <div className="comments-section">
          <h2>Comments ({place.totalComments || 0})</h2>
          {isAuthenticated() && (
            <form onSubmit={handleAddComment} className="comment-form">
              <textarea
                value={comment}
                onChange={(e) => setComment(e.target.value)}
                placeholder="Write a comment..."
                rows="3"
              />
              <button type="submit" className="btn btn-primary">
                Add Comment
              </button>
            </form>
          )}
          <div className="comments-list">
            {place.comments && place.comments.length > 0 ? (
              place.comments.map(comment => (
                <div key={comment.id} className="comment">
                  <div className="comment-header">
                    <strong>{comment.username}</strong>
                    <span>{new Date(comment.createdAt).toLocaleDateString()}</span>
                  </div>
                  <p>{comment.content}</p>
                </div>
              ))
            ) : (
              <p>No comments yet. Be the first to comment!</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default PlaceDetail;

