<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ page import="java.util.List, model.Livraison, java.text.SimpleDateFormat" %>
<%
    List<Livraison> livraisons = (List<Livraison>) request.getAttribute("livraisons");
    String filtreStatut        = (String)          request.getAttribute("filtreStatut");
    String erreur              = (String)          request.getAttribute("erreur");
    String successMsg          = (String)          request.getAttribute("successMsg");
    Long   nbTotal             = (Long)            request.getAttribute("nbTotal");
    Long   nbPrepa             = (Long)            request.getAttribute("nbPrepa");
    Long   nbRoute             = (Long)            request.getAttribute("nbRoute");
    Long   nbLivree            = (Long)            request.getAttribute("nbLivree");
    if (filtreStatut == null) filtreStatut = "TOUS";
    if (nbTotal  == null) nbTotal  = 0L;
    if (nbPrepa  == null) nbPrepa  = 0L;
    if (nbRoute  == null) nbRoute  = 0L;
    if (nbLivree == null) nbLivree = 0L;
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Liste des Livraisons</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet"/>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet"/>
    <style>
        :root { --color-prepa:#dc3545; --color-route:#fd7e14; --color-livree:#198754; }
        body { background:#f0f4f8; font-family:'Segoe UI',system-ui,sans-serif; }
        .navbar { background:linear-gradient(135deg,#1a1a2e 0%,#16213e 100%); }
        .kpi-card { border:none; border-radius:16px; box-shadow:0 4px 20px rgba(0,0,0,.08); transition:transform .2s; }
        .kpi-card:hover { transform:translateY(-4px); }
        .kpi-card .kpi-value { font-size:2.5rem; font-weight:700; }
        .table-card { border-radius:16px; overflow:hidden; box-shadow:0 4px 20px rgba(0,0,0,.08); }
        .table thead th { background:#1a1a2e; color:#fff; font-size:.85rem; letter-spacing:.05em; text-transform:uppercase; border:none; }
        .table tbody tr:hover { background:#f8f9fe; }
        .badge-prepa  { background:var(--color-prepa);  color:#fff; }
        .badge-route  { background:var(--color-route);  color:#fff; }
        .badge-livree { background:var(--color-livree); color:#fff; }
        .badge-statut { padding:.45em .9em; border-radius:30px; font-size:.8rem; font-weight:600; }
        .filter-pill { border-radius:30px; padding:.4em 1.1em; font-size:.85rem; font-weight:600; }
        .filter-pill.active { box-shadow:0 2px 8px rgba(0,0,0,.25); }
        .empty-state { padding:3rem 0; color:#94a3b8; }
        .btn-action { padding:.3rem .6rem; font-size:.8rem; border-radius:8px; }
    </style>
</head>
<body>

<nav class="navbar navbar-dark px-4 py-3">
    <span class="navbar-brand fw-bold fs-5"><i class="bi bi-truck me-2"></i>Gestion des Livraisons</span>
    <div>
        <a href="<%= ctx %>/livraisons" class="btn btn-outline-light btn-sm me-2">
            <i class="bi bi-list-ul me-1"></i>Liste
        </a>
        <a href="<%= ctx %>/faces/ajouterLivraison.xhtml" class="btn btn-warning btn-sm fw-bold">
            <i class="bi bi-plus-circle me-1"></i>Ajouter une livraison
        </a>
    </div>
</nav>

<div class="container-fluid px-4 py-4">
    <h2 class="fw-bold mb-1">Tableau de bord</h2>
    <p class="text-muted mb-4">Suivi en temps réel des livraisons de produits clients.</p>

    <% if (erreur != null && !erreur.isEmpty()) { %>
        <div class="alert alert-danger alert-dismissible fade show">
            <i class="bi bi-exclamation-triangle me-2"></i><%= erreur %>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    <% } %>
    <% if (successMsg != null && !successMsg.isEmpty()) { %>
        <div class="alert alert-success alert-dismissible fade show">
            <i class="bi bi-check-circle me-2"></i><%= successMsg %>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    <% } %>

    <!-- KPI Cards -->
    <div class="row g-3 mb-4">
        <div class="col-6 col-md-3">
            <div class="card kpi-card text-center p-3">
                <div class="kpi-value text-primary"><%= nbTotal %></div>
                <div class="text-muted small fw-semibold">Total</div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card kpi-card text-center p-3">
                <div class="kpi-value" style="color:var(--color-prepa)"><%= nbPrepa %></div>
                <div class="text-muted small fw-semibold">En préparation</div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card kpi-card text-center p-3">
                <div class="kpi-value" style="color:var(--color-route)"><%= nbRoute %></div>
                <div class="text-muted small fw-semibold">En route</div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card kpi-card text-center p-3">
                <div class="kpi-value" style="color:var(--color-livree)"><%= nbLivree %></div>
                <div class="text-muted small fw-semibold">Livrées</div>
            </div>
        </div>
    </div>

    <!-- Filtres -->
    <div class="mb-3 d-flex flex-wrap gap-2 align-items-center">
        <span class="fw-semibold text-muted me-1"><i class="bi bi-funnel me-1"></i>Filtrer :</span>
        <a href="<%= ctx %>/livraisons"
           class="btn btn-sm filter-pill <%= "TOUS".equals(filtreStatut) ? "btn-dark active" : "btn-outline-dark" %>">Toutes</a>
        <a href="<%= ctx %>/livraisons?statut=EN_PREPARATION"
           class="btn btn-sm filter-pill <%= "EN_PREPARATION".equals(filtreStatut) ? "btn-danger active" : "btn-outline-danger" %>">🔴 En préparation</a>
        <a href="<%= ctx %>/livraisons?statut=EN_ROUTE"
           class="btn btn-sm filter-pill <%= "EN_ROUTE".equals(filtreStatut) ? "btn-warning active" : "btn-outline-warning" %>">🟠 En route</a>
        <a href="<%= ctx %>/livraisons?statut=LIVREE"
           class="btn btn-sm filter-pill <%= "LIVREE".equals(filtreStatut) ? "btn-success active" : "btn-outline-success" %>">🟢 Livrées</a>
    </div>

    <!-- Table -->
    <div class="card table-card">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead>
                    <tr>
                        <th>#</th>
                        <th><i class="bi bi-person me-1"></i>Client</th>
                        <th><i class="bi bi-envelope me-1"></i>Email</th>
                        <th><i class="bi bi-box me-1"></i>Produit</th>
                        <th>Qté</th>
                        <th><i class="bi bi-flag me-1"></i>Statut</th>
                        <th><i class="bi bi-calendar me-1"></i>Date prévue</th>
                        <th class="text-center"><i class="bi bi-gear me-1"></i>Actions</th>
                    </tr>
                </thead>
                <tbody>
                <% if (livraisons == null || livraisons.isEmpty()) { %>
                    <tr>
                        <td colspan="8" class="text-center empty-state">
                            <i class="bi bi-inbox fs-1 d-block mb-2"></i>
                            Aucune livraison trouvée.
                        </td>
                    </tr>
                <% } else {
                    for (Livraison l : livraisons) {
                        String statut = l.getStatut();
                        String badgeClass, badgeLabel;
                        if ("EN_PREPARATION".equals(statut)) {
                            badgeClass = "badge-prepa"; badgeLabel = "🔴 En préparation";
                        } else if ("EN_ROUTE".equals(statut)) {
                            badgeClass = "badge-route"; badgeLabel = "🟠 En route";
                        } else if ("LIVREE".equals(statut)) {
                            badgeClass = "badge-livree"; badgeLabel = "🟢 Livrée";
                        } else {
                            badgeClass = "bg-secondary"; badgeLabel = statut != null ? statut : "—";
                        }
                        String dateStr = l.getDatePrevue() != null ? sdf.format(l.getDatePrevue()) : "—";
                %>
                    <tr>
                        <td class="text-muted small"><%= l.getIdLivraison() %></td>
                        <td class="fw-semibold"><%= l.getNomClient() %></td>
                        <td class="text-muted small"><%= l.getEmailClient() %></td>
                        <td><%= l.getProduit() %></td>
                        <td><%= l.getQuantite() %></td>
                        <td><span class="badge-statut <%= badgeClass %>"><%= badgeLabel %></span></td>
                        <td><%= dateStr %></td>
                        <td class="text-center">
                            <div class="d-flex gap-2 justify-content-center">
                                <!-- Edit button → modifierLivraison.xhtml pre-filled via servlet -->
                                <a href="<%= ctx %>/livraisons/modifier?id=<%= l.getIdLivraison() %>"
                                   class="btn btn-outline-primary btn-action"
                                   title="Modifier">
                                    <i class="bi bi-pencil-fill"></i>
                                </a>
                                <!-- Delete button → confirmation modal -->
                                <button type="button"
                                        class="btn btn-outline-danger btn-action"
                                        title="Supprimer"
                                        data-bs-toggle="modal"
                                        data-bs-target="#deleteModal"
                                        data-id="<%= l.getIdLivraison() %>"
                                        data-client="<%= l.getNomClient() %>"
                                        data-produit="<%= l.getProduit() %>">
                                    <i class="bi bi-trash-fill"></i>
                                </button>
                            </div>
                        </td>
                    </tr>
                <% } } %>
                </tbody>
            </table>
        </div>
    </div>

    <p class="text-muted small mt-3">
        <i class="bi bi-info-circle me-1"></i>
        Total affiché : <strong><%= nbTotal %></strong> livraison(s).
    </p>
</div>

<!-- ══ DELETE CONFIRMATION MODAL ══════════════════════════════════════ -->
<div class="modal fade" id="deleteModal" tabindex="-1" aria-labelledby="deleteModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg rounded-4">
            <div class="modal-header border-0 pb-0">
                <h5 class="modal-title fw-bold text-danger" id="deleteModalLabel">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>Confirmer la suppression
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body pt-2">
                <p class="mb-1">Voulez-vous vraiment supprimer cette livraison ?</p>
                <p class="text-muted small">
                    Client : <strong id="modalClient"></strong><br/>
                    Produit : <strong id="modalProduit"></strong>
                </p>
                <p class="text-danger small"><i class="bi bi-info-circle me-1"></i>Cette action est irréversible.</p>
            </div>
            <div class="modal-footer border-0 pt-0">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Annuler</button>
                <form id="deleteForm" method="post" action="" class="d-inline">
                    <input type="hidden" name="action" value="supprimer"/>
                    <button type="submit" class="btn btn-danger fw-bold">
                        <i class="bi bi-trash me-1"></i>Supprimer
                    </button>
                </form>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
    // Populate the delete modal with the row's data
    const deleteModal = document.getElementById('deleteModal');
    deleteModal.addEventListener('show.bs.modal', function (event) {
        const btn      = event.relatedTarget;
        const id       = btn.getAttribute('data-id');
        const client   = btn.getAttribute('data-client');
        const produit  = btn.getAttribute('data-produit');

        document.getElementById('modalClient').textContent  = client;
        document.getElementById('modalProduit').textContent = produit;
        document.getElementById('deleteForm').action =
            '<%= ctx %>/livraisons/supprimer?id=' + id;
    });
</script>
</body>
</html>
