package servelet;

import dao.LivraisonDAO;
import model.Livraison;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet MVC — Contrôleur principal pour la liste des livraisons.
 * URL : /livraisons
 * URL avec filtre : /livraisons?statut=EN_ROUTE
 */
@WebServlet("/livraisons")
public class LivraisonServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private LivraisonDAO livraisonDAO;

    @Override
    public void init() throws ServletException {
        livraisonDAO = new LivraisonDAO();
    }

    // ── GET : afficher la liste ──────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String statut = request.getParameter("statut");
        List<Livraison> livraisons;

        try {
            if (statut != null && !statut.isEmpty() && !statut.equals("TOUS")) {
                livraisons = livraisonDAO.getLivraisonsByStatut(statut);
                request.setAttribute("filtreStatut", statut);
            } else {
                livraisons = livraisonDAO.getAllLivraisons();
                request.setAttribute("filtreStatut", "TOUS");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("erreur", "Erreur base de données : " + e.getMessage());
            livraisons = java.util.Collections.emptyList();
        }

        // Statistiques pour le dashboard
        try {
            List<Livraison> all = livraisonDAO.getAllLivraisons();
            long nbTotal       = all.size();
            long nbPrepa       = all.stream().filter(l -> "EN_PREPARATION".equals(l.getStatut())).count();
            long nbRoute       = all.stream().filter(l -> "EN_ROUTE".equals(l.getStatut())).count();
            long nbLivree      = all.stream().filter(l -> "LIVREE".equals(l.getStatut())).count();
            request.setAttribute("nbTotal",  nbTotal);
            request.setAttribute("nbPrepa",  nbPrepa);
            request.setAttribute("nbRoute",  nbRoute);
            request.setAttribute("nbLivree", nbLivree);
        } catch (SQLException e) {
            // Pas critique, juste les stats
        }

        request.setAttribute("livraisons", livraisons);

        // Dispatcher vers la JSP
        request.getRequestDispatcher("/WEB-INF/jsp/listeLivraisons.jsp")
               .forward(request, response);
    }
}
