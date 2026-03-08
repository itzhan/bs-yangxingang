# 毕业生闲置物品循环交易平台 — API 文档

## 概述
- **Base URL**: `http://localhost:8086`
- **认证**: JWT Bearer Token
- **Content-Type**: `application/json`
- **统一返回格式**: `{ code: 200, message: "操作成功", data: T, timestamp: Long }`
- **分页返回**: `{ records: [], total, current, size }`

## 测试账号
| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |
| student1 ~ student10 | 123456 | 普通用户 |

---

## 1. 认证 `/api/auth`

### POST `/api/auth/login` — 登录
```json
// Request
{ "username": "admin", "password": "123456" }
// Response
{ "code": 200, "data": { "token": "eyJ...", "userInfo": { "id": 1, "username": "admin", "nickname": "系统管理员", "role": 1, ... } } }
```

### POST `/api/auth/register` — 注册
```json
// Request
{ "username": "newuser", "password": "123456", "nickname": "新用户", "phone": "13800000000", "email": "new@test.com", "studentId": "2021999", "school": "郑州西亚斯学院" }
```

### GET `/api/auth/info` — 获取当前用户信息 🔒

---

## 2. 用户 `/api/user`

### GET `/api/user/profile` — 我的资料 🔒
### PUT `/api/user/profile` — 更新资料 🔒
```json
{ "nickname": "新昵称", "phone": "13900000000", "email": "new@test.com", "avatar": "/uploads/xxx.jpg" }
```
### GET `/api/user/{id}` — 查看用户 🔒

---

## 3. 物品分类 `/api/categories` (公开)

### GET `/api/categories` — 全部分类
### GET `/api/categories/{id}` — 分类详情

---

## 4. 物品 `/api/items`

### GET `/api/items` — 物品列表 (公开)
| 参数 | 类型 | 说明 |
|------|------|------|
| page | int | 页码(默认1) |
| size | int | 每页数量(默认12) |
| categoryId | Long | 分类筛选 |
| keyword | String | 关键词搜索 |
| status | Integer | 状态筛选(1=在售) |
| sellerId | Long | 卖家筛选 |
| sort | String | 排序(price_asc/price_desc) |

### GET `/api/items/{id}` — 物品详情 (公开)
返回: `{ item, images, seller, category, isFavorited }`

### POST `/api/items` — 发布物品 🔒
```json
{ "title": "高数教材", "description": "保存完好", "price": 25.00, "originalPrice": 89.00, "categoryId": 1, "quality": 7, "campusArea": "新郑校区", "imageUrls": ["/uploads/1.jpg"] }
```

### PUT `/api/items/{id}` — 编辑物品 🔒
### DELETE `/api/items/{id}` — 删除物品 🔒
### PUT `/api/items/{id}/off-shelf` — 下架 🔒
### PUT `/api/items/{id}/re-list` — 重新上架 🔒
### GET `/api/items/my` — 我的物品 🔒 (参数: page, size, status)

---

## 5. 订单 `/api/orders` 🔒

### POST `/api/orders` — 下单
```json
{ "itemId": 1, "remark": "面交", "address": "图书馆一楼" }
```

### GET `/api/orders/{id}` — 订单详情
返回: `{ order, item, buyer, seller, buyerReviewed, sellerReviewed }`

### PUT `/api/orders/{id}/pay` — 支付
### PUT `/api/orders/{id}/ship` — 发货(卖家)
### PUT `/api/orders/{id}/confirm` — 确认收货(买家)
### PUT `/api/orders/{id}/cancel?reason=xxx` — 取消

### GET `/api/orders/my` — 我的订单
| 参数 | 说明 |
|------|------|
| page/size | 分页 |
| status | 状态筛选 |
| role | buyer/seller/all |

---

## 6. 收藏 `/api/favorites` 🔒

### POST `/api/favorites/{itemId}` — 添加收藏
### DELETE `/api/favorites/{itemId}` — 取消收藏
### GET `/api/favorites` — 我的收藏列表 (page, size)
### GET `/api/favorites/check/{itemId}` — 是否已收藏

---

## 7. 评价 `/api/reviews`

### POST `/api/reviews` — 提交评价 🔒
```json
{ "orderId": 1, "rating": 5, "content": "非常满意" }
```
### GET `/api/reviews/user/{userId}` — 用户评价列表
### GET `/api/reviews/my` — 我的评价 🔒

---

## 8. 交易历史 `/api/trade-history` (公开)

### GET `/api/trade-history/item/{itemId}` — 物品流转链
返回: `[{ history, fromUserName, toUserName }, ...]`

---

## 9. 公告 `/api/announcements` (公开)

### GET `/api/announcements` — 已发布公告列表
### GET `/api/announcements/{id}` — 公告详情

---

## 10. 文件上传 `/api/upload`

### POST `/api/upload` — 上传文件 (multipart/form-data, field: file)
返回: 文件访问 URL

---

## 11. 管理端 `/api/admin` 🔒👑 (需管理员权限)

### GET `/api/admin/stats` — 统计面板
返回: `{ totalOrders, completedOrders, pendingOrders, cancelledOrders, totalUsers, totalItems, onSaleItems, pendingAuditItems }`

### 用户管理
- GET `/api/admin/users` (page, size, keyword, status)
- PUT `/api/admin/users/{id}` — 编辑用户
- PUT `/api/admin/users/{id}/status?status=0|1` — 禁用/启用
- DELETE `/api/admin/users/{id}`

### 分类管理
- POST `/api/admin/categories` `{ "name": "教材教辅", "icon": "book", "sortOrder": 1 }`
- PUT `/api/admin/categories/{id}`
- DELETE `/api/admin/categories/{id}`

### 物品管理
- GET `/api/admin/items` (page, size, categoryId, keyword, status)
- PUT `/api/admin/items/{id}/audit?status=1|4&rejectReason=xxx` — 审核通过/不通过
- DELETE `/api/admin/items/{id}`

### 订单管理
- GET `/api/admin/orders` (page, size, status, keyword)

### 评价管理
- GET `/api/admin/reviews` (page, size)
- DELETE `/api/admin/reviews/{id}`

### 公告管理
- GET `/api/admin/announcements` (page, size, keyword)
- POST `/api/admin/announcements` `{ "title": "...", "content": "...", "type": 0, "isTop": 0, "status": 1 }`
- PUT `/api/admin/announcements/{id}`
- DELETE `/api/admin/announcements/{id}`

---

> 🔒 = 需要 `Authorization: Bearer <token>` 头
> 👑 = 需要管理员角色
