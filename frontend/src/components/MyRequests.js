import React, { useState, useEffect } from 'react';
import { getMyRequests, deleteRequest, getApplicationsByRequestId, acceptApplication, rejectApplication } from '../services/api';
import './MyRequests.css';

/**
 * 我的需求管理组件
 * 显示用户发布的所有需求，可以查看申请、同意/拒绝申请、编辑、删除
 */
function MyRequests({ userId }) {
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [selectedRequest, setSelectedRequest] = useState(null); // 选中的需求（用于查看申请）
  const [applications, setApplications] = useState([]); // 当前需求的所有申请

  /**
   * 加载我的需求
   */
  const loadMyRequests = async () => {
    setLoading(true);
    setError(null);
    try {
      const result = await getMyRequests(userId);
      if (result.status === 'success') {
        setRequests(result.data || []);
      } else {
        setError(result.message || '加载失败');
      }
    } catch (err) {
      setError(err.message || '加载失败，请检查网络连接');
    } finally {
      setLoading(false);
    }
  };

  /**
   * 加载某个需求的所有申请
   */
  const loadApplications = async (requestId) => {
    try {
      const result = await getApplicationsByRequestId(requestId);
      if (result.status === 'success') {
        setApplications(result.data || []);
      }
    } catch (err) {
      console.error('加载申请失败:', err);
    }
  };

  /**
   * 查看申请
   */
  const handleViewApplications = async (requestId) => {
    setSelectedRequest(requestId);
    await loadApplications(requestId);
  };

  /**
   * 同意申请
   */
  const handleAccept = async (applicationId) => {
    try {
      const result = await acceptApplication(applicationId);
      if (result.status === 'success') {
        alert('申请已通过');
        await loadApplications(selectedRequest);
        await loadMyRequests(); // 刷新需求列表
      } else {
        alert('操作失败: ' + result.message);
      }
    } catch (err) {
      alert('操作失败: ' + err.message);
    }
  };

  /**
   * 拒绝申请
   */
  const handleReject = async (applicationId) => {
    if (!window.confirm('确定要拒绝这个申请吗？')) {
      return;
    }
    try {
      const result = await rejectApplication(applicationId);
      if (result.status === 'success') {
        alert('申请已拒绝');
        await loadApplications(selectedRequest);
      } else {
        alert('操作失败: ' + result.message);
      }
    } catch (err) {
      alert('操作失败: ' + err.message);
    }
  };

  /**
   * 删除需求
   */
  const handleDelete = async (requestId) => {
    if (!window.confirm('确定要删除这个需求吗？删除后无法恢复。')) {
      return;
    }
    try {
      const result = await deleteRequest(requestId);
      if (result.status === 'success') {
        alert('需求已删除');
        await loadMyRequests();
        if (selectedRequest === requestId) {
          setSelectedRequest(null);
          setApplications([]);
        }
      } else {
        alert('删除失败: ' + result.message);
      }
    } catch (err) {
      alert('删除失败: ' + err.message);
    }
  };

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
   * 获取状态标签
   */
  const getStatusLabel = (status) => {
    const labels = {
      'OPEN': '招募中',
      'FULL': '已满员',
      'CANCELLED': '已取消',
      'COMPLETED': '已完成'
    };
    return labels[status] || status;
  };

  /**
   * 获取申请状态标签
   */
  const getApplicationStatusLabel = (status) => {
    const labels = {
      'PENDING': '待审核',
      'ACCEPTED': '已通过',
      'REJECTED': '已拒绝'
    };
    return labels[status] || status;
  };

  useEffect(() => {
    if (userId) {
      loadMyRequests();
    }
  }, [userId]);

  return (
    <div className="my-requests">
      <div className="my-requests-header">
        <h2>📋 我的需求</h2>
        <p className="subtitle">管理您发布的所有找搭子需求</p>
      </div>

      {loading ? (
        <div className="loading">加载中...</div>
      ) : error ? (
        <div className="error">❌ {error}</div>
      ) : requests.length === 0 ? (
        <div className="empty-state">
          <p>您还没有发布任何需求</p>
          <p>点击"发布需求"开始发布您的第一个找搭子需求吧！</p>
        </div>
      ) : (
        <div className="requests-container">
          {requests.map(request => (
            <div key={request.id} className="request-item">
              <div className="request-header">
                <h3>{request.title}</h3>
                <div className="request-actions">
                  <button 
                    onClick={() => handleViewApplications(request.id)}
                    className="action-btn view-btn"
                  >
                    {selectedRequest === request.id ? '隐藏申请' : '查看申请'}
                  </button>
                  <button 
                    onClick={() => handleDelete(request.id)}
                    className="action-btn delete-btn"
                  >
                    删除
                  </button>
                </div>
              </div>
              <div className="request-info">
                <div className="info-row">
                  <span className="info-label">状态：</span>
                  <span className={`status-badge status-${request.status}`}>
                    {getStatusLabel(request.status)}
                  </span>
                </div>
                <div className="info-row">
                  <span className="info-label">分类：</span>
                  <span>{request.category}</span>
                </div>
                <div className="info-row">
                  <span className="info-label">人数：</span>
                  <span>{request.currentCount} / {request.requiredCount}</span>
                </div>
                <div className="info-row">
                  <span className="info-label">地点：</span>
                  <span>{request.location || '未指定'}</span>
                </div>
                <div className="info-row">
                  <span className="info-label">活动时间：</span>
                  <span>{formatDateTime(request.activityTime)}</span>
                </div>
              </div>

              {/* 申请列表 */}
              {selectedRequest === request.id && (
                <div className="applications-section">
                  <h4>申请列表 ({applications.length})</h4>
                  {applications.length === 0 ? (
                    <div className="empty-applications">暂无申请</div>
                  ) : (
                    <div className="applications-list">
                      {applications.map(app => (
                        <div key={app.id} className="application-item">
                          <div className="application-info">
                            <div className="app-user">申请人ID: {app.applicantId}</div>
                            <div className="app-message">{app.message || '无留言'}</div>
                            <div className="app-time">申请时间: {formatDateTime(app.createTime)}</div>
                            <span className={`app-status app-status-${app.status}`}>
                              {getApplicationStatusLabel(app.status)}
                            </span>
                          </div>
                          {app.status === 'PENDING' && (
                            <div className="application-actions">
                              <button 
                                onClick={() => handleAccept(app.id)}
                                className="accept-btn"
                              >
                                同意
                              </button>
                              <button 
                                onClick={() => handleReject(app.id)}
                                className="reject-btn"
                              >
                                拒绝
                              </button>
                            </div>
                          )}
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default MyRequests;

