# Java Web App — Quản Lý Công Việc

Ứng dụng web đơn giản viết bằng Java thuần (`com.sun.net.httpserver.HttpServer`, không cần Maven/Gradle), sẵn sàng chạy local và deploy tự động qua GitHub Actions.

## Chạy local

```powershell
cd D:\BaiTap\JavaProject
mkdir out -Force
javac -encoding UTF-8 -d out src\Main.java
java -cp out Main
```

Mở trình duyệt tại: `http://localhost:8080`

## Đưa lên GitHub & Cấu hình CI/CD

1. Tạo repository mới trên GitHub và push thư mục `JavaProject` lên nhánh `main`:
   ```powershell
   git init
   git add .
   git commit -m "Initial Java web app with GitHub Actions CI/CD"
   git branch -M main
   git remote add origin <URL_REPO_CUA_BAN>
   git push -u origin main
   ```
2. Deploy lên hosting (ví dụ **Render** với Docker):
   - Tạo **Web Service** trên Render kết nối với repo này (Render tự nhận diện `Dockerfile`).
   - Vào **Settings -> Deploy Hook** trên Render để copy URL.
   - Trên GitHub repo, vào **Settings -> Secrets and variables -> Actions -> New repository secret**, tạo secret tên `RENDER_DEPLOY_HOOK_URL` và dán URL vào.
   - Từ giờ mỗi lần `git push` lên nhánh `main`, workflow `.github/workflows/deploy.yml` sẽ tự động build, kiểm tra `/health` và `/api/tasks`, rồi gọi Render deploy tự động.
