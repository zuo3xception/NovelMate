# NovelMate 项目基础设施实现计划 (Java v2.0)

> **执行序号**: 001 | **优先级**: P0 | **状态**: ✅ 已完成

**Goal:** 搭建 NovelMate 项目的基础设施，包括后端骨架、前端骨架、数据库配置、Docker 环境，为后续功能开发奠定基础。

**Architecture:** 采用模块化单体架构，Spring Boot 3.2.x 后端 + Vue3 前端，MySQL 存储结构化数据，ChromaDB 存储向量数据，Redis 提供缓存服务，Docker Compose 统一部署。

**Tech Stack:** Java 17, Spring Boot 3.2.x, Spring Data JPA, MySQL 8.0, ChromaDB, Redis, Vue 3, TypeScript, Vite, Pinia, Element Plus, Docker, Docker Compose

---

## 文件结构

### 后端文件
```
novelmate-backend/
├── src/
│   ├── main/
│   │   ├── java/com/myagent/novelmate/
│   │   │   ├── NovelmateApplication.java
│   │   │   ├── config/
│   │   │   │   ├── AppConfig.java
│   │   │   │   ├── DatabaseConfig.java
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── controller/
│   │   │   │   └── HealthController.java
│   │   │   ├── model/
│   │   │   │   └── BaseEntity.java
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── dto/
│   │   │   └── exception/
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── application-prod.yml
│   └── test/
│       └── java/com/myagent/novelmate/
├── pom.xml
├── Dockerfile
└── .gitignore
```

### 前端文件
```
novelmate-frontend/
├── src/
│   ├── main.ts
│   ├── App.vue
│   ├── router/
│   │   └── index.ts
│   ├── stores/
│   │   └── index.ts
│   ├── api/
│   │   └── index.ts
│   ├── utils/
│   │   └── request.ts
│   ├── styles/
│   │   └── global.scss
│   └── types/
│       └── common.ts
├── public/
│   └── favicon.ico
├── index.html
├── vite.config.ts
├── tsconfig.json
├── package.json
├── .env.example
├── Dockerfile
└── nginx.conf
```

### 根目录文件
```
novelmate/
├── docker-compose.yml
├── docker-compose.prod.yml
├── .env.example
├── scripts/
│   ├── build-backend.sh
│   ├── build-frontend.sh
│   └── build-all.sh
└── jenkins/
    └── Jenkinsfile
```

---

## Chunk 1: 后端项目初始化

### Task 1: 创建后端目录结构和基础文件

**Files:**
- Create: `novelmate-backend/pom.xml`
- Create: `novelmate-backend/src/main/java/com/myagent/novelmate/NovelmateApplication.java`
- Create: `novelmate-backend/src/main/resources/application.yml`
- Create: `novelmate-backend/Dockerfile`

- [ ] **Step 1: 创建后端目录结构**

```bash
mkdir -p novelmate-backend/src/main/java/com/myagent/novelmate/config
mkdir -p novelmate-backend/src/main/java/com/myagent/novelmate/controller
mkdir -p novelmate-backend/src/main/java/com/myagent/novelmate/model
mkdir -p novelmate-backend/src/main/java/com/myagent/novelmate/repository
mkdir -p novelmate-backend/src/main/java/com/myagent/novelmate/service
mkdir -p novelmate-backend/src/main/java/com/myagent/novelmate/dto
mkdir -p novelmate-backend/src/main/java/com/myagent/novelmate/exception
mkdir -p novelmate-backend/src/main/resources
mkdir -p novelmate-backend/src/test/java/com/myagent/novelmate
```

- [ ] **Step 2: 创建 pom.xml**

```xml
<!-- novelmate-backend/pom.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.3</version>
        <relativePath/>
    </parent>

    <groupId>com.myagent</groupId>
    <artifactId>novelmate</artifactId>
    <version>1.0.0</version>
    <name>NovelMate</name>
    <description>AI 驱动的小说创作全流程助手</description>

    <properties>
        <java.version>17</java.version>
        <spring-ai.version>1.0.0-M5</spring-ai.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Core -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Database -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-mysql</artifactId>
        </dependency>

        <!-- Validation -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- Security -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.12.3</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.12.3</version>
            <scope>runtime</scope>
        </dependency>

        <!-- Redis -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>

        <!-- Spring AI -->
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-openai-spring-boot-starter</artifactId>
            <version>${spring-ai.version}</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-anthropic-spring-boot-starter</artifactId>
            <version>${spring-ai.version}</version>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- Utils -->
        <dependency>
            <groupId>org.apache.commons</groupId>
            <artifactId>commons-lang3</artifactId>
        </dependency>

        <!-- Documentation -->
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.3.0</version>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>

    <repositories>
        <repository>
            <id>spring-milestones</id>
            <name>Spring Milestones</name>
            <url>https://repo.spring.io/milestone</url>
            <snapshots>
                <enabled>false</enabled>
            </snapshots>
        </repository>
    </repositories>
</project>
```

