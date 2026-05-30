# 咖啡厅座位预约系统 — 用户角色模块

技术栈：**Java 17 + Spring Boot 3.2 + Vue 3 (Vite) + Element Plus + Axios**

数据存储使用进程内 `ConcurrentHashMap`（无需数据库即可运行），重启后数据会重置；如需持久化可替换为 JPA + MySQL/H2。

## 目录结构

```
site/
├── backend/                    # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/coffee/reservation/
│       ├── ReservationApplication.java
│       ├── config/CorsConfig.java
│       ├── controller/{SeatController, ReservationController, GlobalExceptionHandler}.java
│       ├── dto/{ApiResponse, ReservationRequest, RatingRequest}.java
│       ├── entity/{Seat, Reservation}.java
│       └── service/{SeatService, ReservationService}.java
└── frontend/                   # Vue 3 前端
    ├── package.json / vite.config.js / index.html
    └── src/
        ├── main.js / style.css / App.vue
        ├── router/index.js
        ├── api/{http.js, reservation.js}
        └── views/{SeatReservation.vue, MyReservations.vue}
```

## 启动方式

### 1. 启动后端（默认端口 8080）

```bash
cd backend
mvn spring-boot:run
```

启动后会自动初始化 4 行 × 6 列共 24 个座位。

### 2. 启动前端（默认端口 5173）

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`。Vite 会通过代理把 `/api/**` 转发到 `http://localhost:8080`。

## 核心 REST 接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET  | `/api/seats` | 获取座位列表（含状态） |
| POST | `/api/reservations` | 创建预约 |
| GET  | `/api/reservations/me?userId=1` | 我的预约列表 |
| POST | `/api/reservations/{id}/cancel` | 取消预约 |
| POST | `/api/reservations/{id}/checkin` | 签到 |
| POST | `/api/reservations/{id}/rate` | 评价 |

统一返回结构：`{ code, message, data }`。

## 功能演示路径

1. 进入「座位预约」页 → 点击绿色（空闲）座位 → 弹出表单选时段 → 提交 → 座位变为「已预约」。
2. 进入「我的预约」页 → 列表显示该预约（状态：已预约）。
3. 点击「签到」→ 状态变为「已签到」，座位状态变为「使用中」。
4. 点击「评价」→ 弹窗选择 1-5 星并填写评论 → 提交后状态变为「已完成」。
5. 对状态为「已预约」的记录点击「取消」→ 状态变「已取消」，座位释放为「空闲」。

## 状态机

- 座位：`FREE` ↔ `RESERVED` ↔ `OCCUPIED`
- 预约：`BOOKED` → `CHECKED_IN` → `COMPLETED`，或 `BOOKED` → `CANCELLED`

## 关键实现说明

- **可视化座位布局**：按 `row/col` 分组，使用 flex 网格渲染彩色色块，悬浮高亮，点击空闲座位才会触发预约弹窗。
- **时间冲突校验**：后端 `ReservationService#create` 检查同一座位下与现存「已预约/已签到」记录是否时段交叠，冲突返回 409。
- **统一反馈**：前端 `api/http.js` 拦截器根据 `code` 与 `message` 自动调用 `ElMessage` 提示成功/失败，业务代码无需重复处理。
- **按钮可用性**：列表中「取消」「签到」「评价」按钮按当前状态自动 `disabled`，避免非法操作。
