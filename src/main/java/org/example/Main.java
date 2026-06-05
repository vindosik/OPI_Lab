package org.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class Main {

    private static final ShelterService shelterService =
            new ShelterService();

    public static void main(String[] args) throws IOException {

        HttpServer server =
                HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", new DashboardHandler());
        server.setExecutor(null);
        server.start();

        System.out.println("Сервер запущено!");
        System.out.println("Перейдіть: http://localhost:8080");
    }

    static class DashboardHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {

            String method = exchange.getRequestMethod();

            if (method.equalsIgnoreCase("POST")) {

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                exchange.getRequestBody(),
                                StandardCharsets.UTF_8
                        )
                );

                String query = reader.readLine();

                String name = "Нове укриття";
                String address = "Не вказано";
                int capacity = 0;

                if (query != null) {

                    String[] pairs = query.split("&");

                    for (String pair : pairs) {

                        String[] idx = pair.split("=");

                        if (idx.length == 2) {

                            String key = idx[0];
                            String value = URLDecoder.decode(
                                    idx[1],
                                    StandardCharsets.UTF_8.name()
                            );

                            if (key.equals("name")) {
                                name = value;
                            }

                            if (key.equals("address")) {
                                address = value;
                            }

                            if (key.equals("capacity")) {
                                capacity = Integer.parseInt(value);
                            }
                        }
                    }
                }

                shelterService.addShelter(
                        name,
                        address,
                        capacity
                );

                exchange.getResponseHeaders()
                        .set("Location", "/");

                exchange.sendResponseHeaders(303, -1);
                return;
            }

            StringBuilder tableRows = new StringBuilder();

            for (Shelter shelter :
                    shelterService.getAll()) {

                String color =
                        shelter.getStatus().equals("Заповнено")
                                ? "amber"
                                : "emerald";

                tableRows.append(
                                "<tr class=\"hover:bg-slate-850 transition-colors\">")
                        .append("<td class=\"p-4 font-semibold text-white\">🛡️ ")
                        .append(shelter.getName())
                        .append("</td>")

                        .append("<td class=\"p-4 text-slate-300\">")
                        .append(shelter.getAddress())
                        .append("</td>")

                        .append("<td class=\"p-4 font-mono text-slate-400\">")
                        .append(shelter.getCapacity())
                        .append(" осіб</td>")

                        .append("<td class=\"p-4\">")
                        .append("<span class=\"px-2.5 py-1 rounded-full text-xs font-bold bg-")
                        .append(color)
                        .append("-500/10 text-")
                        .append(color)
                        .append("-400 border border-")
                        .append(color)
                        .append("-500/20\">● ")
                        .append(shelter.getStatus())
                        .append("</span></td>")

                        .append("</tr>");
            }

            String htmlResponse =
                    "<!DOCTYPE html>" +
                            "<html lang=\"uk\">" +
                            "<head>" +
                            "<meta charset=\"UTF-8\">" +
                            "<title>SafeMap</title>" +
                            "<script src=\"https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4\"></script>" +
                            "</head>" +

                            "<body class=\"bg-slate-950 text-slate-100 font-sans min-h-screen py-10 px-6\">" +

                            "<div class=\"max-w-4xl mx-auto\">" +

                            "<header class=\"border-b border-slate-800 pb-4 mb-8\">" +
                            "<h1 class=\"text-3xl font-black text-transparent bg-clip-text bg-gradient-to-r from-cyan-400 to-blue-500\">SafeMap</h1>" +
                            "<p class=\"text-slate-400\">Система пошуку укриттів</p>" +
                            "</header>" +

                            "<div class=\"bg-slate-900 rounded-xl border border-slate-800 overflow-hidden shadow-xl mb-8\">" +

                            "<table class=\"w-full text-left\">" +

                            "<thead>" +
                            "<tr class=\"bg-slate-950 border-b border-slate-800 text-slate-400 text-xs font-bold uppercase\">" +
                            "<th class=\"p-4\">Назва</th>" +
                            "<th class=\"p-4\">Адреса</th>" +
                            "<th class=\"p-4\">Місткість</th>" +
                            "<th class=\"p-4\">Статус</th>" +
                            "</tr>" +
                            "</thead>" +

                            "<tbody class=\"divide-y divide-slate-800\">" +
                            tableRows +
                            "</tbody>" +

                            "</table>" +
                            "</div>" +

                            "<div class=\"bg-slate-900 rounded-xl border border-slate-800 p-6 shadow-xl\">" +

                            "<h2 class=\"text-lg font-bold mb-4\">Додати укриття</h2>" +

                            "<form method=\"POST\" action=\"/\" class=\"grid grid-cols-1 md:grid-cols-3 gap-4\">" +

                            "<input type=\"text\" name=\"name\" required placeholder=\"Назва\" class=\"w-full bg-slate-950 border border-slate-700 rounded-lg p-2.5\">" +

                            "<input type=\"text\" name=\"address\" required placeholder=\"Адреса\" class=\"w-full bg-slate-950 border border-slate-700 rounded-lg p-2.5\">" +

                            "<input type=\"number\" name=\"capacity\" required placeholder=\"Місткість\" class=\"w-full bg-slate-950 border border-slate-700 rounded-lg p-2.5\">" +

                            "<div class=\"md:col-span-3 text-right\">" +
                            "<button type=\"submit\" class=\"px-5 py-2.5 bg-cyan-600 hover:bg-cyan-500 rounded-lg\">Додати</button>" +
                            "</div>" +

                            "</form>" +
                            "</div>" +

                            "</div>" +
                            "</body>" +
                            "</html>";

            byte[] bytes =
                    htmlResponse.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "text/html; charset=UTF-8"
            );

            exchange.sendResponseHeaders(
                    200,
                    bytes.length
            );

            OutputStream os =
                    exchange.getResponseBody();

            os.write(bytes);
            os.close();
        }
    }
}