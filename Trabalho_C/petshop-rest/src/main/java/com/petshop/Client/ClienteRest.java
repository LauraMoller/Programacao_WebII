package com.petshop.Client;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ClienteRest {

    private static final String BASE_URL = "http://localhost:8081";
    private static final String ADMIN_LOGIN = "admin";
    private static final String ADMIN_SENHA = "admin123";

    private static final boolean PAUSAR = true;

    private static final HttpClient http = HttpClient.newHttpClient();
    private static final Scanner teclado = new Scanner(System.in);

    private record Resposta(int status, String corpo) {}

    public static void main(String[] args) {
        String sufixo = String.valueOf(System.currentTimeMillis() % 1_000_000);

        etapa("1. LOGIN DO ADMINISTRADOR (gera o token JWT)");
        String token = extrairTexto(enviar("POST", "/auth/login",
                "{\"login\":\"" + ADMIN_LOGIN + "\",\"senha\":\"" + ADMIN_SENHA + "\"}", null).corpo(), "token");
        if (token == null) {
            System.out.println("Não foi possível fazer login. Confira se o servidor está rodando e a senha do admin.");
            return;
        }

        etapa("2. INSERT DE TUTORES (exige token de ADMIN)");
        Long ana = extrairId(enviar("POST", "/tutores",
                "{\"nome\":\"Ana Souza\",\"telefone\":\"4799" + sufixo + "\",\"endereco\":\"Rua XV de Novembro, 100\"}", token));
        Long bruno = extrairId(enviar("POST", "/tutores",
                "{\"nome\":\"Bruno Lima\",\"telefone\":\"4798" + sufixo + "\",\"endereco\":\"Rua 7 de Setembro, 50\"}", token));

        etapa("3. INSERT DE PETS (exige token de ADMIN)");
        Long rex = extrairId(enviar("POST", "/pets",
                "{\"nome\":\"Rex\",\"peso\":12.5,\"idade\":3,\"especie\":\"CACHORRO\"}", token));
        Long mimi = extrairId(enviar("POST", "/pets",
                "{\"nome\":\"Mimi\",\"peso\":4.2,\"idade\":2,\"especie\":\"GATO\"}", token));
        Long thor = extrairId(enviar("POST", "/pets",
                "{\"nome\":\"Thor\",\"peso\":30.0,\"idade\":8,\"especie\":\"CACHORRO\"}", token));

        etapa("4. RELAÇÃO N-N (tabela pet_tutor)");
        enviar("POST", "/pets/" + rex + "/tutores/" + ana, null, token);    
        enviar("POST", "/pets/" + rex + "/tutores/" + bruno, null, token);
        enviar("POST", "/pets/" + mimi + "/tutores/" + ana, null, token);  

        etapa("5. SELECT ALL E SELECT BY ID (públicos, sem token)");
        enviar("GET", "/pets", null, null);
        enviar("GET", "/pets/" + rex, null, null);
        enviar("GET", "/tutores", null, null);
        enviar("GET", "/tutores/" + ana, null, null);

        etapa("6. SELECTS EXTRAS");
        enviar("GET", "/pets/especie/CACHORRO", null, null);
        enviar("GET", "/pets/buscar?nome=" + url("re"), null, null);
        enviar("GET", "/tutores/buscar?nome=" + url("ana"), null, null);
        enviar("GET", "/tutores/telefone/4799" + sufixo, null, null);

        etapa("7. UPDATE (exige token de ADMIN)");
        enviar("PUT", "/pets/" + rex,
                "{\"nome\":\"Rex\",\"peso\":13.2,\"idade\":4,\"especie\":\"CACHORRO\"}", token);
        enviar("PUT", "/tutores/" + bruno,
                "{\"nome\":\"Bruno Lima Silva\",\"telefone\":\"4798" + sufixo + "\",\"endereco\":\"Av. Brasil, 200\"}", token);

        etapa("8. GERENCIAR USUÁRIOS (somente ADMIN)");
        String loginCliente = "maria" + sufixo;
        Long maria = extrairId(enviar("POST", "/usuarios",
                "{\"nome\":\"Maria Cliente\",\"login\":\"" + loginCliente + "\",\"senha\":\"123456\",\"papel\":\"CLIENTE\"}", token));
        enviar("GET", "/usuarios", null, token);
        enviar("GET", "/usuarios/" + maria, null, token);
        enviar("PUT", "/usuarios/" + maria,
                "{\"nome\":\"Maria da Silva\",\"login\":\"" + loginCliente + "\",\"senha\":\"123456\",\"papel\":\"CLIENTE\"}", token);
        enviar("GET", "/usuarios/papel/CLIENTE", null, token);
        enviar("GET", "/usuarios/buscar?nome=" + url("maria"), null, token);

        etapa("9. ERROS ESPERADOS (exceções com código HTTP)");
        titulo("404: pet inexistente");
        enviar("GET", "/pets/999999", null, null);

        titulo("400: dados inválidos");
        enviar("POST", "/pets", "{\"nome\":\"\",\"peso\":-2,\"idade\":-1,\"especie\":\"GATO\"}", token);

        titulo("400: espécie inexistente");
        enviar("GET", "/pets/especie/DRAGAO", null, null);

        titulo("401: insert sem token");
        enviar("POST", "/pets", "{\"nome\":\"Bob\",\"peso\":5,\"idade\":1,\"especie\":\"ROEDOR\"}", null);

        titulo("401: senha errada");
        enviar("POST", "/auth/login", "{\"login\":\"admin\",\"senha\":\"errada\"}", null);

        titulo("403: CLIENTE autenticado tentando inserir (não tem permissão)");
        String tokenCliente = extrairTexto(enviar("POST", "/auth/login",
                "{\"login\":\"" + loginCliente + "\",\"senha\":\"123456\"}", null).corpo(), "token");
        enviar("POST", "/tutores", "{\"nome\":\"Teste\",\"telefone\":\"4733" + sufixo + "\",\"endereco\":\"Rua A\"}", tokenCliente);

        titulo("409: telefone repetido");
        enviar("POST", "/tutores", "{\"nome\":\"Outra Ana\",\"telefone\":\"4799" + sufixo + "\",\"endereco\":\"Rua B\"}", token);

        titulo("409: vínculo repetido");
        enviar("POST", "/pets/" + rex + "/tutores/" + ana, null, token);

        etapa("10. DELETE (exige token de ADMIN)");
        enviar("DELETE", "/pets/" + rex + "/tutores/" + bruno, null, token); 
        enviar("DELETE", "/pets/" + thor, null, token);
        enviar("DELETE", "/usuarios/" + maria, null, token);
        enviar("GET", "/pets/" + thor, null, null);                           

        etapa("FIM: confira no MariaDB: SELECT * FROM petshop.pet_tutor;");
    }

    private static Resposta enviar(String metodo, String caminho, String json, String token) {
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(BASE_URL + caminho));

        if (json != null) {
            req.header("Content-Type", "application/json");
            req.method(metodo, HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
        } else {
            req.method(metodo, HttpRequest.BodyPublishers.noBody());
        }
        if (token != null) {
            req.header("Authorization", "Bearer " + token);
        }

        System.out.println("\n>>> " + metodo + " " + caminho + (token != null ? "   [com token]" : ""));
        if (json != null) {
            System.out.println("    corpo: " + json);
        }

        try {
            HttpResponse<String> resp = http.send(req.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            System.out.println("<<< " + resp.statusCode() + " " + descricao(resp.statusCode()));
            if (!resp.body().isBlank()) {
                System.out.println(formatarJson(resp.body()));
            }
            return new Resposta(resp.statusCode(), resp.body());
        } catch (java.net.ConnectException e) {
            System.out.println("ERRO: não foi possível conectar em " + BASE_URL
                    + ". A PetshopRestApplication está rodando?");
            System.exit(1);
        } catch (Exception e) {
            System.out.println("ERRO na requisição: " + e);
        }
        return new Resposta(0, "");
    }

    private static String descricao(int status) {
        return switch (status) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 204 -> "No Content";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 409 -> "Conflict";
            case 415 -> "Unsupported Media Type";
            case 500 -> "Internal Server Error";
            default -> "";
        };
    }

    private static String extrairTexto(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }


    private static Long extrairId(Resposta r) {
        Matcher m = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(r.corpo());
        return m.find() ? Long.valueOf(m.group(1)) : -1L;
    }


    private static String formatarJson(String json) {
        StringBuilder sb = new StringBuilder("    ");
        int nivel = 0;
        boolean emTexto = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                emTexto = !emTexto;
            }
            if (emTexto) {
                sb.append(c);
                continue;
            }
            switch (c) {
                case '{', '[' -> {
                    char fecha = c == '{' ? '}' : ']';
                    if (i + 1 < json.length() && json.charAt(i + 1) == fecha) { 
                        sb.append(c).append(fecha);
                        i++;
                    } else {
                        sb.append(c).append('\n').append("    ").append("  ".repeat(++nivel));
                    }
                }
                case '}', ']' -> sb.append('\n').append("    ").append("  ".repeat(--nivel)).append(c);
                case ',' -> sb.append(c).append('\n').append("    ").append("  ".repeat(nivel));
                case ':' -> sb.append(": ");
                default -> {
                    if (!Character.isWhitespace(c)) sb.append(c);
                }
            }
        }
        return sb.toString();
    }



    private static void etapa(String nome) {
        if (PAUSAR) {
            System.out.print("\n[ENTER para continuar] ");
            teclado.nextLine();
        }
        System.out.println("\n==================================================================");
        System.out.println(" " + nome);
        System.out.println("==================================================================");
    }

    private static void titulo(String texto) {
        System.out.println("\n--- " + texto);
    }

    private static String url(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }
}
