package servelet;

import dao.LivraisonDAO;
import model.Livraison;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.text.SimpleDateFormat;

/**
 * Servlet handling edit-redirect and delete for livraisons.
 *
 * Routes:
 *   GET  /livraisons/modifier?id={n}  → reads the livraison, then
 *                                         redirects to modifierLivraison.xhtml
 *                                         with all fields as query params.
 *   POST /livraisons/supprimer?id={n} → deletes the livraison then
 *                                         redirects back to the list.
 */
@WebServlet(urlPatterns = {"/livraisons/modifier", "/livraisons/supprimer"})
public class LivraisonActionServlet extends HttpServlet {

    private final LivraisonDAO dao = new LivraisonDAO();
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    // ── GET : charger pour modification ──────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/livraisons?erreur=ID+manquant");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/livraisons?erreur=ID+invalide");
            return;
        }

        try {
            Livraison l = dao.getLivraisonById(id);
            if (l == null) {
                resp.sendRedirect(req.getContextPath() + "/livraisons?erreur=Livraison+introuvable");
                return;
            }

            // Build redirect URL to modifierLivraison.xhtml with view params
            String dateStr = l.getDatePrevue() != null
                    ? sdf.format(l.getDatePrevue())
                    : "";

            String redirectUrl = req.getContextPath()
                    + "/modifierLivraison.xhtml"
                    + "?idLivraison=" + l.getIdLivraison()
                    + "&nomClient="   + encode(l.getNomClient())
                    + "&emailClient=" + encode(l.getEmailClient())
                    + "&produit="     + encode(l.getProduit())
                    + "&quantite="    + l.getQuantite()
                    + "&statut="      + encode(l.getStatut())
                    + "&datePrevue="  + encode(dateStr);

            resp.sendRedirect(redirectUrl);

        } catch (Exception e) {
            req.getSession().setAttribute("erreur", "Erreur lors du chargement : " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/livraisons");
        }
    }

    // ── POST : supprimer ──────────────────────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/livraisons?erreur=ID+manquant");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/livraisons?erreur=ID+invalide");
            return;
        }

        try {
            boolean ok = dao.supprimerLivraison(id);
            if (ok) {
                req.getSession().setAttribute("successMsg",
                        "Livraison #" + id + " supprimée avec succès.");
            } else {
                req.getSession().setAttribute("erreur",
                        "La suppression a échoué (livraison introuvable).");
            }
        } catch (Exception e) {
            req.getSession().setAttribute("erreur",
                    "Erreur lors de la suppression : " + e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/livraisons");
    }

    // ── Helper : URL-encode a string ──────────────────────────────────────
    private String encode(String s) {
        if (s == null) return "";
        try {
            return java.net.URLEncoder.encode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }
}
