<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Главная страница</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Inter', 'Segoe UI', system-ui, -apple-system, sans-serif;
            background: #ffffff;
            background-image: 
                radial-gradient(circle at 20% 50%, rgba(34, 197, 94, 0.05) 0%, transparent 50%),
                radial-gradient(circle at 80% 80%, rgba(16, 185, 129, 0.05) 0%, transparent 50%),
                radial-gradient(circle at 40% 20%, rgba(5, 150, 105, 0.05) 0%, transparent 50%);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 20px;
        }

        .container {
            background: #ffffff;
            border: 2px solid #d1fae5;
            border-radius: 24px;
            padding: 50px 60px;
            text-align: center;
            max-width: 650px;
            width: 100%;
            box-shadow: 0 10px 40px rgba(5, 150, 105, 0.1);
        }

        h1 {
            color: #059669;
            font-size: 3em;
            margin-bottom: 40px;
            font-weight: 800;
            letter-spacing: -1px;
        }

        .menu {
            display: flex;
            flex-direction: column;
            gap: 16px;
        }

        .menu-item {
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 18px 35px;
            background: linear-gradient(135deg, #10b981 0%, #059669 100%);
            color: #ffffff;
            text-decoration: none;
            border-radius: 16px;
            font-size: 1.1em;
            font-weight: 600;
            transition: all 0.3s ease;
            box-shadow: 0 4px 12px rgba(5, 150, 105, 0.3);
        }

        .menu-item:hover {
            transform: translateY(-2px);
            box-shadow: 0 8px 20px rgba(5, 150, 105, 0.4);
            background: linear-gradient(135deg, #059669 0%, #047857 100%);
        }

        .menu-item:active {
            transform: translateY(0);
        }

        .icon {
            margin-right: 12px;
            font-size: 1.4em;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>🎨 Геометрические фигуры</h1>

        <div class="menu">
            <a href="init-database.jsp" class="menu-item">
                <span class="icon">🔄</span>
                Инициализировать БД
            </a>
            <a href="figures.jsp" class="menu-item">
                <span class="icon">📐</span>
                Просмотр фигур из БД
            </a>
            <a href="test-figure-info.jsp" class="menu-item">
                <span class="icon">🔍</span>
                Поиск фигуры (Web API)
            </a>
        </div>
    </div>
</body>
</html>
