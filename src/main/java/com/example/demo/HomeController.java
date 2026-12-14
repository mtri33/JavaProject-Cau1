package com.example.demo;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping(value = "/", produces = "text/html; charset=UTF-8")
    public String home() {
        return """
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Hello Spring Boot</title>
                    <style>
                        * { box-sizing: border-box; margin: 0; padding: 0; }
                        body {
                            min-height: 100vh;
                            display: flex;
                            align-items: center;
                            justify-content: center;
                            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                            background: linear-gradient(135deg, #0f172a, #1e293b);
                            color: #f8fafc;
                            padding: 24px;
                        }
                        .card {
                            max-width: 560px;
                            width: 100%;
                            background: rgba(255, 255, 255, 0.06);
                            border: 1px solid rgba(255, 255, 255, 0.14);
                            border-radius: 16px;
                            padding: 40px 32px;
                            text-align: center;
                            box-shadow: 0 20px 45px rgba(0, 0, 0, 0.35);
                        }
                        h1 {
                            font-size: 2.25rem;
                            margin-bottom: 12px;
                            color: #4ade80;
                        }
                        p {
                            font-size: 1.05rem;
                            color: #cbd5e1;
                            line-height: 1.6;
                        }
                        .badge {
                            display: inline-block;
                            margin-top: 20px;
                            padding: 6px 14px;
                            border-radius: 999px;
                            background: rgba(74, 222, 128, 0.15);
                            color: #86efac;
                            font-size: 0.875rem;
                            font-weight: 600;
                        }
                    </style>
                </head>
                <body>
                    <main class="card">
                        <h1>Hello Spring Boot</h1>
                        <p>Câu 1 — CI/CD GitHub Actions &amp; Render với Spring Boot 3.4.3 (Java 17)</p>
                        <span class="badge">Status: Running</span>
                    </main>
                </body>
                </html>
                """;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "framework", "Spring Boot");
    }
}
