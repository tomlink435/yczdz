import React, { useState, useEffect } from 'react';
import './App.css';
import TestConnection from './components/TestConnection';
import BuddyRequestList from './components/BuddyRequestList';
import CreateBuddyRequest from './components/CreateBuddyRequest';
import HomePage from './components/HomePage';
import Login from './components/Login';
import Register from './components/Register';
import MyRequests from './components/MyRequests';
import MyApplications from './components/MyApplications';

/**
 * 主应用组件
 * 这是React应用的根组件
 */
function App() {
  const [activeTab, setActiveTab] = useState('home'); // 'home', 'requests', 'create', 'my', 'test', 'login', 'register'
  const [refreshKey, setRefreshKey] = useState(0); // 用于强制刷新列表
  const [user, setUser] = useState(null); // 当前登录用户

  // 从localStorage加载用户信息
  useEffect(() => {
    const savedUser = localStorage.getItem('user');
    if (savedUser) {
      try {
        setUser(JSON.parse(savedUser));
      } catch (e) {
        console.error('解析用户信息失败:', e);
      }
    }

    // 监听Token过期事件，自动跳转到登录页面
    const handleTokenExpired = () => {
      setUser(null);
      setActiveTab('login');
    };

    window.addEventListener('tokenExpired', handleTokenExpired);

    // 清理事件监听器
    return () => {
      window.removeEventListener('tokenExpired', handleTokenExpired);
    };
  }, []);

  /**
   * 发布成功后刷新列表
   */
  const handleCreateSuccess = () => {
    setActiveTab('my');
    setRefreshKey(prev => prev + 1); // 触发列表刷新
  };

  /**
   * 登录成功回调
   */
  const handleLoginSuccess = (userData) => {
    setUser(userData);
    setActiveTab('home');
  };

  /**
   * 注册成功回调（自动登录）
   */
  const handleRegisterSuccess = (userData) => {
    setUser(userData);
    setActiveTab('home');
  };

  /**
   * 退出登录
   */
  const handleLogout = async () => {
    // 调用后端登出接口（可选）
    try {
      const { logout } = await import('./services/api');
      await logout();
    } catch (err) {
      console.warn('登出接口调用失败:', err);
    }
    
    // 清除本地存储
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
    setActiveTab('home');
  };

  return (
    <div className="App">
      {/* 应用头部 */}
      <header className="app-header">
        <h1>🏃 盐城找搭子</h1>
        <p className="subtitle">找到志同道合的伙伴，一起探索盐城</p>
        {user ? (
          <div className="user-info">
            <span>欢迎，{user.nickname || user.username}</span>
            <button onClick={handleLogout} className="logout-btn">退出</button>
          </div>
        ) : (
          <div className="auth-buttons">
            <button onClick={() => setActiveTab('login')} className="auth-btn">
              登录
            </button>
            <button onClick={() => setActiveTab('register')} className="auth-btn">
              注册
            </button>
          </div>
        )}
      </header>

      {/* 导航标签 */}
      <nav className="app-nav">
        <button 
          className={activeTab === 'home' ? 'nav-btn active' : 'nav-btn'}
          onClick={() => setActiveTab('home')}
        >
          🏠 首页
        </button>
        <button 
          className={activeTab === 'requests' ? 'nav-btn active' : 'nav-btn'}
          onClick={() => setActiveTab('requests')}
        >
          找搭子列表
        </button>
        {user && (
          <>
            <button 
              className={activeTab === 'my' ? 'nav-btn active' : 'nav-btn'}
              onClick={() => setActiveTab('my')}
            >
              📋 我的需求
            </button>
            <button 
              className={activeTab === 'applications' ? 'nav-btn active' : 'nav-btn'}
              onClick={() => setActiveTab('applications')}
            >
              📝 我的申请
            </button>
          </>
        )}
        <button 
          className={activeTab === 'test' ? 'nav-btn active' : 'nav-btn'}
          onClick={() => setActiveTab('test')}
        >
          服务测试
        </button>
      </nav>

      {/* 主要内容区域 */}
      <main className="app-main">
        {activeTab === 'login' ? (
          <Login 
            onLoginSuccess={handleLoginSuccess}
            onSwitchToRegister={() => setActiveTab('register')}
          />
        ) : activeTab === 'register' ? (
          <Register 
            onRegisterSuccess={handleRegisterSuccess}
            onSwitchToLogin={() => setActiveTab('login')}
          />
        ) : activeTab === 'home' ? (
          <HomePage onPublishClick={() => setActiveTab('create')} />
        ) : activeTab === 'requests' ? (
          <BuddyRequestList key={refreshKey} />
        ) : activeTab === 'create' ? (
          user ? (
            <CreateBuddyRequest 
              onSuccess={handleCreateSuccess}
              onCancel={() => setActiveTab('my')}
              userId={user.id}
            />
          ) : (
            <div style={{textAlign: 'center', padding: '40px', color: 'white'}}>
              <p>请先登录</p>
              <button onClick={() => setActiveTab('login')} className="auth-btn">去登录</button>
            </div>
          )
        ) : activeTab === 'my' ? (
          user ? (
            <MyRequests userId={user.id} />
          ) : (
            <div style={{textAlign: 'center', padding: '40px', color: 'white'}}>
              <p>请先登录</p>
              <button onClick={() => setActiveTab('login')} className="auth-btn">去登录</button>
            </div>
          )
        ) : activeTab === 'applications' ? (
          user ? (
            <MyApplications userId={user.id} />
          ) : (
            <div style={{textAlign: 'center', padding: '40px', color: 'white'}}>
              <p>请先登录</p>
              <button onClick={() => setActiveTab('login')} className="auth-btn">去登录</button>
            </div>
          )
        ) : (
          <TestConnection />
        )}
      </main>

      {/* 应用底部 */}
      <footer className="app-footer">
        <p>© 2024 盐城找搭子 | 技术栈: Spring Boot + React + Redis + RabbitMQ</p>
      </footer>
    </div>
  );
}

export default App;
