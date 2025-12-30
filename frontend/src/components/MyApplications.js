import React, { useState, useEffect } from 'react';
import { getApplicationsByUserId, getBuddyRequestById } from '../services/api';
import './MyApplications.css';

/**
 * 我的申请组件
 * 显示用户提交的所有申请，包括状态和相关信息
 */
function MyApplications({ userId }) {
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  /**
   * 加载我的申请
   */
  const loadMyApplications = async () => {
    if (!userId) {
      setError('请先登录');
      return;
    }

    setLoading(true);
    setError(null);
    try {
      const result = await getApplicationsByUserId(userId);
      if (result.status === 'success') {
        // 获取每个申请对应的需求详情
        const applicationsWithDetails = await Promise.all(
          (result.data || []).map(async (app) => {
            // 调试：打印申请状态
            console.log('申请数据:', app.id, '状态:', app.status);
            try {
              const requestResult = await getBuddyRequestById(app.buddyRequestId);
              return {
                ...app,
                status: app.status || 'PENDING', // 确保状态字段存在
                request: requestResult.status === 'success' ? requestResult.data : null
              };
            } catch (err) {
              console.warn('获取需求详情失败:', err);
              return { 
                ...app, 
                status: app.status || 'PENDING', // 确保状态字段存在
                request: null 
              };
            }
          })
        );
        console.log('处理后的申请列表:', applicationsWithDetails);
        setApplications(applicationsWithDetails);
      } else {
        setError(result.message || '加载失败');
      }
    } catch (err) {
      setError(err.message || '加载失败，请检查网络连接');
    } finally {
      setLoading(false);
    }
  };

  // 状态标签映射
  const statusLabels = {
    'PENDING': '待审核',
    'ACCEPTED': '已通过',
    'REJECTED': '已拒绝'
  };

  // 状态颜色映射
  const statusColors = {
    'PENDING': '#ff9800',
    'ACCEPTED': '#4caf50',
    'REJECTED': '#f44336'
  };

  // 组件加载时获取数据
  useEffect(() => {
    loadMyApplications();
  }, [userId]);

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

  return (
    <div className="my-applications">
      <div className="applications-header">
        <h2>📝 我的申请</h2>
        <button onClick={loadMyApplications} className="refresh-btn" disabled={loading}>
          {loading ? '加载中...' : '🔄 刷新'}
        </button>
      </div>

      {loading && <div className="loading">加载中...</div>}
      {error && <div className="error">错误: {error}</div>}

      {!loading && !error && (
        <div className="applications-list">
          {applications.length === 0 ? (
            <div className="empty-state">
              <p>您还没有提交任何申请</p>
              <p className="hint">去"找搭子列表"看看有什么感兴趣的活动吧！</p>
            </div>
          ) : (
            applications.map(application => {
              // 确保状态字段正确（处理可能的字段名不一致）
              const appStatus = application.status || application.Status || 'PENDING';
              return (
              <div key={application.id} className="application-card">
                <div className="card-header">
                  <h3 className="card-title">
                    {application.request ? application.request.title : `需求 #${application.buddyRequestId}`}
                  </h3>
                  <span 
                    className="status-badge"
                    style={{ backgroundColor: statusColors[appStatus] || '#9e9e9e' }}
                  >
                    {statusLabels[appStatus] || appStatus}
                  </span>
                </div>

                {application.request && (
                  <div className="card-body">
                    <p className="card-description">{application.request.description || '暂无描述'}</p>
                    
                    <div className="card-info">
                      <div className="info-item">
                        <span className="info-label">分类：</span>
                        <span className="info-value">{application.request.category || '未分类'}</span>
                      </div>
                      <div className="info-item">
                        <span className="info-label">地点：</span>
                        <span className="info-value">{application.request.location || '未指定'}</span>
                      </div>
                      <div className="info-item">
                        <span className="info-label">人数：</span>
                        <span className="info-value">
                          {application.request.currentCount} / {application.request.requiredCount}
                        </span>
                      </div>
                      {application.request.activityTime && (
                        <div className="info-item">
                          <span className="info-label">活动时间：</span>
                          <span className="info-value">{formatDateTime(application.request.activityTime)}</span>
                        </div>
                      )}
                    </div>
                  </div>
                )}

                {application.message && (
                  <div className="application-message">
                    <span className="message-label">我的留言：</span>
                    <span className="message-content">{application.message}</span>
                  </div>
                )}

                <div className="card-footer">
                  <div className="footer-info">
                    <span className="time-info">申请时间：{formatDateTime(application.createTime)}</span>
                    {appStatus === 'ACCEPTED' && (
                      <span className="success-hint">✅ 恭喜！您的申请已通过</span>
                    )}
                  </div>
                </div>
              </div>
              );
            })
          )}
        </div>
      )}
    </div>
  );
}

export default MyApplications;