- [ ] **Step 3: 创建启动类 NovelmateApplication.java**

```java
// src/main/java/com/myagent/novelmate/NovelmateApplication.java
package com.myagent.novelmate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NovelmateApplication {

    public static void main(String[] args) {
        SpringApplication.run(NovelmateApplication.class, args);
    }
}
```

- [ ] **Step 4: 创建 application.yml**

```yaml
# src/main/resources/application.yml
spring:
  application:
    name: NovelMate
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}

server:
  port: 8000

info:
  app:
    name: NovelMate
    version: 1.0.0
    description: AI 驱动的小说创作全流程助手

management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      show-details: always
```

- [ ] **Step 5: 创建 application-dev.yml**

```yaml
# src/main/resources/application-dev.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/novelmate?useSSL=false&serverTimezone=UTC&characterEncoding=utf8
    username: novelmate
    password: novelmate
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      pool-name: NovelMate-HikariCP
      minimum-idle: 5
      maximum-pool-size: 20
      idle-timeout: 300000
      max-lifetime: 1800000
      connection-timeout: 30000

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQLDialect

  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration

  data:
    redis:
      host: localhost
      port: 6379

# Security
jwt:
  secret: dev-secret-key-change-in-production-minimum-32-characters-long
  expiration-ms: 86400000  # 24 hours

# CORS
cors:
  allowed-origins:
    - http://localhost
    - http://localhost:5173

# LLM API Keys
spring.ai:
  openai:
    api-key: ${OPENAI_API_KEY:}
  anthropic:
    api-key: ${ANTHROPIC_API_KEY:}
```

- [ ] **Step 6: 创建 application-prod.yml**

```yaml
# src/main/resources/application-prod.yml
spring:
  datasource:
    url: jdbc:mysql://${MYSQL_HOST:mysql}:${MYSQL_PORT:3306}/${MYSQL_DATABASE:novelmate}?useSSL=true&serverTimezone=UTC&characterEncoding=utf8
    username: ${MYSQL_USER:novelmate}
    password: ${MYSQL_PASSWORD:novelmate}
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      pool-name: NovelMate-HikariCP
      minimum-idle: 10
      maximum-pool-size: 50
      idle-timeout: 300000
      max-lifetime: 1800000
      connection-timeout: 30000

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        format_sql: false
        dialect: org.hibernate.dialect.MySQLDialect

  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration

  data:
    redis:
      host: ${REDIS_HOST:redis}
      port: ${REDIS_PORT:6379}

# Security
jwt:
  secret: ${JWT_SECRET:change-me-in-production}
  expiration-ms: 86400000

# CORS
cors:
  allowed-origins:
    - https://your-domain.com

# Logging
logging:
  level:
    root: INFO
    com.myagent.novelmate: INFO
```

- [ ] **Step 7: 创建健康检查 Controller**

```java
// src/main/java/com/myagent/novelmate/controller/HealthController.java
package com.myagent.novelmate.controller;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "healthy");
        response.put("app", "NovelMate");
        response.put("version", "1.0.0");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/")
    public ResponseEntity<Map<String, String>> root() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Welcome to NovelMate");
        response.put("docs", "/swagger-ui.html");
        response.put("health", "/health");
        return ResponseEntity.ok(response);
    }
}
```

- [ ] **Step 8: 创建模型基类 BaseEntity.java**

```java
// src/main/java/com/myagent/novelmate/model/BaseEntity.java
package com.myagent.novelmate.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.Instant;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
```

- [ ] **Step 9: 创建配置类**

```java
// src/main/java/com/myagent/novelmate/config/AppConfig.java
package com.myagent.novelmate.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                    .allowedOrigins("http://localhost", "http://localhost:5173")
                    .allowedMethods("*")
                    .allowedHeaders("*")
                    .allowCredentials(true);
            }
        };
    }
}
```

