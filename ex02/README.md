# Bài 2: Hoàn thiện Dockerfile Multi-stage Build (cart-service)

## Đáp án các chỗ trống

```dockerfile
# Stage 1: build the source
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app
COPY . .
RUN ./gradlew bootJar

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine                     # chỗ trống 1
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar      # chỗ trống 2
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

- `FROM eclipse-temurin:17-jre-alpine`: stage chạy chỉ cần JRE (không cần javac, Gradle), bản alpine nhỏ nhất.
- `COPY --from=builder /app/build/libs/*.jar app.jar`: lấy duy nhất file jar từ stage `builder` (đặt tên bằng `AS builder`). Mã nguồn, Gradle wrapper, cache `~/.gradle` ở lại stage 1 và bị bỏ khi build xong.

File hoàn chỉnh: [cart-service/Dockerfile](cart-service/Dockerfile).

## Kiểm chứng

Để so sánh, thêm [cart-service/Dockerfile.single](cart-service/Dockerfile.single): cùng lệnh build nhưng chạy luôn trên image JDK (không multi-stage).
Thêm `.dockerignore` để không copy `build/`, `.gradle/` từ máy vào context.

Chạy trong lab Ubuntu 24.04 (Docker 29.1.3):

| Image | Content size (đã nén) | Disk usage | Bên trong /app |
|---|---|---|---|
| `quickbite/cart-service:single-stage` | 385 MB | 1.01 GB | src, gradle, build.gradle, build/, app.jar |
| `quickbite/cart-service:multi-stage` | 88.9 MB | 306 MB | chỉ app.jar |

- Content size giảm khoảng 77%, dưới mức 150MB đề yêu cầu.
- Image multi-stage không chứa mã nguồn `src/` nên không lộ code khi phát tán image.
- Container multi-stage chạy được: `GET /api/cart/ping` trả `{"status":"UP","service":"cart-service"}`.

Ghi chú: Docker 29 dùng containerd image store, nên `docker images` hiện 2 cột: `DISK USAGE` (đã giải nén) và `CONTENT SIZE` (dung lượng tải về từ registry).

## Bằng chứng

- `docker_images_compare.png`: ảnh terminal gồm Dockerfile, log build, `docker images` so sánh, nội dung /app của hai image và lệnh gọi thử.
- `run-output.txt`: log thật.

## Chạy lại

```bash
cd cart-service
docker build -t quickbite/cart-service:multi-stage .
docker build -f Dockerfile.single -t quickbite/cart-service:single-stage .
docker images quickbite/cart-service
```
