import React, { useState, useEffect } from 'react';
import { getBuddyRequests, searchBuddyRequests, applyForRequest, checkApplicationsBatch } from '../services/api';
import './BuddyRequestList.css';

/**
 * 找搭子需求列表组件
 * 显示所有找搭子需求，支持搜索功能
 */
function BuddyRequestList() {
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [selectedCategory, setSelectedCategory] = useState('');
  const [searchKeyword, setSearchKeyword] = useState('');
  const [searchLocation, setSearchLocation] = useState('');
  const [applyingRequestId, setApplyingRequestId] = useState(null); // 正在申请的需求ID
  const [applyMessage, setApplyMessage] = useState(''); // 申请留言
  const [showApplyModal, setShowApplyModal] = useState(false); // 显示申请弹窗
  const [applicationStatus, setApplicationStatus] = useState({}); // 存储每个需求的申请状态 {requestId: {hasApplied: true, status: 'PENDING'}}

  // 分类选项
  const categories = [
    { value: '', label: '全部' },
    { value: 'SPORTS', label: '运动' },
    { value: 'GAME', label: '游戏' },
    { value: 'TRAVEL', label: '旅游' },
    { value: 'FOOD', label: '美食' },
    { value: 'MOVIE', label: '电影' },
    { value: 'OTHER', label: '其他' }
  ];

  // 状态标签映射
  const statusLabels = {
    'OPEN': '招募中',
    'FULL': '已满员',
    'CANCELLED': '已取消',
    'COMPLETED': '已完成'
  };

  // 状态颜色映射
  const statusColors = {
    'OPEN': '#4caf50',
    'FULL': '#ff9800',
    'CANCELLED': '#f44336',
    'COMPLETED': '#9e9e9e'
  };

  /**
   * 加载找搭子需求列表
   */
  const loadRequests = async () => {
    setLoading(true);
    setError(null);
    try {
      let result;
      
      // 如果有搜索条件，使用搜索接口
      if (searchKeyword || searchLocation || selectedCategory) {
        result = await searchBuddyRequests(
          searchKeyword || null,
          selectedCategory || null,
          null, // status
          searchLocation || null
        );
      } else {
        // 没有搜索条件，使用普通列表接口
        result = await getBuddyRequests(selectedCategory || null);
      }
      
      if (result.status === 'success') {
        // 过滤掉已满员的需求
        const requestsData = (result.data || []).filter(request => 
          request.status !== 'FULL' && 
          request.currentCount < request.requiredCount
        );
        setRequests(requestsData);
        
        // 检查当前用户是否已申请这些需求
        await checkApplicationStatus(requestsData);
      } else {
        setError(result.message || '加载失败');
      }
    } catch (err) {
      setError(err.message || '加载失败，请检查后端服务');
    } finally {
      setLoading(false);
    }
  };

  /**
   * 检查当前用户对需求列表的申请状态
   */
  const checkApplicationStatus = async (requestsData) => {
    // 获取当前登录用户
    const savedUser = localStorage.getItem('user');
    if (!savedUser) {
      // 未登录，清空申请状态
      setApplicationStatus({});
      return;
    }

    try {
      const user = JSON.parse(savedUser);
      const applicantId = user.id;
      
      // 提取所有需求ID
      const requestIds = requestsData.map(req => req.id);
      
      if (requestIds.length === 0) {
        return;
      }

      // 批量检查申请状态
      const result = await checkApplicationsBatch(applicantId, requestIds);
      
      if (result.status === 'success' && result.data) {
        setApplicationStatus(result.data);
      }
    } catch (err) {
      console.warn('检查申请状态失败:', err);
      // 失败不影响主流程，只是不显示申请状态
    }
  };

  /**
   * 处理搜索
   */
  const handleSearch = (e) => {
    e.preventDefault();
    loadRequests();
  };

  /**
   * 清空搜索条件
   */
  const handleClearSearch = () => {
    setSearchKeyword('');
    setSearchLocation('');
    setSelectedCategory('');
    // 清空后重新加载
    setTimeout(() => {
      loadRequests();
    }, 100);
  };

  // 组件加载时获取数据
  useEffect(() => {
    loadRequests();
  }, [selectedCategory, searchKeyword, searchLocation]);

  /**
   * 格式化日期时间
   */
  const formatDateTime = (dateTime) => {
    if (!dateTime) return '';
    const date = new Date(dateTime);
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  /**
   * 打开申请弹窗
   */
  const handleOpenApply = (requestId) => {
    setApplyingRequestId(requestId);
    setApplyMessage('');
    setShowApplyModal(true);
    setError(null);
  };

  /**
   * 关闭申请弹窗
   */
  const handleCloseApply = () => {
    setShowApplyModal(false);
    setApplyingRequestId(null);
    setApplyMessage('');
    setError(null);
  };

  /**
   * 提交申请
   */
  const handleSubmitApply = async () => {
    if (!applyingRequestId) return;

    // 从localStorage获取当前登录用户
    const savedUser = localStorage.getItem('user');
    if (!savedUser) {
      setError('请先登录');
      return;
    }

    let applicantId;
    try {
      const user = JSON.parse(savedUser);
      applicantId = user.id;
    } catch (e) {
      setError('用户信息获取失败，请重新登录');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const result = await applyForRequest(applyingRequestId, applicantId, applyMessage);
      
      if (result.status === 'success') {
        alert('申请提交成功！等待发布者审核');
        handleCloseApply();
        
        // 更新申请状态
        setApplicationStatus(prev => ({
          ...prev,
          [applyingRequestId]: {
            hasApplied: true,
            status: 'PENDING',
            applicationId: result.data?.id
          }
        }));
        
        // 刷新列表
        loadRequests();
      } else {
        setError(result.message || '申请失败');
      }
    } catch (err) {
      setError(err.message || '申请失败，请检查网络连接');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="buddy-request-list">
      <div className="list-header">
        <h2>找搭子需求列表</h2>
      </div>

      {/* 搜索区域 */}
      <div className="search-section">
        <form onSubmit={handleSearch} className="search-form">
          <div className="search-row">
            <div className="search-item">
              <label>关键词搜索：</label>
              <input
                type="text"
                value={searchKeyword}
                onChange={(e) => setSearchKeyword(e.target.value)}
                placeholder="搜索标题或描述..."
                className="search-input"
              />
            </div>
            <div className="search-item">
              <label>地点搜索：</label>
              <input
                type="text"
                value={searchLocation}
                onChange={(e) => setSearchLocation(e.target.value)}
                placeholder="搜索地点..."
                className="search-input"
              />
            </div>
            <div className="search-item">
              <label>分类筛选：</label>
              <select 
                value={selectedCategory} 
                onChange={(e) => setSelectedCategory(e.target.value)}
                className="category-select"
              >
                {categories.map(cat => (
                  <option key={cat.value} value={cat.value}>{cat.label}</option>
                ))}
              </select>
            </div>
          </div>
          <div className="search-buttons">
            <button type="submit" className="search-btn" disabled={loading}>
              {loading ? '搜索中...' : '🔍 搜索'}
            </button>
            <button type="button" onClick={handleClearSearch} className="clear-btn">
              清空
            </button>
            <button type="button" onClick={loadRequests} className="refresh-btn">
              刷新
            </button>
          </div>
        </form>
      </div>

      {loading && <div className="loading">加载中...</div>}
      {error && <div className="error">错误: {error}</div>}

      {!loading && !error && (
        <div className="requests-grid">
          {requests.length === 0 ? (
            <div className="empty-state">暂无找搭子需求</div>
          ) : (
            requests.map(request => (
              <div key={request.id} className="request-card">
                <div className="card-header">
                  <h3 className="card-title">{request.title}</h3>
                  <span 
                    className="status-badge"
                    style={{ backgroundColor: statusColors[request.status] }}
                  >
                    {statusLabels[request.status] || request.status}
                  </span>
                </div>
                
                <div className="card-body">
                  <p className="card-description">{request.description}</p>
                  
                  <div className="card-info">
                    <div className="info-item">
                      <span className="info-label">分类：</span>
                      <span className="info-value">{categories.find(c => c.value === request.category)?.label || request.category}</span>
                    </div>
                    <div className="info-item">
                      <span className="info-label">地点：</span>
                      <span className="info-value">{request.location || '未指定'}</span>
                    </div>
                    <div className="info-item">
                      <span className="info-label">活动时间：</span>
                      <span className="info-value">{formatDateTime(request.activityTime)}</span>
                    </div>
                    <div className="info-item">
                      <span className="info-label">人数：</span>
                      <span className="info-value">{request.currentCount} / {request.requiredCount}</span>
                    </div>
                    {request.genderRequirement && (
                      <div className="info-item">
                        <span className="info-label">性别要求：</span>
                        <span className="info-value">
                          {request.genderRequirement === 'ALL' ? '不限' : 
                           request.genderRequirement === 'M' ? '仅男' : '仅女'}
                        </span>
                      </div>
                    )}
                  </div>
                </div>

                {request.contact && (
                  <div className="card-footer">
                    <span className="contact-info">联系方式: {request.contact}</span>
                  </div>
                )}

                {/* 申请按钮 */}
                {request.status === 'OPEN' && (() => {
                  // 获取当前登录用户
                  const savedUser = localStorage.getItem('user');
                  const currentUserId = savedUser ? JSON.parse(savedUser)?.id : null;
                  const isMyRequest = currentUserId && request.userId === currentUserId;
                  
                  // 如果是自己发布的需求，不显示申请按钮
                  if (isMyRequest) {
                    return (
                      <div className="card-actions">
                        <button 
                          className="apply-btn applied"
                          disabled={true}
                        >
                          📌 我的需求
                        </button>
                      </div>
                    );
                  }
                  
                  const appStatus = applicationStatus[request.id];
                  const hasApplied = appStatus?.hasApplied;
                  const isPending = hasApplied && appStatus?.status === 'PENDING';
                  const isAccepted = hasApplied && appStatus?.status === 'ACCEPTED';
                  
                  return (
                    <div className="card-actions">
                      {hasApplied ? (
                        <button 
                          className="apply-btn applied"
                          disabled={true}
                        >
                          {isAccepted ? '✅ 已通过' : '⏳ 已申请'}
                        </button>
                      ) : (
                        <button 
                          onClick={() => handleOpenApply(request.id)}
                          className="apply-btn"
                          disabled={loading}
                        >
                          {loading && applyingRequestId === request.id ? '申请中...' : '📝 申请加入'}
                        </button>
                      )}
                    </div>
                  );
                })()}
              </div>
            ))
          )}
        </div>
      )}

      {/* 申请弹窗 */}
      {showApplyModal && (
        <div className="modal-overlay" onClick={handleCloseApply}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>申请加入</h3>
              <button onClick={handleCloseApply} className="modal-close">×</button>
            </div>
            <div className="modal-body">
              <div className="form-group">
                <label>申请留言（可选）</label>
                <textarea
                  value={applyMessage}
                  onChange={(e) => setApplyMessage(e.target.value)}
                  placeholder="介绍一下自己，为什么想加入这个活动..."
                  rows={4}
                  maxLength={500}
                  className="form-textarea"
                />
                <div className="char-count">{applyMessage.length}/500</div>
              </div>
              {error && <div className="error-message">❌ {error}</div>}
            </div>
            <div className="modal-footer">
              <button onClick={handleCloseApply} className="cancel-btn">取消</button>
              <button onClick={handleSubmitApply} className="submit-btn" disabled={loading}>
                {loading ? '提交中...' : '提交申请'}
              </button>
            </div>
          </div>
        </div>
      )}

      {!loading && !error && requests.length > 0 && (
        <div className="list-footer">
          共找到 {requests.length} 个找搭子需求
        </div>
      )}
    </div>
  );
}

export default BuddyRequestList;

