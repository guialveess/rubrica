# Rubrica

Microsserviço de assinatura digital de contratos: recebe o conteúdo de um documento, calcula o hash SHA-256, assina esse hash com um par de chaves RSA-2048 e gera o PDF final com o bloco de assinaturas, o certificado digital e um QR Code de verificação.

Construído para o **ContratAI** (projeto de gestão de contratos em Salesforce), mas é um serviço independente — qualquer sistema pode chamá-lo via REST.

## O que ele resolve

Hoje, no ContratAI, um contrato "assinado" era só um campo de status no Salesforce. O Rubrica torna isso real: gera um PDF com assinatura criptográfica de verdade (não só um registro de banco de dados dizendo "assinado = true"), com um hash verificável e um certificado que qualquer pessoa pode conferir, mesmo sem acesso ao sistema.

## Fluxo

```
Salesforce (ou qualquer cliente)
        │
        │ POST /api/solicitacoes  (conteúdo do contrato + partes)
        ▼
  Rubrica calcula o hash SHA-256 do documento
        │
        │ POST /api/solicitacoes/{id}/confirmar
        ▼
  Rubrica assina o hash com a chave privada RSA-2048
  e gera o certificado digital (hash, assinatura, ID da transação)
        │
        │ GET /api/solicitacoes/{id}/pdf
        ▼
  PDF final: contrato + bloco de assinaturas + certificado + QR Code
        │
        └── QR Code aponta para GET /api/verificacoes/{id}
            (qualquer um confere se o documento continua íntegro)
```

## Arquitetura

Clean Architecture, em três camadas independentes:

```
src/main/java/com/contratai/assinatura/
├── domain/                    # regras de negócio puras, sem nenhuma dependência de framework
│   ├── model/                 # SolicitacaoAssinatura, ParteContrato, CertificadoDigital, StatusAssinatura
│   ├── repository/            # porta (interface) de persistência
│   ├── service/                # HashService (SHA-256)
│   └── exception/
│
├── application/                # casos de uso - orquestram o domínio
│   ├── usecase/                # CriarSolicitacao, ConfirmarAssinatura, GerarPdf, VerificarIntegridade, ObterChavePublica
│   ├── port/                   # interfaces que a infraestrutura implementa (AssinadorDigital, GeradorDeDocumento, GeradorDeQrCode)
│   └── dto/                    # objetos de entrada/saída dos casos de uso
│
└── infrastructure/              # tudo que é detalhe de implementação, plugável
    ├── web/                     # controllers REST + tratamento global de erros
    ├── crypto/                  # RsaAssinadorDigital (RSA-2048 + SHA-256)
    ├── pdf/                     # OpenHtmlGeradorDeDocumento (Thymeleaf + openhtmltopdf)
    ├── qrcode/                  # ZxingGeradorDeQrCode
    ├── persistence/             # JPA + H2
    └── config/                  # OpenApiConfig
```

A regra de dependência é sempre pra dentro: `infrastructure` conhece `application`, que conhece `domain` — nunca o contrário. Trocar o banco de dados, o gerador de PDF ou o esquema de assinatura não exige tocar em nenhuma regra de negócio.

## Stack

- **Java 21** + **Spring Boot 3.3**
- **Spring Data JPA** + **H2** (arquivo local)
- **Thymeleaf** + **openhtmltopdf** — gera o PDF a partir de HTML, em Java puro, sem precisar de navegador instalado no servidor
- **jsoup** — faz o parsing tolerante do HTML recebido (o conteúdo do contrato não precisa ser XML estrito)
- **ZXing** — gera o QR Code de verificação (escaneável de verdade, nenhuma API externa envolvida)
- **springdoc-openapi** + **Scalar** — documentação interativa da API em `/docs`

![Documentação interativa da API em /docs, gerada pelo Scalar](docs/assets/docs-scalar.png)

## Rodando localmente

```bash
./mvnw spring-boot:run
```

O serviço sobe em `http://localhost:8080`. Documentação interativa em `http://localhost:8080/docs`.

### Testando o fluxo completo

