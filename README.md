<h1 align="center">NotaCerta</h1>

<p align="center">
  API que valida o XML de uma <strong>NF-e</strong> e explica cada erro em português claro,<br>
  com a correção sugerida, antes que a SEFAZ rejeite a nota.
</p>

<p align="center">
  <a href="https://github.com/Almeideca/notacerta/actions/workflows/ci.yml"><img src="https://github.com/Almeideca/notacerta/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <img src="https://img.shields.io/badge/Java-21-ff5b45?logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot-4.2-2b44ff?logo=springboot&logoColor=white" alt="Spring Boot 4.2">
  <img src="https://img.shields.io/badge/testes-49_passando-ffd23f" alt="49 testes">
  <img src="https://img.shields.io/badge/licença-MIT-lightgrey" alt="Licença MIT">
</p>

<p align="center">
  <a href="https://almeideca.github.io/#notacerta"><strong>Testar agora no navegador →</strong></a><br>
  <sub>Demonstração com as mesmas regras e mensagens desta API, rodando direto na página do portfólio.</sub>
</p>

---

## O problema

Quem trabalha com ERP conhece a cena: a nota volta rejeitada, a mensagem da SEFAZ é um código e uma frase técnica, e o cliente está esperando para faturar. Muitos desses erros dá para pegar **antes** de transmitir: CFOP de operação interna numa venda para outro estado, ICMS ou IPI calculado errado, soma dos itens diferente do total.

O NotaCerta recebe o XML, confere essas regras e responde **o que está errado, onde está e como corrigir**.

## Exemplo

Uma venda de SP para RJ emitida com CFOP 5102, com o ICMS e o IPI de itens calculados errado:

```bash
curl -X POST http://localhost:8080/api/v1/nfe/validar \
  -H "Content-Type: application/xml" \
  --data-binary @exemplos/nfe-com-erros.xml
```

Resposta (3 dos 8 problemas encontrados):

```json
{
  "valida": false,
  "chave": "35261211222333000181550010000012351123456782",
  "erros": 7,
  "avisos": 0,
  "problemas": [
    {
      "codigo": "CFOP_DESTINO",
      "severidade": "ERRO",
      "campo": "det[1]/prod/CFOP",
      "mensagem": "Item 1: o CFOP 5102 é de operação dentro do estado, mas o emitente é de SP e o destinatário é de RJ. Use um CFOP 6xxx, como 6102."
    },
    {
      "codigo": "ICMS_CALCULO",
      "severidade": "ERRO",
      "campo": "det[2]/imposto/ICMS/vICMS",
      "mensagem": "Item 2: o ICMS informado é R$ 18,00, mas base R$ 100,00 × alíquota 12% dá R$ 12,00."
    },
    {
      "codigo": "TOTAL_PRODUTOS",
      "severidade": "ERRO",
      "campo": "total/ICMSTot/vProd",
      "mensagem": "O total do valor dos produtos na nota é R$ 1.250,00, mas a soma dos itens dá R$ 1.200,00 (diferença de R$ 50,00)."
    }
  ]
}
```

Os XMLs de exemplo ficam em [`exemplos/`](exemplos) e usam dados fictícios.

## O que é validado

