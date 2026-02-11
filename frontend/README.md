# 学生管理系统 - 前端

基于 Vue 3 + Vite 构建的现代化学生管理系统前端界面，采用 Apple 风格设计。

## 技术栈

- **框架**: Vue 3 (Composition API)
- **构建工具**: Vite
- **HTTP 客户端**: Axios
- **图标**: Font Awesome
- **样式**: 原生 CSS (Apple 设计风格)

## 项目结构

```
frontend/
├── src/
│   ├── api/                  # API 接口层
│   │   ├── request.js        # Axios 实例配置
│   │   └── student.js        # 学生相关 API
│   ├── components/           # 公共组件
│   │   ├── Sidebar.vue       # 侧边栏导航
│   │   ├── StatsCards.vue    # 统计卡片
│   │   ├── StudentTable.vue  # 学生列表表格
│   │   └── StudentForm.vue   # 学生表单弹窗
│   ├── views/                # 页面视图
│   │   └── Dashboard.vue     # 主控制面板
│   ├── App.vue               # 根组件
│   └── main.js               # 入口文件
├── index.html                # HTML 模板
├── vite.config.js            # Vite 配置
└── package.json              # 项目依赖
```

## 功能特性

### 已实现功能

- ✅ 学生列表展示
- ✅ 学生信息搜索（按姓名）
- ✅ 新增学生
- ✅ 编辑学生信息
- ✅ 删除学生
- ✅ 批量删除学生
- ✅ 统计数据展示
- ✅ 响应式 Apple 风格 UI

### 接口对接

所有功能已完整对接后端 API：

- `GET /api/students` - 获取所有学生
- `GET /api/students/search?name=xxx` - 按姓名搜索
- `POST /api/students` - 创建学生
- `PUT /api/students/{id}` - 更新学生
- `DELETE /api/students/{id}` - 删除学生
- `DELETE /api/students/batch` - 批量删除

## 快速开始

### 前置要求

- Node.js >= 16.0.0
- npm 或 yarn

### 安装依赖

```bash
cd frontend
npm install
```

### 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:5173

### 构建生产版本

```bash
npm run build
```

## 配置说明

### API 代理配置

在 `vite.config.js` 中配置了 API 代理，将 `/api` 请求转发到后端服务器：

```javascript
server: {
  port: 5173,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

如果后端服务器地址不是 `http://localhost:8080`，请修改此配置。

## 使用说明

### 1. 查看学生列表

启动应用后，主界面会自动加载所有学生数据。

### 2. 搜索学生

在顶部搜索框输入学生姓名，系统会实时搜索并显示匹配的学生。

### 3. 新增学生

1. 点击右上角"新增学生"按钮
2. 填写学生信息（学号和姓名为必填项）
3. 点击"创建"按钮保存

### 4. 编辑学生

1. 在学生列表中点击编辑图标（笔形图标）
2. 修改学生信息
3. 点击"保存"按钮更新

### 5. 删除学生

**单个删除**：点击学生行的删除图标（垃圾桶图标）

**批量删除**：
1. 勾选要删除的学生
2. 点击顶部"批量删除"按钮
3. 确认删除操作

## 设计说明

### 颜色规范

- 主色调: `#0071E3` (Apple Blue)
- 成功色: `#34C759` (Green)
- 警告色: `#FF9F0A` (Orange)
- 危险色: `#FF3B30` (Red)
- 背景色: `#F5F5F7` (Light Gray)

### 组件说明

#### Sidebar.vue
侧边栏导航组件，包含：
- Logo 和应用名称
- 导航菜单
- 用户信息

#### StatsCards.vue
统计卡片组件，展示：
- 总学生数（动态计算）
- 出勤率（模拟数据）
- 本学期课程（模拟数据）
- 待处理事项（模拟数据）

#### StudentTable.vue
学生列表表格组件，功能：
- 展示学生信息
- 多选功能
- 编辑/删除操作
- 头像展示（使用 DiceBear API）

#### StudentForm.vue
学生表单弹窗组件，功能：
- 新增/编辑模式切换
- 表单验证
- 数据提交

## 注意事项

1. **后端服务**: 使用前请确保后端服务已启动并运行在 `http://localhost:8080`
2. **CORS**: 如果遇到跨域问题，请检查后端 CORS 配置
3. **数据格式**: 确保后端返回的数据格式符合 API 文档规范
4. **浏览器**: 建议使用现代浏览器（Chrome、Firefox、Edge 等）

## 开发建议

### 添加新功能

1. 在 `src/api/student.js` 中添加新的 API 方法
2. 在相应组件中调用 API
3. 更新 UI 展示

### 样式修改

所有样式都使用 CSS 变量定义，可在 `App.vue` 中统一修改：

```css
:root {
  --primary: #0071E3;
  --text-main: #1D1D1F;
  /* ... */
}
```

## 后续优化建议

- [ ] 添加分页功能
- [ ] 实现更多筛选条件（专业、班级等）
- [ ] 添加数据导出功能
- [ ] 实现用户登录认证
- [ ] 添加数据可视化图表
- [ ] 移动端适配优化

## 问题排查

### 无法连接后端

1. 检查后端服务是否启动
2. 检查 `vite.config.js` 中的代理配置
3. 查看浏览器控制台的网络请求

### 数据显示异常

1. 检查后端返回数据格式
2. 查看浏览器控制台的错误信息
3. 检查 API 响应拦截器逻辑

## 许可

MIT License
