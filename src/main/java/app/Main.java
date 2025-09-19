package app;

import static spark.Spark.*;

import app.db.Database;
import app.product.ProductRoutes;

public class Main {
    public static void main(String[] args) {
        int port = Integer.parseInt(
                getenvOrProp("PORT", "4567")
        );
        port(port);

        staticFiles.location("/public");
        Database.init();
        ProductRoutes.register();

        get("/health", (req, res) -> "OK");

        notFound((req, res) -> {
            res.type("text/html; charset=utf-8");
            return "<h1>404</h1><p>Recurso não encontrado.</p>";
        });

        internalServerError((req, res) -> {
            res.type("text/html; charset=utf-8");
            return "<h1>500</h1><p>Erro interno.</p>";
        });
    }

    public static String getenvOrProp(String key, String def) {
        String v = System.getenv(key);
        if (v != null && !v.isBlank()) return v;
        v = System.getProperty(key);
        if (v != null && !v.isBlank()) return v;
        String fromProps = Database.getProperty(key);
        return (fromProps != null && !fromProps.isBlank()) ? fromProps : def;
    }
}