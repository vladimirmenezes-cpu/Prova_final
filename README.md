controle-estoque

----- INSTRUÇÕES DE EXECUÇÃO E CONFIGURAÇÃO DA CONEXÃO -----

1. Inicie o MySQL (XAMPP ou outro) e execute banco/controle_estoque.sql no MySQL Workbench.
   ATENÇÃO: o script começa com DROP DATABASE IF EXISTS e apaga o banco controle_estoque se ele já existir.
2. Edite src/main/resources/application.properties, se necessário, com seu usuário e senha do MySQL (padrão: usuário root, sem senha).
3. Abra a pasta do projeto (a que contém o pom.xml) no VS Code com as extensões Java/Maven. É necessário JDK 17 ou superior.
4. Aguarde o Maven carregar as dependências do projeto.
5. Execute ControleEstoqueApplication.java para iniciar o sistema (ou, no terminal da pasta do projeto: .\mvnw.cmd spring-boot:run).
6. Abra http://localhost:8080/login.html no navegador.
7. No primeiro acesso, clique em "Criar conta" (cadastro.html), cadastre um usuário (senha com no mínimo 6 caracteres) e faça login.
8. Utilize o menu para cadastrar, listar, pesquisar, alterar e excluir categorias e produtos, registrar entradas e saídas e consultar o histórico.
9. Selecione a opção Sair para encerrar a sessão. Para parar o sistema, use Stop no VS Code ou Ctrl+C no terminal.

----- Organização da arquitetura em camadas -----
Model: Usuario.java, Categoria.java, Produto.java, Movimentacao.java e TipoMovimentacao.java.
Repository: UsuarioRepositorio.java, CategoriaRepositorio.java, ProdutoRepositorio.java e MovimentacaoRepositorio.java.
Service: UsuarioService.java, CategoriaService.java, ProdutoService.java e MovimentacaoService.java.
Controller: UsuarioController.java, CategoriaController.java, ProdutoController.java, MovimentacaoController.java e TratadorDeErros.java.
Config: SecurityConfig.java (login, logout e proteção das rotas).
Interface: páginas HTML, CSS e JavaScript em src/main/resources/static (login, cadastro, index, produtos, categorias, movimentacoes e historico).

----- Observações -----
O banco de dados precisa estar em execução para o sistema funcionar. 
O script SQL não cria usuário inicial, o primeiro usuário é criado pela tela de cadastro. 
As senhas são armazenadas com BCrypt. 
O usuário responsável por produtos e movimentações é o usuário logado e é identificado automaticamente. 
A quantidade em estoque só é alterada pelas movimentações de entrada e saída, e a saída não pode ser maior que o estoque disponível. 
Não é possível excluir categoria que possui produtos nem produto que possui movimentações. 
O modelo lógico do banco está em modelo_logico.png e modelo_logico.pdf. 
Em caso de erro de conexão, verifique o endereço do servidor, a porta, o nome do banco (controle_estoque), o usuário e a senha configurados no arquivo application.properties.