```bash
# 1. cria a solicitacao
curl -X POST http://localhost:8080/api/solicitacoes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroContrato": "CONT-0005/2026",
    "conteudoHtml": "<h1>Contrato de Teste</h1><p>Conteúdo do contrato...</p>",
    "contratante": { "nome": "Marina Albuquerque", "cargo": "Diretora de Operações", "empresa": "TechNova Soluções Ltda", "email": "marina@technova.com" },
    "contratada": { "nome": "Rafael Monteiro", "cargo": "Sócio-Administrador", "empresa": "Atlas Serviços Integrados Ltda", "email": "rafael@atlas.com" }
  }'

# 2. confirma a assinatura (troque {id} pelo id retornado acima)
curl -X POST http://localhost:8080/api/solicitacoes/{id}/confirmar

# 3. baixa o PDF assinado
curl http://localhost:8080/api/solicitacoes/{id}/pdf -o contrato-assinado.pdf

# 4. verifica a integridade
curl http://localhost:8080/api/verificacoes/{id}
```

## Testes

```bash
./mvnw test
```

Um teste de integração (`FluxoCompletoDeAssinaturaTest`) sobe o contexto Spring completo e percorre o fluxo inteiro — criar, confirmar, baixar o PDF e verificar — validando que RSA, JPA, Thymeleaf e openhtmltopdf funcionam juntos de verdade, não só que o código compila.

## Deploy no Render

O Render não tem um runtime nativo de Java — por isso o serviço roda via **Docker** (`Dockerfile` na raiz, build multi-stage: compila com Maven numa imagem, roda só o `.jar` numa imagem JRE enxuta).

O repositório já tem um `render.yaml` (Blueprint) configurado com `runtime: docker`. No dashboard do Render:

1. **New → Blueprint**, aponte para este repositório.
2. O Render detecta o `render.yaml` e o `Dockerfile` sozinho — não precisa configurar build/start command manualmente.
3. Configure as variáveis de ambiente (veja a seção abaixo) antes do primeiro deploy.

Testado localmente antes do deploy: `docker build -t rubrica . && docker run -p 8080:8080 rubrica` — sobe, gera e assina PDF corretamente dentro do container.

### Variáveis de ambiente importantes

| Variável | Para que serve |
|---|---|
| `URL_BASE_VERIFICACAO` | URL pública do serviço, usada para montar o link que entra no QR Code (ex.: `https://rubrica.contratai.app/api/verificacoes`) |
| `ASSINATURA_CHAVE_PRIVADA_BASE64` | Chave privada RSA, em Base64 — veja abaixo como gerar |
| `ASSINATURA_CHAVE_PUBLICA_BASE64` | Chave pública RSA correspondente |

**Por que configurar as chaves manualmente em produção:** por padrão, o Rubrica gera um par de chaves RSA na primeira subida e salva em `./data/chaves/`. Isso funciona localmente, mas no plano free do Render o disco é efêmero — a cada novo deploy ou reinício, o serviço geraria uma chave **nova**, invalidando a verificação de todos os contratos assinados anteriormente. Por isso, gere as chaves **uma vez** e fixe-as como variáveis de ambiente:

```bash
# roda local uma vez só pra gerar o par de chaves em ./data/chaves/
./mvnw spring-boot:run
# (Ctrl+C assim que ele terminar de subir)

base64 -i data/chaves/chave-privada.der | tr -d '\n'
base64 -i data/chaves/chave-publica.der | tr -d '\n'
```

Cole cada saída na variável de ambiente correspondente no Render. Com essas duas variáveis definidas, o serviço **não grava nada em disco** para as chaves — elas ficam só na configuração do ambiente, que sobrevive a redeploys.

## Expondo publicamente sem abrir portas (Cloudflare Tunnel)

Pra não expor diretamente onde o Render hospeda o serviço, e ter uma URL com domínio próprio, use o [Cloudflare Tunnel](https://developers.cloudflare.com/cloudflare-one/connections/connect-networks/) na frente — grátis, sem precisar de nenhum plano pago da Cloudflare.

## O que falta (próximos passos)

- Callback automático pro Salesforce quando uma assinatura é confirmada (hoje o Salesforce precisa consultar `GET /api/solicitacoes/{id}` para saber o status)
- Suporte a assinatura sequencial multi-parte (hoje `confirmar` assina pelas duas partes de uma vez, como simplificação do MVP)
- Guardar o PDF final em um storage durável (ex.: Cloudflare R2 ou S3) em vez de regenerá-lo a cada download
- Métricas e observabilidade (hoje só tem logging padrão do Spring Boot)
