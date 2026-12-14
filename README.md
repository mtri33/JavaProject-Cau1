# Java Project — Hello Spring Boot

Ứng dụng web Spring Boot 3.4.3 (Java 17, Maven) cho Câu 1, sẵn sàng chạy local, đóng gói Docker và CI/CD tự động với GitHub Actions + Render.

## Chạy local

```powershell
cd D:\BaiTap\JavaProject
mvn spring-boot:run
```

Hoặc build file JAR và chạy:

```powershell
mvn -B -DskipTests clean package
java -jar target\java-project-1.0.0.jar
```

Mở trình duyệt tại: `http://localhost:8080` (endpoint kiểm tra sức khỏe: `http://localhost:8080/health`).

## CI/CD với GitHub Actions & Render

1. Tạo Web Service trên Render (chọn runtime **Docker**) kết nối tới repository GitHub này.
2. Lấy **Deploy Hook URL** trong **Render → Settings → Deploy Hook**.
3. Thêm secret `RENDER_DEPLOY_HOOK_URL` vào **GitHub → Settings → Secrets and variables → Actions**.
4. Mỗi lần push lên nhánh `main`, GitHub Actions sẽ build Maven, smoke test `/health` và `/`, sau đó gọi Deploy Hook để Render tự động triển khai.
