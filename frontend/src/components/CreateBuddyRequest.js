import React, { useState } from 'react';
import { createBuddyRequest } from '../services/api';
import './CreateBuddyRequest.css';

/**
 * 创建找搭子需求组件
 * 用户发布新的找搭子需求
 */
function CreateBuddyRequest({ onSuccess, onCancel, userId }) {
  // 获取默认活动时间（明天的下午2点）
  const getDefaultActivityTime = () => {
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    tomorrow.setHours(14, 0, 0, 0); // 默认下午2点
    return tomorrow.toISOString().slice(0, 16); // 返回格式：YYYY-MM-DDTHH:mm
  };

  const [formData, setFormData] = useState({
    userId: userId, // 从props获取用户ID（必须登录才能发布）
    title: '',
    description: '',
    category: '',
    location: '',
    activityTime: getDefaultActivityTime(), // 默认设置为明天下午2点
    requiredCount: 1,
    genderRequirement: 'ALL',
    minAge: '',
    maxAge: '',
    contact: ''
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);

  // 分类选项
  const categories = [
    { value: '', label: '请选择分类' },
    { value: 'SPORTS', label: '运动' },
    { value: 'GAME', label: '游戏' },
    { value: 'TRAVEL', label: '旅游' },
    { value: 'FOOD', label: '美食' },
    { value: 'MOVIE', label: '电影' },
    { value: 'OTHER', label: '其他' }
  ];

  // 性别要求选项
  const genderOptions = [
    { value: 'ALL', label: '不限' },
    { value: 'M', label: '仅男' },
    { value: 'F', label: '仅女' }
  ];

  /**
   * 处理表单输入变化
   */
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    // 清除错误信息
    if (error) setError(null);
  };


  /**
   * 处理表单提交
   */
  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    setSuccess(false);

    try {
      // 验证必填字段
      if (!formData.location || formData.location.trim() === '') {
        setError('请填写具体的活动地点');
        setLoading(false);
        return;
      }

      // 准备提交数据
      // 确保activityTime有值，如果没有则使用默认时间
      const activityTimeValue = formData.activityTime || getDefaultActivityTime();
      
      const submitData = {
        ...formData,
        requiredCount: parseInt(formData.requiredCount) || 1,
        minAge: formData.minAge ? parseInt(formData.minAge) : null,
        maxAge: formData.maxAge ? parseInt(formData.maxAge) : null,
        activityTime: new Date(activityTimeValue).toISOString()
      };

      const result = await createBuddyRequest(submitData);

      if (result.status === 'success') {
        setSuccess(true);
        // 2秒后调用成功回调
        setTimeout(() => {
          if (onSuccess) {
            onSuccess();
          }
        }, 2000);
      } else {
        setError(result.message || '发布失败');
      }
    } catch (err) {
      setError(err.message || '发布失败，请检查网络连接');
    } finally {
      setLoading(false);
    }
  };


  return (
    <div className="create-buddy-request">
      <div className="create-header">
        <h2>发布找搭子需求</h2>
        {onCancel && (
          <button onClick={onCancel} className="close-btn">×</button>
        )}
      </div>

      {success ? (
        <div className="success-message">
          <div className="success-icon">✅</div>
          <h3>发布成功！</h3>
          <p>您的找搭子需求已成功发布，正在跳转...</p>
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="create-form">
          {/* 标题 */}
          <div className="form-group">
            <label htmlFor="title">活动标题 <span className="required">*</span></label>
            <input
              type="text"
              id="title"
              name="title"
              value={formData.title}
              onChange={handleChange}
              placeholder="例如：周末一起打篮球"
              required
              maxLength={200}
              className="form-input"
            />
          </div>

          {/* 描述 */}
          <div className="form-group">
            <label htmlFor="description">活动描述</label>
            <textarea
              id="description"
              name="description"
              value={formData.description}
              onChange={handleChange}
              placeholder="详细描述一下活动内容、要求等..."
              rows={4}
              maxLength={2000}
              className="form-textarea"
            />
          </div>

          {/* 分类和地点 */}
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="category">活动分类 <span className="required">*</span></label>
              <select
                id="category"
                name="category"
                value={formData.category}
                onChange={handleChange}
                required
                className="form-select"
              >
                {categories.map(cat => (
                  <option key={cat.value} value={cat.value}>{cat.label}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="location">活动地点 <span className="required">*</span></label>
              <input
                type="text"
                id="location"
                name="location"
                value={formData.location}
                onChange={handleChange}
                placeholder="例如：盐城体育馆、万达广场等"
                maxLength={200}
                required
                className="form-input"
              />
            </div>
          </div>

          {/* 活动时间和需要人数 */}
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="activityTime">活动时间 <span className="required">*</span></label>
              <input
                type="datetime-local"
                id="activityTime"
                name="activityTime"
                value={formData.activityTime}
                onChange={handleChange}
                required
                min={new Date().toISOString().slice(0, 16)}
                className="form-input"
              />
            </div>

            <div className="form-group">
              <label htmlFor="requiredCount">需要人数 <span className="required">*</span></label>
              <input
                type="number"
                id="requiredCount"
                name="requiredCount"
                value={formData.requiredCount}
                onChange={handleChange}
                min="1"
                max="100"
                required
                className="form-input"
              />
            </div>
          </div>

          {/* 性别要求和年龄范围 */}
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="genderRequirement">性别要求</label>
              <select
                id="genderRequirement"
                name="genderRequirement"
                value={formData.genderRequirement}
                onChange={handleChange}
                className="form-select"
              >
                {genderOptions.map(opt => (
                  <option key={opt.value} value={opt.value}>{opt.label}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="minAge">年龄范围</label>
              <div className="age-range">
                <input
                  type="number"
                  id="minAge"
                  name="minAge"
                  value={formData.minAge}
                  onChange={handleChange}
                  placeholder="最小"
                  min="0"
                  max="150"
                  className="form-input age-input"
                />
                <span className="age-separator">-</span>
                <input
                  type="number"
                  id="maxAge"
                  name="maxAge"
                  value={formData.maxAge}
                  onChange={handleChange}
                  placeholder="最大"
                  min="0"
                  max="150"
                  className="form-input age-input"
                />
              </div>
            </div>
          </div>

          {/* 联系方式 */}
          <div className="form-group">
            <label htmlFor="contact">联系方式</label>
            <input
              type="text"
              id="contact"
              name="contact"
              value={formData.contact}
              onChange={handleChange}
              placeholder="例如：微信：your_wechat 或 电话：138xxxx"
              maxLength={100}
              className="form-input"
            />
          </div>


          {/* 错误提示 */}
          {error && (
            <div className="error-message">
              ❌ {error}
            </div>
          )}

          {/* 提交按钮 */}
          <div className="form-actions">
            <button type="submit" className="submit-btn" disabled={loading}>
              {loading ? '发布中...' : '🚀 发布找搭子需求'}
            </button>
            {onCancel && (
              <button type="button" onClick={onCancel} className="cancel-btn">
                取消
              </button>
            )}
          </div>
        </form>
      )}
    </div>
  );
}

export default CreateBuddyRequest;

