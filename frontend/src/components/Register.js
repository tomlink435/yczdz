import React, { useState } from 'react';
import { register } from '../services/api';
import './Register.css';

/**
 * 注册组件
 */
function Register({ onRegisterSuccess, onSwitchToLogin }) {
  const [formData, setFormData] = useState({
    username: '',
    password: '',
    confirmPassword: '',
    nickname: '',
    phone: '',
    email: ''
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    if (error) setError(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);

    // 验证密码确认
    if (formData.password !== formData.confirmPassword) {
      setError('两次输入的密码不一致');
      setLoading(false);
      return;
    }

    try {
      const result = await register({
        username: formData.username,
        password: formData.password,
        nickname: formData.nickname || undefined,
        phone: formData.phone || undefined,
        email: formData.email || undefined
      });
      
      if (result.status === 'success') {
        // 保存Token和用户信息到localStorage
        if (result.token) {
          localStorage.setItem('token', result.token);
        }
        localStorage.setItem('user', JSON.stringify(result.data));
        // 自动登录
        if (onRegisterSuccess) {
          onRegisterSuccess(result.data);
        }
      } else {
        setError(result.message || '注册失败');
      }
    } catch (err) {
      setError(err.message || '注册失败，请检查网络连接');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="register-container">
      <div className="register-box">
        <h2>注册</h2>
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="username">用户名 <span className="required">*</span></label>
            <input
              type="text"
              id="username"
              name="username"
              value={formData.username}
              onChange={handleChange}
              placeholder="3-50个字符"
              required
              minLength={3}
              maxLength={50}
              className="form-input"
            />
          </div>
          <div className="form-group">
            <label htmlFor="password">密码 <span className="required">*</span></label>
            <input
              type="password"
              id="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              placeholder="至少6个字符"
              required
              minLength={6}
              className="form-input"
            />
          </div>
          <div className="form-group">
            <label htmlFor="confirmPassword">确认密码 <span className="required">*</span></label>
            <input
              type="password"
              id="confirmPassword"
              name="confirmPassword"
              value={formData.confirmPassword}
              onChange={handleChange}
              placeholder="请再次输入密码"
              required
              className="form-input"
            />
          </div>
          <div className="form-group">
            <label htmlFor="nickname">昵称</label>
            <input
              type="text"
              id="nickname"
              name="nickname"
              value={formData.nickname}
              onChange={handleChange}
              placeholder="可选，默认为用户名"
              maxLength={50}
              className="form-input"
            />
          </div>
          <div className="form-group">
            <label htmlFor="phone">手机号</label>
            <input
              type="tel"
              id="phone"
              name="phone"
              value={formData.phone}
              onChange={handleChange}
              placeholder="可选，11位手机号"
              pattern="^1[3-9]\d{9}$"
              className="form-input"
            />
          </div>
          <div className="form-group">
            <label htmlFor="email">邮箱</label>
            <input
              type="email"
              id="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              placeholder="可选"
              className="form-input"
            />
          </div>
          {error && <div className="error-message">❌ {error}</div>}
          <button type="submit" className="submit-btn" disabled={loading}>
            {loading ? '注册中...' : '注册'}
          </button>
        </form>
        <div className="switch-link">
          已有账号？ <button onClick={onSwitchToLogin} className="link-btn">立即登录</button>
        </div>
      </div>
    </div>
  );
}

export default Register;

