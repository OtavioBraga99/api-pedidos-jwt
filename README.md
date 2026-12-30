# Loja Virtual com Spring Boot e JWT

Aplicação de e-commerce full stack desenvolvida para estudo de autenticação e autorização com Spring Security e JWT. Possui loja com carrinho de compras, fluxo completo de pedidos e painel administrativo para produtos e pedidos.

## Telas

## Catalago para usuario
![catalogo-usuario.png](docs/catalogo-usuario.png)

## Carrinho
![Carrinho](docs/carrinho.png)

## Lista de pedidos para usuario
![pedidos-usuario.png](docs/pedidos-usuario.png)

## Catalago para Admin
![catalago-admin.png](docs/catalago-admin.png)

## Funcionalidades

### Cliente
- Cadastro e login com autenticação JWT
- Catálogo de produtos com busca e paginação
- Carrinho de compras persistido no navegador, com controle de estoque
- Finalização de compra com baixa automática de estoque
- Listagem dos próprios pedidos e cancelamento de pedidos recém-criados

### Administrador
- Criação, edição e exclusão de produtos
- Visualização de todos os pedidos, com identificação do cliente
- Avanço de status do pedido: CRIADO, PAGO, ENVIADO, ENTREGUE
- Gerenciamento de usuários

## Tecnologias

- Java 21
- Spring Boot
- Spring Security com JWT
- Spring Data JPA
- Banco de dados H2
- HTML, CSS e JavaScript puro no front-end

## Como executar

Pré-requisitos: Java 21 e Maven instalados.

## Usuários de teste

O projeto já inicia com dois usuários cadastrados:

| Login | Senha | Perfil | O que pode fazer |
| --- | --- | --- | --- |
| usuario | 123456 | USUARIO | Navegar na loja, montar carrinho e fazer pedidos |
| admin | 123456 | ADMIN | Gerenciar produtos e acompanhar todos os pedidos |

> Usuários criados apenas para facilitar os testes locais. Em um ambiente real, senhas padrão devem ser removidas.

```bash
git clone https://github.com/OtavioBraga99/api-pedidos-jwt
cd jwt
./mvnw spring-boot:run
```
Depois é só acessar http://localhost:8080 no navegador.

## Endpoints principais

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| POST | /auth/registrar | Público | Cadastro de usuário |
| POST | /auth/login | Público | Login, retorna o token JWT |
| GET | /produtos | Público | Lista os produtos |
| POST | /produtos | ADMIN | Cria um produto |
| PUT | /produtos/{id} | ADMIN | Edita um produto |
| DELETE | /produtos/{id} | ADMIN | Exclui um produto |
| POST | /pedidos | USUARIO | Cria um pedido a partir do carrinho |
| GET | /pedidos | Autenticado | Lista os pedidos do usuário logado |
| GET | /pedidos/todos | ADMIN | Lista todos os pedidos |
| PATCH | /pedidos/{id}/status | ADMIN | Avança o status do pedido |
| PATCH | /pedidos/{id}/cancelar | Autenticado | Cancela o próprio pedido |

## Estrutura do projeto

- `controller`: endpoints REST
- `service`: regras de negócio
- `model`: entidades JPA
- `dto`: objetos de entrada e saída da API
- `security`: configuração do Spring Security e filtro JWT
- `resources/static`: front-end da loja