<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8"/>
    <meta http-equiv="refresh" content="0; url=<%=request.getContextPath()%>/livraisons"/>
    <title>Gestion des Livraisons</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet"/>
    <style>
        body { background:#f0f4f8; display:flex; align-items:center; justify-content:center; min-height:100vh; }
    </style>
</head>
<body>
    <div class="text-center">
        <div class="spinner-border text-primary mb-3" role="status"></div>
        <p class="text-muted">Redirection vers le tableau de bord…</p>
        <a href="<%=request.getContextPath()%>/livraisons" class="btn btn-primary btn-sm">
            Cliquez ici si la redirection ne fonctionne pas
        </a>
    </div>
</body>
</html>
