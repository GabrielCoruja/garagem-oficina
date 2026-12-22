# 🔧 Oficina da Garagem Coruja

[![CI](https://github.com/GabrielCoruja/java-spring-ecommerce-api/actions/workflows/ci.yml/badge.svg)](https://github.com/GabrielCoruja/java-spring-ecommerce-api/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java_21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4.2-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security_+_JWT-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![Angular](https://img.shields.io/badge/Angular_21-DD0031?style=flat-square&logo=angular&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL_18-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ_4-FF6600?style=flat-square&logo=rabbitmq&logoColor=white)

Um elevador, um gaveteiro com etiquetas de LED e a dona do estoque de peças. A Oficina revisa os carros da Locadora e separa as peças que a Loja vende.

Ela é um dos quatro sistemas da [Garagem Coruja](https://github.com/GabrielCoruja/GabrielCoruja.github.io/tree/main/garagem-central). Cada um tem o próprio servidor e o próprio banco, e eles só conversam por mensagens no RabbitMQ.

**Abra a demonstração: https://gabrielcoruja.github.io/garagem-oficina/**

Ela roda sem instalar nada, com os quatro back-ends simulados no navegador.

**Quer tentar quebrar?** O [desafio](https://gabrielcoruja.github.io/garagem-oficina/?desafio) é este: reponha uma gaveta com o crachá do aprendiz.

![Oficina à noite, com uma Kombi no elevador e doze gavetas de peças ao lado](docs/tela.webp)

## O que ela faz

- **Revisão a cada 10.000 km:** quando a Locadora avisa a quilometragem de um carro devolvido, a Oficina decide se abre uma revisão.
- **Elevador:** começar uma revisão ergue o carro. Terminar tira o kit das gavetas (pastilhas, fluido e filtro) e libera o carro. Se faltar peça, a revisão espera a reposição.
- **Estoque:** cada pedido da Loja é separado inteiro ou recusado inteiro, com a lista do que faltou. Pedido cancelado volta para a gaveta.
- **Crachás:** cada pessoa vê e faz o que o perfil dela permite.
- **Histórico:** toda saída de peça fica registrada, com o motivo.

## Como ela conversa com os outros

| Mensagem | Direção | O que acontece |
| :-- | :-- | :-- |
| `rental.finished` | chega da Locadora | Confere se está na hora da revisão |
| `maintenance.opened`, `maintenance.finished` | saem para a Locadora | O carro sai da frota, ou volta |
| `order.created`, `order.cancelled` | chegam da Loja | Separar as peças, ou devolver |
| `stock.reserved`, `stock.rejected` | saem para a Loja | O pedido pode seguir, ou faltou peça |
| `stock.changed` | sai para a Loja | A vitrine mostra o estoque novo |

- **Caixa de saída:** a mensagem é gravada no banco na mesma transação da mudança e só depois vai para o RabbitMQ. Se ele cair, a Oficina continua atendendo.
- **Caixa de entrada:** o número de cada mensagem lida fica anotado, então a segunda cópia não tira peça duas vezes.
- **Fila de erros:** três tentativas, com 5 segundos entre elas. Depois a mensagem vai para `workshop.dead` e as outras seguem.

O formato das mensagens é o [CloudEvents](https://cloudevents.io/), e os testes conferem cada uma com o contrato que fica na central.

## Rodar na sua máquina

Com Docker:

```sh
git clone https://github.com/GabrielCoruja/java-spring-ecommerce-api.git
cd java-spring-ecommerce-api
docker compose up --build
```

| Endereço | O que é |
| :-- | :-- |
| http://localhost:8082 | Tela |
| http://localhost:3002 | API |
| http://localhost:3002/swagger-ui/index.html | Documentação da API |
| http://localhost:15672 | Painel do RabbitMQ (guest, guest) |

Para ver os quatro sistemas conversando, use a [central](https://github.com/GabrielCoruja/GabrielCoruja.github.io/tree/main/garagem-central), que sobe todos juntos.

<details>
  <summary>Sem Docker, com banco na memória</summary>

Com Java 21 e Node.js 22 ou mais novo. O RabbitMQ é opcional: sem ele, as mensagens esperam no banco.

```sh
cd backend
./mvnw spring-boot:run   # http://localhost:3002
```

```sh
cd frontend
npx npm@11 ci
npm start                # http://localhost:4200, em demonstração
```

Para a tela usar a API, coloque o endereço dela em `frontend/public/config.js`.

</details>

### Crachás de exemplo

A senha dos três é `password`.

| Usuário | Perfil | Pode |
| :-- | :-- | :-- |
| `coruja` | `ADMIN` | Tudo, inclusive cuidar das pessoas |
| `ana` | `MANAGER` | Revisar carros, repor e cadastrar peças |
| `beto` | `USER` | Só consultar |

## API

| Método | Rota | Quem pode | O que faz |
| :-- | :-- | :-- | :-- |
| `POST` | `/auth/login` | todos | Entra e devolve o token JWT |
| `POST` | `/users` | todos | Cadastra uma pessoa. Só um `ADMIN` escolhe outro perfil |
| `GET` | `/users` | `ADMIN` | Lista as pessoas |
| `GET` | `/parts` | com crachá | Lista as peças e o estoque |
| `POST` `PUT` `DELETE` | `/parts/{id}` | `ADMIN`, `MANAGER` | Cadastro de peças |
| `POST` | `/parts/{id}/restock` | `ADMIN`, `MANAGER` | Repõe uma gaveta |
| `GET` | `/service-orders` | com crachá | Lista as revisões |
| `POST` | `/service-orders/{id}/start` e `/finish` | `ADMIN`, `MANAGER` | Começa e termina uma revisão |
| `GET` | `/withdrawals` | com crachá | Saídas de peças |
| `POST` | `/withdrawals` | `ADMIN`, `MANAGER` | Saída no balcão |
| `GET` | `/fleet` | com crachá | Quilometragem e próxima revisão de cada carro |
| `GET` | `/stream` | todos | Avisa a tela quando algo muda (SSE) |

```sh
TOKEN=$(curl -s -X POST http://localhost:3002/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"ana","password":"password"}' | jq -r .token)

curl http://localhost:3002/parts -H "Authorization: Bearer $TOKEN"
```

## Por dentro

```
backend/src/main/java/com/gabriel/workshop/
├── controller/   # rotas, dados de entrada e saída e tratamento de erros
├── service/      # peças, revisões, pedidos da Loja e crachás
├── messaging/    # caixa de saída, caixa de entrada e filas do RabbitMQ
├── entity/ e repository/
├── security/     # Spring Security, filtro do token e permissões
└── stream/       # aviso para as telas abertas
frontend/src/app/
├── lift/         # o elevador
├── drawers/      # as gavetas
├── badges/       # os crachás
├── fleet/        # a quilometragem da frota
└── exits/        # as saídas de peças
```

- **Separar um pedido trava as peças sempre na mesma ordem.** Dois pedidos com as mesmas peças esperam um pelo outro, sem travamento cruzado e sem estoque negativo.
- **As tabelas vêm de migrações do Flyway.** O Hibernate só confere se elas batem com as classes.
- **A tela é Angular sem Zone.js**, com signals. O navegador só redesenha o que mudou.

## Testes

```sh
cd backend && ./mvnw verify
cd frontend && npm test
```

O primeiro comando roda também o Checkstyle, com o estilo do Google para Java. A cada push, o GitHub Actions repete os dois e liga a API com PostgreSQL e RabbitMQ de verdade.

## História

O projeto nasceu como SpringMarket, uma API de e-commerce. O produto virou peça, a venda virou saída da gaveta e os perfis de acesso viraram crachás. A tela, a mensageria e a ligação com os outros três sistemas são desta versão.

## Licença

MIT. Veja [LICENSE](LICENSE).

Feito por [Gabriel Dalseco](https://www.linkedin.com/in/gabrieldalseco/).