| Regra | O que confere | Código do problema |
|---|---|---|
| Chave de acesso | 44 dígitos, dígito verificador (módulo 11), UF e CNPJ dentro da chave batem com a nota | `CHAVE_FORMATO`, `CHAVE_DV`, `CHAVE_UF`, `CHAVE_CNPJ` |
| CNPJ / CPF | Dígitos verificadores do emitente e do destinatário | `DOC_EMITENTE`, `DOC_DESTINATARIO` |
| CFOP | Formato; entrada × saída; dentro do estado (5xxx), outro estado (6xxx) ou exterior (7xxx), comparando as UFs | `CFOP_FORMATO`, `CFOP_TIPO`, `CFOP_DESTINO` |
| Destino da operação | `idDest` coerente com as UFs do emitente e do destinatário | `ID_DEST` |
| CST / CSOSN | Código do ICMS existe (regime normal ou Simples Nacional) | `CST_INVALIDO`, `CSOSN_INVALIDO` |
| Cálculo do ICMS | `vICMS = vBC × pICMS / 100` em cada item, com tolerância de 1 centavo | `ICMS_CALCULO` |
| IPI | CST existe e está no grupo certo (`IPITrib`: 00, 49, 50, 99 · `IPINT`: 01 a 05, 51 a 55); CST de entrada × saída; `cEnq` com 3 dígitos; cálculo por alíquota (`vBC × pIPI`) ou por unidade (`qUnid × vUnid`) | `IPI_CST_INVALIDO`, `IPI_CST_GRUPO`, `IPI_CST_TIPO`, `IPI_ENQUADRAMENTO`, `IPI_CALCULO` |
| Totais | Soma dos itens bate com `vProd`, `vICMS` e `vIPI` do grupo `ICMSTot` | `TOTAL_PRODUTOS`, `TOTAL_ICMS`, `TOTAL_IPI` |

Aceita tanto o `<NFe>` sozinho quanto o `<nfeProc>` autorizado. O leitor de XML bloqueia DTD e entidades externas (proteção contra ataque XXE).

## Como rodar

Precisa de **Java 21** ou mais novo. Não precisa instalar o Maven: o projeto traz o `mvnw`.

```bash
git clone https://github.com/Almeideca/notacerta.git
cd notacerta
./mvnw spring-boot:run        # no Windows: mvnw.cmd spring-boot:run
```

Ou com Docker:

```bash
docker build -t notacerta .
docker run -p 8080:8080 notacerta
```

Depois abra **http://localhost:8080/swagger-ui.html** para testar no navegador: o exemplo com erros já vem preenchido.

### Endpoints

| Método | Caminho | Corpo |
|---|---|---|
| `POST` | `/api/v1/nfe/validar` | conteúdo do XML (`application/xml`) |
| `POST` | `/api/v1/nfe/validar/arquivo` | upload `multipart/form-data` no campo `arquivo` |

## Como funciona

```mermaid
flowchart LR
    A[XML da NF-e] --> B[LeitorNfe]
    B --> C[NotaFiscal]
    C --> D{Validador}
    D --> R1[ChaveAcessoRegra]
    D --> R2[DocumentoRegra]
    D --> R3[CfopRegra]
    D --> R4[CstRegra]
    D --> R5[IcmsRegra]
    D --> R6[IpiRegra]
    D --> R7[TotaisRegra]
    R1 & R2 & R3 & R4 & R5 & R6 & R7 --> E[ResultadoValidacao em JSON]
```

Cada regra é uma classe que implementa a interface `Regra`. Para criar uma nova regra, basta implementar a interface e anotar com `@Component`: o `Validador` encontra a regra sozinho, sem mexer no resto do código.

```
src/main/java/io/github/almeideca/notacerta
├── api/        endpoints, tratamento de erros, Swagger
├── dominio/    NotaFiscal, Problema, ResultadoValidacao (records)
├── leitura/    LeitorNfe: XML para objetos
└── regras/     uma classe por regra fiscal + Validador
```

## Testes

```bash
./mvnw test
```

São 49 testes: cada regra com casos certos e errados, o leitor de XML (incluindo `nfeProc`, Simples Nacional e ataque XXE) e a API de ponta a ponta. O GitHub Actions roda os testes e monta a imagem Docker a cada push.

## Próximos passos

- [x] IPI (tributado, não tributado, alíquota e valor por unidade)
- [ ] PIS e COFINS
- [ ] ICMS-ST e DIFAL
- [ ] Validação contra o schema XSD oficial
- [ ] Publicar na AWS
- [ ] Tela web para arrastar o XML e ver o resultado

## Autor

Feito por **Gustavo Lourenço**, desenvolvedor de ERP.
[LinkedIn](https://www.linkedin.com/in/gustavo-almeida-421711200) · [GitHub](https://github.com/Almeideca)
