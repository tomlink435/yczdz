import React, { useState } from 'react';
import { login } from '../services/api';
import './Login.css';

/**
 * 登录组件
 */
function Login({ onLoginSuccess, onSwitchToRegister }) {
  const [formData, setFormData] = useState({
    username: '',
    password: ''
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

    try {
      const result = await login(formData.username, formData.password);
      if (result.status === 'success') {
        // 保存Token和用户信息到localStorage
        if (result.token) {
          localStorage.setItem('token', result.token);
        }
        localStorage.setItem('user', JSON.stringify(result.data));
        if (onLoginSuccess) {
          onLoginSuccess(result.data);
        }
      } else {
        setError(result.message || '登录失败');
      }
    } catch (err) {
      setError(err.message || '登录失败，请检查网络连接');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <div className="login-box">
        <h2>登录</h2>
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="username">用户名</label>
            <input
              type="text"
              id="username"
              name="username"
              value={formData.username}
              onChange={handleChange}
              placeholder="请输入用户名"
              required
              className="form-input"
            />
          </div>
          <div className="form-group">
            <label htmlFor="password">密码</label>
            <input
              type="password"
              id="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              placeholder="请输入密码"
              required
              className="form-input"
            />
          </div>
          {error && <div className="error-message">❌ {error}</div>}
          <button type="submit" className="submit-btn" disabled={loading}>
            {loading ? '登录中...' : '登录'}
          </button>
        </form>
        <div className="switch-link">
          还没有账号？ <button onClick={onSwitchToRegister} className="link-btn">立即注册</button>
        </div>
      </div>
    </div>
  );
}

export default Login;

