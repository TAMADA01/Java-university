<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Тест Figure Info API</title>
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
                radial-gradient(circle at 80% 80%, rgba(16, 185, 129, 0.05) 0%, transparent 50%);
            min-height: 100vh;
            padding: 40px 20px;
        }

        .container {
            max-width: 900px;
            margin: 0 auto;
            background: #ffffff;
            border: 2px solid #d1fae5;
            border-radius: 24px;
            padding: 50px;
            box-shadow: 0 10px 40px rgba(5, 150, 105, 0.1);
        }

        h1 {
            color: #059669;
            margin-bottom: 12px;
            font-size: 2.8em;
            font-weight: 900;
            letter-spacing: -1px;
        }

        .subtitle {
            color: #047857;
            margin-bottom: 40px;
            font-size: 1.1em;
            font-weight: 400;
        }

        .input-group {
            margin-bottom: 24px;
        }

        label {
            display: block;
            font-weight: 700;
            margin-bottom: 12px;
            color: #059669;
            text-transform: uppercase;
            font-size: 0.85em;
            letter-spacing: 1px;
        }

        input[type="text"] {
            width: 100%;
            padding: 16px 20px;
            font-size: 16px;
            background: #ffffff;
            border: 2px solid #d1fae5;
            border-radius: 16px;
            transition: all 0.3s ease;
            color: #1f2937;
            font-weight: 500;
        }

        input[type="text"]::placeholder {
            color: #9ca3af;
        }

        input[type="text"]:focus {
            outline: none;
            border-color: #10b981;
            box-shadow: 0 0 0 4px rgba(16, 185, 129, 0.1);
        }

        .button-group {
            display: flex;
            gap: 12px;
            margin-bottom: 32px;
        }

        button {
            flex: 1;
            padding: 16px 24px;
            font-size: 16px;
            font-weight: 700;
            border: none;
            border-radius: 16px;
            cursor: pointer;
            transition: all 0.3s ease;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            font-size: 0.9em;
        }

        .btn-primary {
            background: linear-gradient(135deg, #10b981 0%, #059669 100%);
            color: white;
            box-shadow: 0 4px 12px rgba(5, 150, 105, 0.3);
        }

        .btn-primary:hover {
            transform: translateY(-2px);
            box-shadow: 0 8px 20px rgba(5, 150, 105, 0.4);
            background: linear-gradient(135deg, #059669 0%, #047857 100%);
        }

        .btn-primary:active {
            transform: translateY(0);
        }

        .btn-secondary {
            background: #ffffff;
            color: #059669;
            border: 2px solid #d1fae5;
        }

        .btn-secondary:hover {
            background: #f0fdf4;
            border-color: #10b981;
        }

        .response-area {
            background: #f0fdf4;
            border: 2px solid #d1fae5;
            border-radius: 20px;
            padding: 24px;
            min-height: 350px;
            font-family: 'JetBrains Mono', 'Courier New', monospace;
            white-space: pre-wrap;
            word-wrap: break-word;
            color: #1f2937;
            font-size: 0.95em;
            line-height: 1.6;
        }

        .loading {
            color: #10b981;
        }

        .error {
            color: #ef4444;
        }

        .success {
            color: #059669;
        }

        .examples {
            background: #f0fdf4;
            padding: 20px;
            border-radius: 16px;
            margin-top: 24px;
            border: 2px solid #d1fae5;
        }

        .examples h3 {
            font-size: 0.85em;
            color: #047857;
            margin-bottom: 16px;
            text-transform: uppercase;
            letter-spacing: 1px;
            font-weight: 700;
        }

        .example-list {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
        }

        .example-tag {
            background: #ffffff;
            padding: 8px 16px;
            border-radius: 12px;
            font-size: 0.85em;
            cursor: pointer;
            transition: all 0.3s ease;
            border: 2px solid #d1fae5;
            color: #059669;
            font-weight: 600;
        }

        .example-tag:hover {
            background: linear-gradient(135deg, #10b981 0%, #059669 100%);
            color: white;
            border-color: transparent;
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(5, 150, 105, 0.3);
        }

        .back-link {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            margin-top: 32px;
            color: #059669;
            text-decoration: none;
            font-weight: 600;
            transition: all 0.3s ease;
            font-size: 0.95em;
        }

        .back-link:hover {
            color: #047857;
            transform: translateX(-4px);
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>🔍 Тест Figure Info API</h1>
        <p class="subtitle">Поиск информации о фигурах в базе данных</p>

        <div class="input-group">
            <label for="figureName">Figure Name:</label>
            <input type="text" id="figureName" placeholder="Введите имя фигуры, например: Circle 1">
        </div>

        <div class="button-group">
            <button class="btn-primary" onclick="getFigureInfo()">📐 Figure Info</button>
            <button class="btn-secondary" onclick="clearResponse()">🗑️ Очистить</button>
        </div>

        <div class="response-area" id="responseArea">
Введите имя фигуры и нажмите "Figure Info" для получения информации.
        </div>

        <div class="examples">
            <h3>💡 Примеры имен фигур (нажмите для подстановки):</h3>
            <div class="example-list">
                <span class="example-tag" onclick="setFigureName('Circle 1')">Circle 1</span>
                <span class="example-tag" onclick="setFigureName('Draw Circle')">Draw Circle</span>
                <span class="example-tag" onclick="setFigureName('Rect 1')">Rect 1</span>
                <span class="example-tag" onclick="setFigureName('Draw rect')">Draw rect</span>
                <span class="example-tag" onclick="setFigureName('Triangle 1')">Triangle 1</span>
                <span class="example-tag" onclick="setFigureName('Draw Triangle 1')">Draw Triangle 1</span>
            </div>
        </div>

        <a href="index.jsp" class="back-link">← Вернуться на главную</a>
    </div>

    <script>
        // Обработка нажатия Enter в поле ввода
        document.getElementById('figureName').addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                getFigureInfo();
            }
        });

        function setFigureName(name) {
            document.getElementById('figureName').value = name;
            document.getElementById('figureName').focus();
        }

        function clearResponse() {
            document.getElementById('responseArea').textContent = 
                'Введите имя фигуры и нажмите "Figure Info" для получения информации.';
        }

        async function getFigureInfo() {
            const figureName = document.getElementById('figureName').value.trim();
            const responseArea = document.getElementById('responseArea');

            if (!figureName) {
                responseArea.innerHTML = '<span class="error">❌ Ошибка: Введите имя фигуры!</span>';
                return;
            }

            // Показываем индикатор загрузки
            responseArea.innerHTML = '<span class="loading">⏳ Отправка запроса на сервер...</span>';

            try {
                // Отправляем запрос к сервлету
                const url = 'figure-info?name=' + encodeURIComponent(figureName);
                const response = await fetch(url);
                
                if (!response.ok) {
                    throw new Error('HTTP error! status: ' + response.status);
                }

                const data = await response.json();

                // Обрабатываем ответ
                if (!data.success) {
                    responseArea.innerHTML = '<span class="error">❌ ' + data.error + '</span>';
                    return;
                }

                // Формируем красивый вывод
                let output = '<span class="success">✅ Фигура найдена!</span>\n';
                output += '═══════════════════════════════════════\n\n';
                output += '📝 Информация о фигуре:\n\n';
                output += '   Класс:      ' + data.type + '\n';
                output += '   Имя:        ' + data.name + '\n';
                output += '   Активна:    ' + (data.active ? 'Да' : 'Нет') + '\n\n';
                output += '📐 Размеры:\n\n';

                // Выводим размеры в зависимости от типа фигуры
                if (data.type === 'Circle') {
                    output += '   Радиус: ' + data.radius.toFixed(2) + '\n\n';
                } else if (data.type === 'Rectangle') {
                    output += '   Ширина: ' + data.A.toFixed(2) + '\n';
                    output += '   Высота: ' + data.B.toFixed(2) + '\n\n';
                } else if (data.type === 'Triangle') {
                    output += '   Сторона A: ' + data.A.toFixed(2) + '\n';
                    output += '   Сторона B: ' + data.B.toFixed(2) + '\n';
                    output += '   Сторона C: ' + data.C.toFixed(2) + '\n\n';
                }

                output += '📊 Характеристики:\n\n';
                output += '   Площадь:    ' + data.area.toFixed(2) + '\n';
                output += '   Периметр:   ' + data.perimeter.toFixed(2) + '\n';
                output += '\n═══════════════════════════════════════\n\n';
                output += '📄 JSON ответ сервера:\n\n';
                output += JSON.stringify(data, null, 2);

                responseArea.textContent = output;

            } catch (error) {
                responseArea.innerHTML = '<span class="error">❌ Ошибка подключения к серверу:\n' + error.message + '</span>';
                console.error('Error:', error);
            }
        }
    </script>
</body>
</html>