- [ ] **Step 10: 提交代码**

```bash
git add novelmate-backend/
git commit -m "feat: initialize backend project structure

- Add Spring Boot 3.2.x application skeleton
- Add Maven pom.xml with core dependencies
- Add configuration for dev/prod environments
- Add health check endpoint
- Add BaseEntity with timestamp fields

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 2: 前端项目初始化

### Task 2: 创建前端项目骨架

**Files:**
- Create: `novelmate-frontend/package.json`
- Create: `novelmate-frontend/vite.config.ts`
- Create: `novelmate-frontend/tsconfig.json`
- Create: `novelmate-frontend/index.html`

- [ ] **Step 1: 创建前端目录结构**

```bash
mkdir -p novelmate-frontend/src/router
mkdir -p novelmate-frontend/src/stores
mkdir -p novelmate-frontend/src/api
mkdir -p novelmate-frontend/src/utils
mkdir -p novelmate-frontend/src/styles
mkdir -p novelmate-frontend/src/types
mkdir -p novelmate-frontend/src/views
mkdir -p novelmate-frontend/src/components/common
mkdir -p novelmate-frontend/public
```

- [ ] **Step 2: 创建 package.json**

```json
{
  "name": "novelmate-frontend",
  "version": "1.0.0",
  "private": true,
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vue-tsc && vite build",
    "preview": "vite preview",
    "lint": "eslint . --ext .vue,.js,.jsx,.cjs,.mjs,.ts,.tsx --fix"
  },
  "dependencies": {
    "vue": "^3.4.0",
    "vue-router": "^4.2.5",
    "pinia": "^2.1.7",
    "element-plus": "^2.5.0",
    "@element-plus/icons-vue": "^2.3.1",
    "axios": "^1.6.5",
    "echarts": "^5.4.3",
    "@tiptap/vue-3": "^2.1.13",
    "@tiptap/starter-kit": "^2.1.13",
    "@tiptap/extension-placeholder": "^2.1.13"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.0",
    "vite": "^5.0.11",
    "typescript": "^5.3.3",
    "vue-tsc": "^1.8.27",
    "@types/node": "^20.11.0",
    "sass": "^1.70.0",
    "unplugin-auto-import": "^0.17.3",
    "unplugin-vue-components": "^0.26.0"
  }
}
```

- [ ] **Step 3: 创建 vite.config.ts**

```typescript
// novelmate-frontend/vite.config.ts

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      imports: ['vue', 'vue-router', 'pinia'],
      resolvers: [ElementPlusResolver()],
      dts: 'src/auto-imports.d.ts',
    }),
    Components({
      resolvers: [ElementPlusResolver()],
      dts: 'src/components.d.ts',
    }),
  ],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8000',
        changeOrigin: true,
      },
    },
  },
  build: {
    outDir: 'dist',
    sourcemap: false,
  },
})
```

- [ ] **Step 4: 创建 main.ts 和 App.vue**

```typescript
// novelmate-frontend/src/main.ts

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

import App from './App.vue'
import router from './router'
import './styles/global.scss'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
```

```vue
<!-- novelmate-frontend/src/App.vue -->

<template>
  <el-config-provider :locale="zhCn">
    <router-view />
  </el-config-provider>
</template>

<script setup lang="ts">
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
</script>

<style>
#app {
  width: 100%;
  height: 100vh;
}
</style>
```

- [ ] **Step 5: 提交代码**

```bash
git add novelmate-frontend/
git commit -m "feat: initialize frontend project structure

- Add Vite + Vue 3 + TypeScript configuration
- Add Element Plus UI framework
- Add project dependencies

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 3: Docker 与部署配置

### Task 3: 后端 Dockerfile

**Files:**
- Create: `novelmate-backend/Dockerfile`

- [ ] **Step 1: 创建后端 Dockerfile**

```dockerfile
# novelmate-backend/Dockerfile

# Build stage
FROM maven:3.9-eclipse-temurin-17 as builder

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN apk add --no-cache curl

COPY --from=builder /app/target/novelmate-1.0.0.jar app.jar

HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
    CMD curl -f http://localhost:8000/health || exit 1

EXPOSE 8000

ENTRYPOINT ["java", "-jar", "app.jar"]
```

- [ ] **Step 2: 提交代码**

