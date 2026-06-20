# 末端驿站包裹管理系统

## 项目结构

```
package-station-backend/   # Spring Boot 后端
package-station-frontend/  # Vue3 前端
TEST_CASES.md              # 测试用例文档
```

## 技术栈

**后端：** Spring Boot 2.7 + MyBatis Plus + XML + JDK 1.8 + MySQL  
**前端：** Vue 3 + Vite + Tailwind CSS + Pinia + Vue Router

## 快速启动

### 1. 初始化数据库

```bash
mysql -u root -p < package-station-backend/src/main/resources/sql/init.sql
```

修改 `package-station-backend/src/main/resources/application.yml` 中的数据库账号密码。

### 2. 启动后端

```bash
cd package-station-backend
mvn spring-boot:run
```

后端地址：http://localhost:8080

### 3. 启动前端

```bash
cd package-station-frontend
npm install
npm run dev
```

前端地址：http://localhost:5173

## 测试账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | 123456 | 管理员 |
| staff01 | 123456 | 管理员（驿站小哥） |
| user01 | 123456 | 普通用户（手机 13912345678） |

## 功能说明

- **包裹入库**：运单号、手机号、快递公司、货架位置、多图上传
- **包裹查询**：按手机号查询待取件包裹
- **出库管理**：确认取件，记录出库时间
- **逾期滞留**：入库超过48小时自动标记红色滞留
- **角色权限**：管理员左侧菜单后台 + 用户顶部导航前台
- **拓展功能**：数据概览、用户管理、快递公司、操作日志、修改密码

## 测试用例

详见 [TEST_CASES.md](./TEST_CASES.md)
