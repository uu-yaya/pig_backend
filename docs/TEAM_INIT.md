# 初始化文档

## 1. 环境要求

- Docker Desktop 已启动
- 本机已安装 Git
- 如需本地重新打包后端，需安装 JDK 17 和 Maven
- 默认端口未被占用：
  - `33306` MySQL
  - `36379` Redis
  - `8848` Nacos
  - `9999` Gateway
  - `5001` Monitor
  - `8888` 前端开发端口

## 2. 拉取代码

```bash
git clone https://cnb.cool/szu/Hundun/Platform /Users/你的用户名/Desktop/pig
cd /Users/你的用户名/Desktop/pig
```

前端仓库如果需要单独更新：

```bash
cd /Users/你的用户名/Desktop/pig/pig-ui
git pull origin master
```

## 3. 数据库初始化原则

不要只导入 [current-schema.sql](/Users/yayauu/Desktop/pig/db/current-schema.sql)。

原因：

- [current-schema.sql](/Users/yayauu/Desktop/pig/db/current-schema.sql) 只是一份 `pig` 库的结构快照
- `Nacos` 依赖的是单独的 `pig_config` 库
- `pig_config` 的建表和初始化数据在 [pig_config.sql](/Users/yayauu/Desktop/pig/db/pig_config.sql) 里
- 只导 `current-schema.sql` 会缺少 `pig_config.config_info` 及其配置内容，`Nacos` 无法正常启动

当前项目正确的数据库初始化顺序是：

1. [pig.sql](/Users/yayauu/Desktop/pig/db/pig.sql)
2. [pig_config.sql](/Users/yayauu/Desktop/pig/db/pig_config.sql)
3. 你的自定义表 SQL：[aaa.sql](/Users/yayauu/Desktop/pig/db/aaa.sql)
4. [custom-admin-seed.sql](/Users/yayauu/Desktop/pig/db/custom-admin-seed.sql)

说明：

- [current-schema.sql](/Users/yayauu/Desktop/pig/db/current-schema.sql) 和 [custom-schema.sql](/Users/yayauu/Desktop/pig/db/custom-schema.sql) 只是结构快照
- 这两份文件不作为团队初始化入口使用

## 4. 推荐初始化方式

推荐优先使用统一初始化脚本，而不是让组员手工判断该导哪些 SQL。

### 4.1 一键初始化脚本

脚本位置：

- [init-team-db.sh](/Users/yayauu/Desktop/pig/scripts/init-team-db.sh)

脚本默认会按以下顺序执行：

1. 启动 `pig-mysql` 和 `pig-redis`
2. 导入 `db/pig.sql`
3. 导入 `db/pig_config.sql`
4. 导入自定义业务表 SQL
5. 导入 `db/custom-admin-seed.sql`
6. 启动其余服务

默认情况下，脚本会查找：

- `db/aaa.sql`

如果你的自定义 SQL 不在这个位置，可以把路径作为参数传进去：

```bash
cd /Users/你的用户名/Desktop/pig
./scripts/init-team-db.sh /绝对路径/aaa.sql
```

当前仓库已经使用 `db/aaa.sql` 作为默认自定义 SQL，直接执行：

```bash
cd /Users/你的用户名/Desktop/pig
./scripts/init-team-db.sh
```

### 4.2 手工初始化方式

如果暂时不用脚本，再按下面手工步骤执行。

### 4.3 首次启动基础服务

```bash
cd /Users/你的用户名/Desktop/pig
docker compose up -d
```

说明：

- MySQL 镜像构建时会自动执行 [pig.sql](/Users/yayauu/Desktop/pig/db/pig.sql) 和 [pig_config.sql](/Users/yayauu/Desktop/pig/db/pig_config.sql)
- 这一步会自动准备好 `pig` 和 `pig_config` 两个库

### 4.4 导入自定义表

```bash
docker exec -i pig-mysql mysql -uroot -proot pig < /Users/你的用户名/Desktop/pig/db/aaa.sql
```

### 4.5 导入自定义角色/权限种子

