import React, { useState } from 'react';
import './TestConnection.css';
import { testConnection, testHealth } from '../services/api';

/**
 * 联通测试组件
 * 用于测试前后端连接、Redis和RabbitMQ是否正常工作
 */
function TestConnection() {
  // 使用React Hooks管理组件状态
  const [pingResult, setPingResult] = useState(null);  // 基础联通测试结果
  const [healthResult, setHealthResult] = useState(null);  // 完整健康检查结果
  const [loading, setLoading] = useState(false);  // 加载状态

  /**
   * 测试基础联通
   * 调用后端的ping接口，测试前后端基本连接
   */
  const handlePing = async () => {
    setLoading(true);
    setPingResult(null);
    try {
      const result = await testConnection();
      setPingResult({
        success: true,
        data: result
      });
    } catch (error) {
      setPingResult({
        success: false,
        error: error.message || '连接失败，请检查后端服务是否启动'
      });
    } finally {
      setLoading(false);
    }
  };

  /**
   * 测试完整健康检查
   * 调用后端的health接口，测试Redis和RabbitMQ连接
   */
  const handleHealthCheck = async () => {
    setLoading(true);
    setHealthResult(null);
    try {
      const result = await testHealth();
      setHealthResult({
        success: true,
        data: result
      });
    } catch (error) {
      setHealthResult({
        success: false,
        error: error.message || '健康检查失败'
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="test-connection">
      <h2>🔗 服务联通测试</h2>
      
      {/* 基础联通测试区域 */}
      <div className="test-section">
        <h3>基础连接测试</h3>
        <p className="test-description">测试前后端基本连接是否正常</p>
        <button 
          onClick={handlePing} 
          disabled={loading}
          className="test-button"
        >
          {loading ? '测试中...' : '测试连接'}
        </button>
        
        {/* 显示测试结果 */}
        {pingResult && (
          <div className={`result-box ${pingResult.success ? 'success' : 'error'}`}>
            {pingResult.success ? (
              <div>
                <p>✅ {pingResult.data.message}</p>
                <p className="timestamp">时间戳: {new Date(pingResult.data.timestamp).toLocaleString()}</p>
              </div>
            ) : (
              <p>❌ {pingResult.error}</p>
            )}
          </div>
        )}
      </div>

      {/* 完整健康检查区域 */}
      <div className="test-section">
        <h3>完整健康检查</h3>
        <p className="test-description">测试Redis和RabbitMQ连接状态</p>
        <button 
          onClick={handleHealthCheck} 
          disabled={loading}
          className="test-button"
        >
          {loading ? '检查中...' : '健康检查'}
        </button>
        
        {/* 显示健康检查结果 */}
        {healthResult && (
          <div className={`result-box ${healthResult.success ? 'success' : 'error'}`}>
            {healthResult.success ? (
              <div className="health-details">
                <p>✅ 服务状态: {healthResult.data.status}</p>
                
                {/* Redis状态 */}
                <div className="service-status">
                  <strong>Redis状态:</strong>
                  <span className={healthResult.data.redis?.status === 'success' ? 'status-success' : 'status-error'}>
                    {healthResult.data.redis?.status === 'success' ? '✅' : '❌'} 
                    {healthResult.data.redis?.message}
                  </span>
                </div>
                
                {/* RabbitMQ状态 */}
                <div className="service-status">
                  <strong>RabbitMQ状态:</strong>
                  <span className={healthResult.data.rabbitmq?.status === 'success' ? 'status-success' : 'status-error'}>
                    {healthResult.data.rabbitmq?.status === 'success' ? '✅' : '❌'} 
                    {healthResult.data.rabbitmq?.message}
                  </span>
                </div>
              </div>
            ) : (
              <p>❌ {healthResult.error}</p>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

export default TestConnection;

