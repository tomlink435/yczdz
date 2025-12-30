import axios from 'axios';

// 配置axios实例，设置基础URL和后端API地址
const api = axios.create({
  baseURL: 'http://localhost:8080/api',  // 后端API基础地址
  timeout: 10000,  // 请求超时时间（10秒）
  headers: {
    'Content-Type': 'application/json',  // 请求头，指定JSON格式
  }
});

// 请求拦截器：自动添加Token到请求头
api.interceptors.request.use(
  (config) => {
    // 从localStorage获取token
    const token = localStorage.getItem('token');
    if (token) {
      // 在请求头中添加Authorization
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器：处理401未授权错误
api.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    // 如果返回401未授权，清除token并跳转到登录页
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      // Token过期或无效，自动跳转到登录页面
      // 注意：这里使用window.location会导致页面刷新，如果使用React Router可以使用navigate
      if (window.location.pathname !== '/login' && window.location.pathname !== '/register') {
        // 触发自定义事件，让App组件切换到登录页面
        window.dispatchEvent(new CustomEvent('tokenExpired'));
      }
    }
    return Promise.reject(error);
  }
);

/**
 * 基础联通测试接口
 * 测试前后端基本连接
 */
export const testConnection = async () => {
  try {
    const response = await api.get('/test/ping');
    return response.data;
  } catch (error) {
    // 处理错误，抛出友好的错误信息
    if (error.response) {
      // 服务器返回了错误响应
      throw new Error(`服务器错误: ${error.response.status}`);
    } else if (error.request) {
      // 请求已发出但没有收到响应（可能是后端服务未启动）
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      // 其他错误
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 完整健康检查接口
 * 测试Redis和RabbitMQ连接状态
 */
export const testHealth = async () => {
  try {
    const response = await api.get('/test/health');
    return response.data;
  } catch (error) {
    if (error.response) {
      throw new Error(`服务器错误: ${error.response.status}`);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 获取所有找搭子需求列表
 */
export const getBuddyRequests = async (category = null, status = null) => {
  try {
    const params = {};
    if (category) params.category = category;
    if (status) params.status = status;
    
    const response = await api.get('/buddy-requests', { params });
    return response.data;
  } catch (error) {
    if (error.response) {
      throw new Error(`服务器错误: ${error.response.status}`);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 根据ID获取找搭子需求详情
 */
export const getBuddyRequestById = async (id) => {
  try {
    const response = await api.get(`/buddy-requests/${id}`);
    return response.data;
  } catch (error) {
    if (error.response) {
      throw new Error(`服务器错误: ${error.response.status}`);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 获取所有用户列表
 */
export const getUsers = async () => {
  try {
    const response = await api.get('/users');
    return response.data;
  } catch (error) {
    if (error.response) {
      throw new Error(`服务器错误: ${error.response.status}`);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 搜索找搭子需求
 * 支持关键词、分类、状态、地点搜索
 */
export const searchBuddyRequests = async (keyword = null, category = null, status = null, location = null) => {
  try {
    const params = {};
    if (keyword) params.keyword = keyword;
    if (category) params.category = category;
    if (status) params.status = status;
    if (location) params.location = location;
    
    const response = await api.get('/buddy-requests/search', { params });
    return response.data;
  } catch (error) {
    if (error.response) {
      throw new Error(`服务器错误: ${error.response.status}`);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 创建找搭子需求
 * 发布新的找搭子需求
 */
export const createBuddyRequest = async (requestData) => {
  try {
    const response = await api.post('/buddy-requests', requestData);
    return response.data;
  } catch (error) {
    if (error.response) {
      const errorMessage = error.response.data?.message || `服务器错误: ${error.response.status}`;
      throw new Error(errorMessage);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 申请加入找搭子需求
 * 使用Redis分布式锁防止并发申请
 */
export const applyForRequest = async (buddyRequestId, applicantId, message = '') => {
  try {
    const response = await api.post('/applications', {
      buddyRequestId,
      applicantId,
      message
    });
    return response.data;
  } catch (error) {
    if (error.response) {
      const errorMessage = error.response.data?.message || `服务器错误: ${error.response.status}`;
      throw new Error(errorMessage);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 检查用户是否已申请某个需求
 */
export const checkApplication = async (requestId, applicantId) => {
  try {
    const response = await api.get(`/applications/check/${requestId}/${applicantId}`);
    return response.data;
  } catch (error) {
    if (error.response) {
      const errorMessage = error.response.data?.message || `服务器错误: ${error.response.status}`;
      throw new Error(errorMessage);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 批量检查用户对多个需求的申请状态
 */
export const checkApplicationsBatch = async (applicantId, requestIds) => {
  try {
    const response = await api.post('/applications/check/batch', requestIds, {
      params: { applicantId }
    });
    return response.data;
  } catch (error) {
    if (error.response) {
      const errorMessage = error.response.data?.message || `服务器错误: ${error.response.status}`;
      throw new Error(errorMessage);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 通过申请
 */
export const acceptApplication = async (applicationId) => {
  try {
    const response = await api.post(`/applications/${applicationId}/accept`);
    return response.data;
  } catch (error) {
    if (error.response) {
      const errorMessage = error.response.data?.message || `服务器错误: ${error.response.status}`;
      throw new Error(errorMessage);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 拒绝申请
 */
export const rejectApplication = async (applicationId) => {
  try {
    const response = await api.post(`/applications/${applicationId}/reject`);
    return response.data;
  } catch (error) {
    if (error.response) {
      const errorMessage = error.response.data?.message || `服务器错误: ${error.response.status}`;
      throw new Error(errorMessage);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 获取某个用户的所有申请
 */
export const getApplicationsByUserId = async (userId) => {
  try {
    const response = await api.get(`/applications/user/${userId}`);
    return response.data;
  } catch (error) {
    if (error.response) {
      throw new Error(`服务器错误: ${error.response.status}`);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 获取某个需求的所有申请
 */
export const getApplicationsByRequestId = async (requestId) => {
  try {
    const response = await api.get(`/applications/request/${requestId}`);
    return response.data;
  } catch (error) {
    if (error.response) {
      throw new Error(`服务器错误: ${error.response.status}`);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 获取最热门的找搭子需求（首页推荐）
 */
export const getHotRequests = async (limit = 10) => {
  try {
    const response = await api.get('/buddy-requests/hot', { params: { limit } });
    return response.data;
  } catch (error) {
    if (error.response) {
      throw new Error(`服务器错误: ${error.response.status}`);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 用户注册
 */
export const register = async (userData) => {
  try {
    const response = await api.post('/users/register', userData);
    return response.data;
  } catch (error) {
    if (error.response) {
      const errorMessage = error.response.data?.message || `服务器错误: ${error.response.status}`;
      throw new Error(errorMessage);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 用户登录
 */
export const login = async (username, password) => {
  try {
    const response = await api.post('/users/login', { username, password });
    return response.data;
  } catch (error) {
    if (error.response) {
      const errorMessage = error.response.data?.message || `服务器错误: ${error.response.status}`;
      throw new Error(errorMessage);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 用户登出
 */
export const logout = async () => {
  try {
    const response = await api.post('/users/logout');
    return response.data;
  } catch (error) {
    // 登出失败不影响前端清除token
    console.warn('登出接口调用失败:', error);
    return { status: 'success' };
  }
};

/**
 * 记录需求被查看（用于更新热度分数）
 */
export const recordRequestView = async (requestId) => {
  try {
    const response = await api.post(`/buddy-requests/${requestId}/view`);
    return response.data;
  } catch (error) {
    // 查看记录失败不影响主流程，静默处理
    console.warn('记录查看失败:', error);
  }
};

/**
 * 获取用户发布的所有需求
 */
export const getMyRequests = async (userId) => {
  try {
    const response = await api.get(`/buddy-requests/my/${userId}`);
    return response.data;
  } catch (error) {
    if (error.response) {
      throw new Error(`服务器错误: ${error.response.status}`);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 更新需求
 */
export const updateRequest = async (requestId, requestData) => {
  try {
    const response = await api.put(`/buddy-requests/${requestId}`, requestData);
    return response.data;
  } catch (error) {
    if (error.response) {
      const errorMessage = error.response.data?.message || `服务器错误: ${error.response.status}`;
      throw new Error(errorMessage);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

/**
 * 删除需求
 */
export const deleteRequest = async (requestId) => {
  try {
    const response = await api.delete(`/buddy-requests/${requestId}`);
    return response.data;
  } catch (error) {
    if (error.response) {
      const errorMessage = error.response.data?.message || `服务器错误: ${error.response.status}`;
      throw new Error(errorMessage);
    } else if (error.request) {
      throw new Error('无法连接到后端服务，请确保后端服务已启动');
    } else {
      throw new Error('请求失败: ' + error.message);
    }
  }
};