```bash
git add novelmate-backend/Dockerfile
git commit -m "feat: add backend Dockerfile with multi-stage Maven build

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

### Task 4: 前端 Dockerfile 和 Nginx 配置

**Files:**
- Create: `novelmate-frontend/Dockerfile`
- Create: `novelmate-frontend/nginx.conf`

- [ ] **Step 1: 创建前端 Dockerfile**

```dockerfile
# novelmate-frontend/Dockerfile

FROM node:20-alpine as builder

WORKDIR /app

COPY package.json package-lock.json* ./

RUN npm ci

COPY . .

RUN npm run build

FROM nginx:alpine

COPY --from=builder /app/dist /usr/share/nginx/html

COPY nginx.conf /etc/nginx/conf.d/default.conf

HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
    CMD curl -f http://localhost/ || exit 1

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
```

- [ ] **Step 2: 创建 nginx.conf**

```nginx
# novelmate-frontend/nginx.conf

server {
    listen 80;
    server_name localhost;
    root /usr/share/nginx/html;
    index index.html;

    gzip on;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml application/xml+rss text/javascript;
    gzip_min_length 1000;

    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://backend:8000/api/;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_cache_bypass $http_upgrade;
        proxy_read_timeout 300s;
        proxy_connect_timeout 75s;
    }

    error_page 404 /index.html;
}
```

- [ ] **Step 3: 提交代码**

```bash
git add novelmate-frontend/Dockerfile
git add novelmate-frontend/nginx.conf
git commit -m "feat: add frontend Dockerfile and nginx configuration

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 4: Docker Compose 配置

### Task 5: Docker Compose 配置

**Files:**
- Create: `docker-compose.yml`
- Create: `docker-compose.prod.yml`
- Create: `.env.example`

- [ ] **Step 1: 创建开发环境 docker-compose.yml**

```yaml
# docker-compose.yml

version: '3.8'

services:
  frontend:
    build:
      context: ./novelmate-frontend
      dockerfile: Dockerfile
    ports:
      - "80:80"
    depends_on:
      - backend
    networks:
      - novelmate-network

  backend:
    build:
      context: ./novelmate-backend
      dockerfile: Dockerfile
    ports:
      - "8000:8000"
    depends_on:
      - mysql
      - redis
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - MYSQL_HOST=mysql
      - MYSQL_PORT=3306
      - MYSQL_DATABASE=novelmate
      - MYSQL_USER=novelmate
      - MYSQL_PASSWORD=novelmate
      - REDIS_HOST=redis
      - REDIS_PORT=6379
      - JWT_SECRET=${JWT_SECRET:-dev-secret-key-change-in-production-minimum-32-chars}
    networks:
      - novelmate-network

  mysql:
    image: mysql:8.0
    ports:
      - "3306:3306"
    environment:
      - MYSQL_ROOT_PASSWORD=root_password
      - MYSQL_DATABASE=novelmate
      - MYSQL_USER=novelmate
      - MYSQL_PASSWORD=novelmate
    volumes:
      - mysql_data:/var/lib/mysql
    networks:
      - novelmate-network

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - novelmate-network

networks:
  novelmate-network:
    driver: bridge

volumes:
  mysql_data:
  redis_data:
```

- [ ] **Step 2: 创建根目录 .env.example**

```bash
# .env.example

MYSQL_ROOT_PASSWORD=root_password_here
MYSQL_PASSWORD=novelmate_password_here
JWT_SECRET=your_secret_key_here_min_32_chars

OPENAI_API_KEY=
ANTHROPIC_API_KEY=
DEEPSEEK_API_KEY=
QWEN_API_KEY=

DOCKER_REGISTRY=registry.example.com
```

- [ ] **Step 3: 提交代码**

```bash
git add docker-compose.yml
git add docker-compose.prod.yml
git add .env.example
git commit -m "feat: add Docker Compose configuration

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## Chunk 5: 构建脚本与 Jenkins Pipeline

### Task 6: 构建脚本

**Files:**
- Create: `scripts/build-backend.sh`
- Create: `scripts/build-frontend.sh`
- Create: `scripts/build-all.sh`

- [ ] **Step 1: 创建构建脚本**

```bash
#!/bin/bash
# scripts/build-backend.sh

set -e

IMAGE_NAME="novelmate-backend"
IMAGE_TAG="${BUILD_NUMBER:-latest}"
REGISTRY="${DOCKER_REGISTRY:-registry.example.com}"
FULL_IMAGE="${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"

