package app.product;

import static spark.Spark.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ProductRoutes {

    private static final ProductDAO dao = new ProductDAO();

    public static void register() {
        // home -> lista
        get("/", (req, res) -> {
            res.redirect("/products");
            return null;
        });

        // Lista (HTML)
        get("/products", (req, res) -> {
            res.type("text/html; charset=utf-8");
            List<Product> list = dao.listAll();
            StringBuilder sb = new StringBuilder();
            sb.append("<!doctype html>\n")
              .append("<html lang=\"pt-br\">\n")
              .append("<head>\n")
              .append("  <meta charset=\"utf-8\"/>\n")
              .append("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"/>\n")
              .append("  <title>Produtos</title>\n")
              .append("  <style>\n")
              .append("    body { font-family: system-ui, -apple-system, Segoe UI, Roboto, sans-serif; margin: 2rem; }\n")
              .append("    table { border-collapse: collapse; width: 100%; max-width: 900px; }\n")
              .append("    th, td { border: 1px solid #e5e7eb; padding: .6rem .8rem; text-align: left; }\n")
              .append("    th { background: #f9fafb; }\n")
              .append("    .actions { display: flex; gap: .5rem; }\n")
              .append("    a, button { font-size: 0.95rem; }\n")
              .append("    a { color: #2563eb; text-decoration: none; }\n")
              .append("    a:hover { text-decoration: underline; }\n")
              .append("    form { display: inline; }\n")
              .append("    .topbar { margin-bottom: 1rem; display: flex; gap: 1rem; align-items: center; }\n")
              .append("    .new { display: inline-block; background: #16a34a; color: white; padding: .5rem .8rem; border-radius: 8px; text-decoration: none; }\n")
              .append("  </style>\n")
              .append("</head>\n")
              .append("<body>\n")
              .append("  <div class=\"topbar\">\n")
              .append("    <h1 style=\"margin:0;\">Produtos</h1>\n")
              .append("    <a class=\"new\" href=\"/new.html\">+ Novo</a>\n")
              .append("  </div>\n")
              .append("  <table>\n")
              .append("    <thead>\n")
              .append("      <tr><th>ID</th><th>Nome</th><th>Preço (R$)</th><th>Ações</th></tr>\n")
              .append("    </thead>\n")
              .append("    <tbody>\n");

            for (Product p : list) {
                sb.append("<tr>")
                  .append("<td>").append(p.getId()).append("</td>")
                  .append("<td><a href=\"/products/").append(p.getId()).append("\">")
                  .append(escape(p.getName())).append("</a></td>")
                  .append("<td>").append(p.getPrice()).append("</td>")
                  .append("<td class='actions'>")
                  .append("<a href=\"/products/").append(p.getId()).append("/edit\">Editar</a> ")
                  .append("<form method='post' action='/products/").append(p.getId()).append("/delete' onsubmit='return confirm(\"Excluir?\")'>")
                  .append("<button type='submit'>Excluir</button></form>")
                  .append("</td>")
                  .append("</tr>");
            }
            sb.append("    </tbody>\n")
              .append("  </table>\n")
              .append("</body>\n")
              .append("</html>\n");
            return sb.toString();
        });

        // Detalhe
        get("/products/:id", (req, res) -> {
            res.type("text/html; charset=utf-8");
            long id = parseId(req.params(":id"));
            Optional<Product> opt = dao.findById(id);
            if (opt.isEmpty()) {
                res.status(404);
                return "<h1>Produto não encontrado</h1><p><a href='/products'>Voltar</a></p>";
            }
            Product p = opt.get();
            return "<!doctype html>\n" +
                   "<html lang='pt-br'>\n" +
                   "<head><meta charset='utf-8'/><title>Produto " + escape(p.getName()) + "</title></head>\n" +
                   "<body>\n" +
                   "  <h1>Produto #" + p.getId() + "</h1>\n" +
                   "  <p><strong>Nome:</strong> " + escape(p.getName()) + "</p>\n" +
                   "  <p><strong>Preço (R$):</strong> " + p.getPrice() + "</p>\n" +
                   "  <p><a href='/products/" + p.getId() + "/edit'>Editar</a> | <a href='/products'>Voltar</a></p>\n" +
                   "</body>\n" +
                   "</html>";
        });

        // Form de edição
        get("/products/:id/edit", (req, res) -> {
            res.type("text/html; charset=utf-8");
            long id = parseId(req.params(":id"));
            Optional<Product> opt = dao.findById(id);
            if (opt.isEmpty()) {
                res.status(404);
                return "<h1>Produto não encontrado</h1><p><a href='/products'>Voltar</a></p>";
            }
            Product p = opt.get();
            StringBuilder sb = new StringBuilder();
            sb.append("<!doctype html>\n")
              .append("<html lang='pt-br'>\n")
              .append("<head>\n")
              .append("  <meta charset='utf-8'/>\n")
              .append("  <title>Editar Produto</title>\n")
              .append("  <style>\n")
              .append("    body { font-family: system-ui, -apple-system, Segoe UI, Roboto, sans-serif; margin: 2rem; }\n")
              .append("    form { max-width: 420px; display: grid; gap: 0.75rem; }\n")
              .append("    input[type=\"text\"], input[type=\"number\"] { padding: .6rem .8rem; border: 1px solid #ccc; border-radius: 8px; }\n")
              .append("    button { padding: .6rem 1rem; border: none; border-radius: 8px; cursor: pointer; }\n")
              .append("    .row { display: grid; gap: .25rem; }\n")
              .append("    .actions { display: flex; gap: .5rem; }\n")
              .append("    a { color: #2563eb; text-decoration: none; }\n")
              .append("    a:hover { text-decoration: underline; }\n")
              .append("  </style>\n")
              .append("</head>\n")
              .append("<body>\n")
              .append("  <h1>Editar Produto</h1>\n")
              .append("  <form action=\"/products/").append(p.getId()).append("\" method=\"post\">\n")
              .append("    <div class=\"row\">\n")
              .append("      <label for=\"name\">Nome</label>\n")
              .append("      <input id=\"name\" name=\"name\" type=\"text\" required value=\"").append(escape(p.getName())).append("\"/>\n")
              .append("    </div>\n")
              .append("    <div class=\"row\">\n")
              .append("      <label for=\"price\">Preço (R$)</label>\n")
              .append("      <input id=\"price\" name=\"price\" type=\"number\" step=\"0.01\" min=\"0\" required value=\"").append(p.getPrice()).append("\"/>\n")
              .append("    </div>\n")
              .append("    <div class=\"actions\">\n")
              .append("      <button type=\"submit\">Salvar</button>\n")
              .append("      <a href=\"/products\">Cancelar</a>\n")
              .append("    </div>\n")
              .append("  </form>\n")
              .append("</body>\n")
              .append("</html>\n");
            return sb.toString();
        });

        // Create (POST) - do /new.html
        post("/products", (req, res) -> {
            String name = trimOrNull(req.queryParams("name"));
            String priceStr = trimOrNull(req.queryParams("price"));
            Validation v = validate(name, priceStr);
            if (!v.ok) {
                res.status(400);
                res.type("text/html; charset=utf-8");
                return "<h1>Erro de validação</h1><p>" + escape(v.message) + "</p><p><a href='/new.html'>Voltar</a></p>";
            }
            long id = dao.insert(name, new BigDecimal(priceStr));
            res.redirect("/products/" + id);
            return null;
        });

        // Update (POST)
        post("/products/:id", (req, res) -> {
            long id = parseId(req.params(":id"));
            String name = trimOrNull(req.queryParams("name"));
            String priceStr = trimOrNull(req.queryParams("price"));
            Validation v = validate(name, priceStr);
            if (!v.ok) {
                res.status(400);
                res.type("text/html; charset=utf-8");
                return "<h1>Erro de validação</h1><p>" + escape(v.message) + "</p><p><a href='/products/" + id + "/edit'>Voltar</a></p>";
            }
            boolean ok = dao.update(id, name, new BigDecimal(priceStr));
            if (!ok) {
                res.status(404);
                return "<h1>Produto não encontrado</h1><p><a href='/products'>Voltar</a></p>";
            }
            res.redirect("/products/" + id);
            return null;
        });

        // Delete (POST)
        post("/products/:id/delete", (req, res) -> {
            long id = parseId(req.params(":id"));
            dao.delete(id);
            res.redirect("/products");
            return null;
        });
    }

    private static long parseId(String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            halt(400, "ID inválido");
            return -1;
        }
    }

    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static Validation validate(String name, String priceStr) {
        if (name == null || name.length() < 2) return Validation.fail("Nome deve ter pelo menos 2 caracteres.");
        if (priceStr == null) return Validation.fail("Preço é obrigatório.");
        try {
            BigDecimal bd = new BigDecimal(priceStr);
            if (bd.scale() > 2) return Validation.fail("Preço deve ter no máximo 2 casas decimais.");
            if (bd.compareTo(BigDecimal.ZERO) < 0) return Validation.fail("Preço não pode ser negativo.");
        } catch (NumberFormatException e) {
            return Validation.fail("Preço inválido.");
        }
        return Validation.ok();
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static class Validation {
        boolean ok;
        String message;
        static Validation ok() { Validation v = new Validation(); v.ok = true; return v; }
        static Validation fail(String m) { Validation v = new Validation(); v.ok = false; v.message = m; return v; }
    }
}
