# API 文档

Base URL：`http://localhost:8080/api`

需要登录的接口使用请求头：

```http
Authorization: Bearer <token>
```

## 状态码

| 状态码 | 说明 |
| --- | --- |
| 200 | 请求成功 |
| 400 | 参数错误或业务前置条件不满足 |
| 401 | 未登录、token 无效或过期 |
| 403 | 已登录但业务规则禁止操作，例如超过 30 分钟取消窗口 |
| 404 | 资源不存在 |
| 409 | 业务冲突，例如重复预约、号源已满 |
| 500 | 服务器内部错误 |

错误响应示例：

```json
{
  "timestamp": "2026-06-04T12:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "同一就诊人同一科室同一天只能预约一次",
  "path": "/api/appointments"
}
```

## 注册

`POST /auth/register`

请求：

```json
{
  "phone": "13800000000",
  "email": "patient@example.com",
  "password": "123456"
}
```

说明：手机号或邮箱至少填写一项。

响应：

```json
{
  "userId": 1,
  "phone": "13800000000",
  "email": "patient@example.com",
  "token": "b8d9f2f4c0e04f6d9d1a9f3f8a2b4c6d"
}
```

## 登录

`POST /auth/login`

请求：

```json
{
  "account": "13800000000",
  "password": "123456"
}
```

响应同注册接口。

## 科室列表

`GET /departments`

响应：

```json
[
  {
    "id": 1,
    "name": "内科",
    "description": "常见内科疾病、慢病管理、呼吸与消化系统初诊。"
  }
]
```

## 科室医生列表

`GET /departments/{departmentId}/doctors`

响应：

```json
[
  {
    "id": 1,
    "departmentId": 1,
    "name": "张明",
    "title": "主任医师",
    "specialty": "高血压、糖尿病、慢性咳嗽",
    "profile": "从事内科临床工作二十年，擅长慢病综合管理。"
  }
]
```

## 医生排班查询

`GET /doctors/{doctorId}/schedules`

响应：

```json
[
  {
    "id": 1,
    "doctorId": 1,
    "workDate": "2026-06-05",
    "period": "AM",
    "periodLabel": "上午",
    "totalQuota": 15,
    "availableQuota": 15,
    "status": "AVAILABLE",
    "statusLabel": "可预约"
  }
]
```

号源状态：`AVAILABLE` 可预约、`FULL` 已约满、`SUSPENDED` 停诊。

## 就诊人列表

`GET /patients`

响应：

```json
[
  {
    "id": 1,
    "name": "王小明",
    "idCardNo": "110101199001011234",
    "phone": "13800000000"
  }
]
```

## 新增就诊人

`POST /patients`

请求：

```json
{
  "name": "王小明",
  "idCardNo": "110101199001011234",
  "phone": "13800000000"
}
```

响应：

```json
{
  "id": 1,
  "name": "王小明",
  "idCardNo": "110101199001011234",
  "phone": "13800000000"
}
```

## 提交预约

`POST /appointments`

请求：

```json
{
  "patientId": 1,
  "scheduleSlotId": 1
}
```

响应：

```json
{
  "id": 1,
  "appointmentNo": "REG20260604123000123456",
  "patientId": 1,
  "patientName": "王小明",
  "departmentId": 1,
  "departmentName": "内科",
  "doctorId": 1,
  "doctorName": "张明",
  "doctorTitle": "主任医师",
  "scheduleSlotId": 1,
  "visitDate": "2026-06-05",
  "period": "AM",
  "periodLabel": "上午",
  "status": "PENDING",
  "statusLabel": "待就诊",
  "createdAt": "2026-06-04T12:30:00",
  "cancelledAt": null,
  "cancellable": true
}
```

业务错误：

| 场景 | 状态码 | message |
| --- | --- | --- |
| 就诊人不属于当前账号 | 400 | 就诊人不存在或不属于当前账号 |
| 号源不可预约 | 409 | 当前号源不可预约 |
| 重复预约 | 409 | 同一就诊人同一科室同一天只能预约一次 |
| 号源不在未来 7 天 | 400 | 只能预约未来7天内号源 |

## 查询预约记录

`GET /appointments`

响应：同提交预约响应对象数组。

## 查询预约详情

`GET /appointments/{id}`

响应：同提交预约响应对象。

## 取消预约

`POST /appointments/{id}/cancel`

响应：同提交预约响应对象，状态变为 `CANCELLED`。

业务规则：预约创建后 30 分钟内可以取消，超过后返回 `403`。