echo "构建 NovelMate 后端 Docker 镜像：${FULL_IMAGE}"

cd "$(dirname "$0")/../novelmate-backend"

docker build \
    -t ${IMAGE_NAME}:${IMAGE_TAG} \
    -t ${IMAGE_NAME}:latest \
    -t ${FULL_IMAGE} \
    .

echo "构建完成：${FULL_IMAGE}"
```

```bash
#!/bin/bash
# scripts/build-frontend.sh

set -e

IMAGE_NAME="novelmate-frontend"
IMAGE_TAG="${BUILD_NUMBER:-latest}"
REGISTRY="${DOCKER_REGISTRY:-registry.example.com}"
FULL_IMAGE="${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"

echo "构建 NovelMate 前端 Docker 镜像：${FULL_IMAGE}"

cd "$(dirname "$0")/../novelmate-frontend"

docker build \
    -t ${IMAGE_NAME}:${IMAGE_TAG} \
    -t ${IMAGE_NAME}:latest \
    -t ${FULL_IMAGE} \
    .

echo "构建完成：${FULL_IMAGE}"
```

```bash
#!/bin/bash
# scripts/build-all.sh

set -e

echo "NovelMate 全项目 Docker 镜像构建"

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

bash "${SCRIPT_DIR}/build-backend.sh"
bash "${SCRIPT_DIR}/build-frontend.sh"

echo "全部构建完成!"
```

- [ ] **Step 2: 设置执行权限**

```bash
chmod +x scripts/build-backend.sh
chmod +x scripts/build-frontend.sh
chmod +x scripts/build-all.sh
```

---

### Task 7: Jenkins Pipeline 配置

**Files:**
- Create: `jenkins/Jenkinsfile`

- [ ] **Step 1: 创建 Jenkinsfile**

```groovy
// jenkins/Jenkinsfile

pipeline {
    agent any

    environment {
        DOCKER_REGISTRY = 'registry.example.com'
        DOCKER_CREDENTIALS = 'docker-registry-credentials'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build Backend') {
            steps {
                sh 'chmod +x scripts/build-backend.sh && BUILD_NUMBER=${BUILD_NUMBER} bash scripts/build-backend.sh'
            }
        }

        stage('Build Frontend') {
            steps {
                sh 'chmod +x scripts/build-frontend.sh && BUILD_NUMBER=${BUILD_NUMBER} bash scripts/build-frontend.sh'
            }
        }

        stage('Deploy') {
            when { branch 'main' }
            steps {
                sh 'docker-compose -f docker-compose.prod.yml pull && docker-compose -f docker-compose.prod.yml up -d'
            }
        }

        stage('Health Check') {
            when { branch 'main' }
            steps {
                sh 'sleep 30 && curl -f http://localhost:8000/health && curl -f http://localhost/'
            }
        }
    }

    post {
        always {
            cleanWs()
        }
    }
}
```

- [ ] **Step 2: 提交代码**

```bash
git add scripts/
git add jenkins/Jenkinsfile
git commit -m "feat: add Docker build scripts and Jenkins Pipeline

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

---

## 完成检查清单

- [ ] 后端项目结构创建完成
- [ ] Spring Boot 应用可启动
- [ ] 健康检查接口可访问
- [ ] 数据库连接配置完成
- [ ] Flyway 迁移配置完成
- [ ] 前端项目结构创建完成
- [ ] Vue 3 应用可启动
- [ ] Dockerfile 创建完成
- [ ] Docker Compose 配置完成
- [ ] 构建脚本创建完成
- [ ] Jenkins Pipeline 配置完成

---

## Python/FastAPI → Java/Spring Boot 迁移对照

| Python/FastAPI | Java/Spring Boot |
|----------------|------------------|
| FastAPI | Spring Boot 3.2.x |
| SQLAlchemy | Spring Data JPA |
| Pydantic | Hibernate Validator + Records |
| Alembic | Flyway |
| pytest | JUnit 5 + Mockito |
| uvicorn | Tomcat (embedded) |
| requirements.txt | pom.xml (Maven) |
| python-dotenv | Spring Configuration |

---

## 下一步计划

完成此计划后，继续执行：
- **Plan 2**: 认证与用户管理
- **Plan 3**: 小说与章节管理
- **Plan 4**: AI 生成核心
