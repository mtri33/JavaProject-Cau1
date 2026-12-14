# Java Project — Hello Java

Ứng dụng web Java đơn giản hiển thị `Hello Java`, sẵn sàng chạy local, Docker và CI/CD với GitHub Actions + Render.

## Chạy local

```powershell
cd D:\BaiTap\JavaProject
mkdir out -Force
javac -encoding UTF-8 -d out src\Main.java
java -cp out Main
```

Mở trình duyệt tại: `http://localhost:8080`