```bash
docker exec -i pig-mysql mysql -uroot -proot pig < /Users/你的用户名/Desktop/pig/db/custom-admin-seed.sql
```

## 5. 如果是脏环境，建议重建

如果之前错误导入过 `current-schema.sql`，最省事的做法是直接重建，不要在错误基础上继续补。

```bash
cd /Users/你的用户名/Desktop/pig
docker compose down
docker rm -f pig-mysql pig-redis pig-register pig-gateway pig-auth pig-upms pig-monitor pig-codegen pig-quartz 2>/dev/null || true
docker compose up -d
docker exec -i pig-mysql mysql -uroot -proot pig < /Users/你的用户名/Desktop/pig/db/aaa.sql
docker exec -i pig-mysql mysql -uroot -proot pig < /Users/你的用户名/Desktop/pig/db/custom-admin-seed.sql
```

## 6. 启动前端

```bash
cd /Users/你的用户名/Desktop/pig/pig-ui
npm install
npm run dev -- --host 127.0.0.1 --port 8888
```

访问地址：

- 前端：[http://127.0.0.1:8888/](http://127.0.0.1:8888/)
- 网关：[http://127.0.0.1:9999/actuator/health](http://127.0.0.1:9999/actuator/health)
- Nacos：[http://127.0.0.1:8848/nacos](http://127.0.0.1:8848/nacos)
- Monitor：[http://127.0.0.1:5001](http://127.0.0.1:5001)

## 7. 启动后检查

### 7.1 查看容器状态

```bash
docker compose ps
```

### 7.2 查看 Nacos 是否健康

```bash
curl -s http://127.0.0.1:8848/nacos/actuator/health
```

### 7.3 查看网关是否健康

```bash
curl -i http://127.0.0.1:9999/actuator/health
```

### 7.4 检查 `pig_config` 是否存在

```bash
docker exec -it pig-mysql mysql --default-character-set=utf8mb4 -uroot -proot
```

进入 MySQL 后执行：

```sql
SHOW DATABASES;
USE pig_config;
SHOW TABLES;
SELECT data_id FROM config_info ORDER BY id;
```

正常情况下应至少能看到这些配置：

- `application-dev.yml`
- `pig-auth-dev.yml`
- `pig-codegen-dev.yml`
- `pig-gateway-dev.yml`
- `pig-monitor-dev.yml`
- `pig-upms-biz-dev.yml`
- `pig-quartz-dev.yml`

## 8. 常见错误

### 8.1 只导了 `current-schema.sql`

现象：

- `Nacos` 起不来
- `pig-register` 日志报配置表或配置项缺失

原因：

- [current-schema.sql](/Users/yayauu/Desktop/pig/db/current-schema.sql) 没有 `pig_config` 库和 `config_info` 初始化数据

解决：

- 按本文档第 5 节重建环境

### 8.2 中文显示为乱码或 `????`

进入 MySQL 后执行：

```sql
SET NAMES utf8mb4;
```

或者重新进入：

```bash
docker exec -it pig-mysql mysql --default-character-set=utf8mb4 -uroot -proot pig
```

### 8.3 前端能打开，但接口不通

先确认以下服务是否正常：

- `pig-register`
- `pig-gateway`
- `pig-upms`
- `pig-auth`

可用命令：

```bash
docker compose ps
docker logs --tail=120 pig-register
docker logs --tail=120 pig-gateway
docker logs --tail=120 pig-upms
docker logs --tail=120 pig-auth
```

## 9. 结论

给组员初始化时，请使用项目默认 SQL 初始化链路：

- [pig.sql](/Users/yayauu/Desktop/pig/db/pig.sql)
- [pig_config.sql](/Users/yayauu/Desktop/pig/db/pig_config.sql)
- [aaa.sql](/Users/yayauu/Desktop/pig/db/aaa.sql)
- [custom-admin-seed.sql](/Users/yayauu/Desktop/pig/db/custom-admin-seed.sql)

不要把 [current-schema.sql](/Users/yayauu/Desktop/pig/db/current-schema.sql) 当成唯一初始化文件。
