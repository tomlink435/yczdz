import React, { useState, useEffect } from 'react';
import { getHotRequests, recordRequestView } from '../services/api';
import './HomePage.css';

/**
 * 首页组件
 * 显示热门推荐
 */
function HomePage({ onPublishClick }) {
  const [hotRequests, setHotRequests] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  /**
   * 加载热门需求
   */
  const loadHotRequests = async () => {
    try {
      const result = await getHotRequests(10);
      if (result.status === 'success') {
        // 过滤掉已满员的需求
        const filteredRequests = (result.data || []).filter(request => 
          request.status !== 'FULL' && 
          request.currentCount < request.requiredCount
        );
        setHotRequests(filteredRequests);
      }
    } catch (err) {
      console.error('加载热门需求失败:', err);
    }
  };


  /**
   * 记录需求查看
   */
  const handleRequestClick = (requestId) => {
    recordRequestView(requestId);
  };

  // 组件加载时获取数据
  useEffect(() => {
    loadHotRequests();
  }, []);

  // 检查是否有token（用户是否登录）
  const hasToken = () => {
    return !!localStorage.getItem('token');
  };

  return (
    <div className="home-page">
      <div className="home-header">
        <h2>🏠 首页推荐</h2>
        <p className="subtitle">发现最热门的找搭子活动</p>
        {hasToken() && onPublishClick && (
          <button onClick={onPublishClick} className="publish-btn">
            ➕ 发布需求
          </button>
        )}
      </div>

      {/* 热门推荐 */}
      <section className="recommendation-section">
        <div className="section-header">
          <h3>🔥 热门推荐</h3>
          <span className="section-desc">最受欢迎的找搭子需求</span>
        </div>
        {hotRequests.length > 0 ? (
          <div className="requests-grid">
            {hotRequests.map(request => (
              <div
                key={request.id}
                className="request-card"
                onClick={() => handleRequestClick(request.id)}
              >
                <div className="card-header">
                  <h4 className="card-title">{request.title}</h4>
                  <span className="hot-badge">🔥 热门</span>
                </div>
                <div className="card-body">
                  <p className="card-description">{request.description || '暂无描述'}</p>
                  <div className="card-info">
                    <div className="info-item">
                      <span className="info-label">分类：</span>
                      <span className="info-value">{request.category}</span>
                    </div>
                    <div className="info-item">
                      <span className="info-label">人数：</span>
                      <span className="info-value">{request.currentCount} / {request.requiredCount}</span>
                    </div>
                    <div className="info-item">
                      <span className="info-label">地点：</span>
                      <span className="info-value">{request.location || '未指定'}</span>
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <div className="empty-state">暂无热门需求</div>
        )}
      </section>

    </div>
  );
}

export default HomePage;

