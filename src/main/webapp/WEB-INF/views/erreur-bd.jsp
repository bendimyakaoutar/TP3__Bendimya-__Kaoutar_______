
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Erreur de base de données</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f5f5f5;
            text-align: center;
            padding: 80px 20px;
        }
        .container {
            background: white;
            padding: 30px;
            border-radius: 10px;
            max-width: 500px;
            margin: auto;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        h1 { color: #d9534f; }
        p { color: #555; }
        a {
            display: inline-block;
            margin-top: 15px;
            color: white;
            background: #337ab7;
            padding: 10px 20px;
            text-decoration: none;
            border-radius: 5px;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>Erreur de base de données</h1>

        <p>
            Une erreur est survenue lors de l'accès
            à la base de données.
        </p>

        <p>
            Veuillez réessayer plus tard.
        </p>

        <a href="${pageContext.request.contextPath}/produits">
            Retour aux produits
        </a>
    </div>
</body>
</html>
