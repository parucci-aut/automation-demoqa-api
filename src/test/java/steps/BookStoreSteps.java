package steps;

import base.BaseTest;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import utils.ApiUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class BookStoreSteps extends BaseTest {

    private static String criarUsuario = "antonio" + System.currentTimeMillis();
    private static String criarPassword = "Automacao@0987";
    private Response response;
    private static String userId;
    private static List<String> listaLivros;
    private static String primeiroLivro;
    private static String segundoLivro;


    @Given("Criar um usuário")
    public void criar_um_usuário() {
        System.out.println("==============Criando usuário: " + criarUsuario + " ==============" + "\n");
        response = request()
                .body(ApiUtils.criarUsuarioJson(criarUsuario, criarPassword))
                .when()
                .log().all()
                .post("/Account/v1/User")
                .then()
                .log().all()
                .extract()
                .response()
        ;

        int status = response.getStatusCode();
        String body = response.getBody().asString();

        assertTrue(status == 201, "Não retornou o status Code esperado 201 ==> " + status);

        System.out.println(status);
        System.out.println(body);

        // opcional — se quiser extrair userId apenas se existir
        if (response.getBody().asString().contains("userID")) {
            userId = response.jsonPath().getString("userID");
            System.out.println(userId);
        }

    }

    @Given("Gerar um token de acesso")
    public void gerar_um_token_de_acesso() {
        System.out.println("==============Gerando token de acesso==============\n");
        response = request()
                .body(ApiUtils.criarUsuarioJson(criarUsuario, criarPassword))
                .when()
                .log().all()
                .post("/Account/v1/GenerateToken")
                .then()
                .log().all()
                .extract().response();

        token = response.jsonPath().getString("token");
        assertEquals(200, response.statusCode());

    }

    @Given("Confirmar se o usuário criado está autorizado")
    public void confirmar_se_o_usuário_criado_está_autorizado() {
        System.out.println("==============Confirmando usuário==============\n");
        response = request()
                .body(ApiUtils.criarUsuarioJson(criarUsuario, criarPassword))
                .when()
                .log().all()
                .post("/Account/v1/Authorized")
        ;

        response.then().log().all();

        Boolean autorizado = response.as(Boolean.class);

        System.out.println("Usuário autorizado? " + autorizado);

        assertNotNull(autorizado, "O retorno está nulo!");
        assertTrue(autorizado, "Usuário não está autorizado!");

    }

    @When("Listar os livros disponíveis")
    public void listar_os_livros_disponíveis() {
        System.out.println("==============Listando livros disponíveis==============\n");

        response = requestWithAuth()
                .when()
                .get("/BookStore/v1/Books")
                .then()
                .log().all()
                .extract().response();

    }

    @When("Alugar dois livros de livre escolha")
    public void alugar_dois_livros_de_livre_escolha() {
        System.out.println("==============Alugando 2 livros==============\n");

        response = requestWithAuth()
                .when()
                .get("/BookStore/v1/Books")
                .then()
                .extract().response()
        ;

        listaLivros = response.jsonPath().getList("books.isbn");
        assertTrue(listaLivros.size() > 1, "A lista de livros deve conter mais de um livro");

        // Selecionar dois livros aleatórios
        primeiroLivro = listaLivros.get(2);
        segundoLivro = listaLivros.get(7);

        String requestBody = "{\n" +
                "  \"userId\": \"" + userId + "\",\n" +
                "  \"collectionOfIsbns\": [\n" +
                "    { \"isbn\": \"" + primeiroLivro + "\" },\n" +
                "    { \"isbn\": \"" + segundoLivro + "\" }\n" +
                "  ]\n" +
                "}";

        Response alugarLivros = requestWithAuth()
                .body(requestBody)
                .when()
                .post("/BookStore/v1/Books")
                .then()
                .extract().response();

        System.out.println("Status da requisição de aluguel: " + alugarLivros.getStatusCode());
        System.out.println("Livros alugados: " + alugarLivros.getBody().asPrettyString());

        assertEquals(201, alugarLivros.statusCode(), "Falha ao adicionar livros!");

    }

    @Then("Listar os detalhes do usuário com os livros escolhidos")
    public void listar_os_detalhes_do_usuário_com_os_livros_escolhidos() {
        System.out.println("==============Listar detalhes do usuário e livros==============\n");

        assertNotNull(userId, "userId está nulo!");

        System.out.println("Buscando detalhes do usuário: " + userId);

        // Requisição com token
        response = requestWithAuth()
                .when()
                .get("/Account/v1/User/" + userId)
                .then()
                .log().all()
                .extract().response();

        assertEquals(200, response.getStatusCode(), "Erro ao buscar usuário");

        List<Map<String, String>> livrosAlugados = response.jsonPath().getList("books");

        System.out.println("Livros do usuário:");
        if (livrosAlugados != null && !livrosAlugados.isEmpty()) {
            livrosAlugados.forEach(livro -> {
                String isbn = livro.get("isbn");
                String titulo = livro.get("title");
                System.out.println(" - ISBN: " + isbn + " | Título: " + titulo);
            });

        } else {
            System.out.println("Nenhum livro encontrado para este usuário.");
        }

    }

}




