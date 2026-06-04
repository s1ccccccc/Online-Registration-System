# 前端启动说明

## 技术栈

Vue 3、TypeScript、Vite。

## 安装依赖

```powershell
cd frontend
npm install
```

## 启动开发服务

```powershell
npm run dev
```

默认访问：`http://localhost:5173`。

## API 地址

默认请求 `http://localhost:8080/api`。如需修改：

```powershell
$env:VITE_API_BASE="http://localhost:8080/api"
npm run dev
```

## 构建

```powershell
npm run build
```
