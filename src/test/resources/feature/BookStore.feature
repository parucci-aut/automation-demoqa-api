Feature: Teste de API

Scenario: Criar e validar usuário

 Given Criar um usuário
 And Gerar um token de acesso
 And Confirmar se o usuário criado está autorizado
 When Listar os livros disponíveis
 And Alugar dois livros de livre escolha
 Then Listar os detalhes do usuário com os livros escolhidos
