# Revisão externa do patch CD-003 · v2

Atue como tech lead independente e responda em pt-BR. Confira se o patch sobre d6c33be resolve os dois achados médios e os ajustes de higiene sem ampliar o escopo. Avalie o código e se os testes realmente distinguem o comportamento anterior do corrigido.

## Decisões fechadas

Preservar a ordem física dos locks por UUID e retornar 401 para ator revogado antes de revelar ausência do alvo. Para sessão autorizada na rota, validar o formato do comando e de toda a query antes dos locks e das consultas de existência. Atribuir UUID de categoria inválido ao campo categoryId. Validar nome e senha antes da política de atribuição, aplicar BCrypt somente depois da permissão. Manter scripts de partida e testes, migrations e isolamento transacional intactos.

No editor, exigir nome acessível por instância e campos bloqueados durante envio ou recarga obrigatória. Na saída, rejeitar corpo assim que chegar o primeiro byte, sem consumir o restante nem encerrar a sessão.

## Questões abertas e resposta

A corrida demonstra a espera real do gestor? As validações preservam a precedência para entradas válidas e a independência da ordem dos parâmetros? A confirmação do editor mantém os campos necessários ao envio? O teste do logout detecta leitura excessiva? Confira também revogação por e-mail, troca de função, revisões de produto e variação e filtros do BFF.

Ordene os achados por gravidade. Para cada um cite arquivo, trecho, evidência reproduzível, impacto, recomendação mínima e teste de regressão. Separe defeitos comprovados de riscos e conclua com parecer de aprovação, aprovação com ressalvas ou bloqueio.

---

## Material do patch · 28/12/2026

Os 13 arquivos alterados incluem o README com a verificação local. Os hashes SHA-256 identificam os bytes locais originais. A CI remota aprovada corresponde à base d6c33be.

## README.md

SHA-256 dfb909dc8a6d61a508638f7ccaf1c29eb758e4dc9aa6f1f16719a8e1143cab0a

~~~~~~
# Comanda Digital

O [CD-003](docs/slices/CD-003.md) permite configurar uma loja e administrar equipe, mesas e cardápio simples. Preserva a administração global de unidades do [CD-002](docs/slices/CD-002.md) e a autenticação do [CD-001](docs/slices/CD-001.md). A aplicação local usa Docker Desktop com Compose v2, PowerShell e Node.js 24 com npm. As portas 3100 e 8180 devem estar livres. PostgreSQL 17 fica na rede interna do Compose.

## Primeiro acesso

Na raiz, copie o modelo uma vez e preencha o arquivo local antes da partida.

```powershell
Copy-Item .env.example .env
notepad .env
.\iniciar.ps1
```

Use valores independentes e aleatórios para `DB_PASSWORD` e `JWT_SECRET`. Para gerar cada um, execute `node -p "require('node:crypto').randomBytes(32).toString('hex')"` em um terminal privado. Preencha `ADMIN_EMAIL` e `ADMIN_PASSWORD` no primeiro início. Use senha temporária com pelo menos oito caracteres e no máximo 72 bytes UTF-8. No .env, use aspas simples para preservar caracteres como $ e #. Não compartilhe o arquivo nem a saída de docker compose config.

Acesse [Entrar](http://localhost:3100/login) usando exatamente localhost para a origem coincidir. Troque a senha, faça novo login e confira o perfil. A saída encerra todas as sessões da conta. Se a API estiver fora do ar, o BFF apaga o cookie e avisa que a revogação não foi confirmada.

Depois da troca obrigatória, o ADMIN entra em `/admin`. Em **Gerenciar unidades**, cadastre a unidade com fuso regional e o primeiro proprietário. Entregue a senha temporária ao titular fora do sistema. Não há envio automático. Desativar a unidade invalida todas as sessões da equipe. Reativar exige novo login e preserva contas individualmente inativas.

O proprietário troca a senha e entra novamente em `/gestao`. Em **Configurações da loja**, ajuste preferências e horário de corte. Em **Equipe**, cadastre a gerência e a equipe operacional. O gerente pode consultar configurações e administrar apenas garçons, operadores de caixa e cozinha. Os dois perfis podem cadastrar mesas e criar uma categoria ativa antes de incluir um produto em **Cardápio**. Use preço em reais, por exemplo 12,50. Os perfis operacionais entram em `/inicio`. Atendimento e recebimento ficam para outras etapas.

O Flyway aplica as migrations até a V3 na partida. Em bases V1 o nome cadastral é preservado, o de exibição recebe o nome sem espaços nas pontas e o slug recebe `unit-<uuid>`. O fuso inicial é `America/Sao_Paulo`. Os horários de criação e edição refletem a migração, pois os originais são desconhecidos. Confira os fusos antes da operação. A V3 inicia a revisão de cadastro das contas em zero e preserva os dados da V2, inclusive a versão de autenticação. Não há criação retroativa de proprietários ou eventos.

Depois do provisionamento, remova os valores ADMIN do arquivo e recrie o serviço pelo script. O ADMIN existente é preservado. A mudança de DB_PASSWORD no arquivo não altera a senha de um volume existente. A rotação de JWT_SECRET invalida tokens anteriores.

```powershell
.\iniciar.ps1 -SomenteBackend
Invoke-WebRequest http://localhost:8180/health
docker compose down
```

Para encerrar o Next.js use Ctrl+C. O comando down acima mantém os dados. O script completo executa `npm ci` quando falta `node_modules`. Para atualizar dependências após mudanças no lockfile ou recuperar uma instalação incompleta, use `.\iniciar.ps1 -Reinstalar`. O script define API_URL e APP_ORIGIN durante a execução do Next e restaura os valores anteriores ao sair. Para rodar o frontend em separado, copie o modelo do frontend para .env.local no mesmo diretório. Em produção configure as duas URLs no servidor e use HTTPS. O cookie Secure é obrigatório nesse modo.

## Verificação

Use JDK 21 em JAVA_HOME e Docker em execução. Use PowerShell 7 na raiz para a jornada isolada. O teste de produção escolhe portas livres para a API e o Next.js. O modo de desenvolvimento ainda requer a porta 3100.

```powershell
Set-Location comanda-digital-backend
.\mvnw.cmd clean verify
Set-Location ..\comanda-digital-frontend
npm ci
npm run lint
npm run typecheck
npm test
npm run build
npx playwright install chromium --only-shell
Set-Location ..
.\testar-e2e.ps1
```

O teste cria um projeto Compose com nome aleatório, reinicia a API, valida uma conta única, executa a jornada contra o Next de produção e remove o volume exclusivo do teste. O workflow em .github/workflows/ci.yml executa as mesmas etapas sem deploy.

Para validar também a partida completa no Windows, execute `.\testar-e2e.ps1 -Desenvolvimento` na raiz com as portas livres e o Chromium do Playwright instalado. Esse modo chama `iniciar.ps1` sem parâmetros e testa o Next em desenvolvimento. Consulte `dev-e2e.log` e `dev-e2e-error.log` se a inicialização falhar. A jornada confere o atributo Secure em produção e sua ausência no HTTP local de desenvolvimento.

| Aceite CD-001 | Evidência reproduzível |
| --- | --- |
| 01–02 | iniciar.ps1, testar-e2e.ps1 e SessionTest. Sem .env nem variáveis externas, a partida deve falhar antes de criar serviços |
| 03, 05, 06 | session.spec.ts em 360 px e SessionTest.lifecycle |
| 04, 07 | SessionTest.lifecycle e isolation, com PostgreSQL real e rota de teste negada |
| 08 | bff.test.ts, incluindo saída sem confirmação |
| 09 | form.test.tsx, PasswordsTest e session.spec.ts |
| 10 | Workflow em push e pull request |

### Cobertura do CD-002

| Aceite | Evidência reproduzível |
| --- | --- |
| 01–03 | AdministrationTest, ApiFixture e SessionTest cobrem Flyway, constraints, identidade, isolamento e recurso restrito aos testes |
| 04–05 | AdministrationTest e session.spec.ts verificam RBAC, troca obrigatória, desativação e revogação permanente |
| 06–09 | AdministrationTest, ErrorsTest, TransitionTest e PasswordsTest verificam corridas, validação, rollback e sigilo |
| 10–11 | bff.test.ts, access.test.ts, editor.test.ts, form.test.tsx e session.spec.ts verificam contratos, navegação e formulários em Chromium a 360 e 1280 px |
| 12 | AdministrationTest.plansAndIsolationOfLocks emite contagens e EXPLAIN ANALYZE. O workflow CD-002 executa a sequência completa |

### Cobertura do CD-003

| Aceite | Evidência reproduzível |
| --- | --- |
| 01 | AdministrationTest.migrationAndConstraints compara dados em V2 e V3. StoreTest verifica constraints e rollback da criação com preço |
| 02–05 | StoreTest cobre os 22 pares, isolamento A↔B, preferências, política de equipe e revogação. PasswordsTest e StorePolicyTest cobrem limites e papéis |
| 06–09 | StoreTest verifica ciclo dos cadastros, 17 ações, concorrência observada por pg_blocking_pids, falhas da auditoria e disputa com comandos de sessão e ADMIN |
| 10–11 | store.test.ts, management.test.tsx, access.test.ts, bff.test.ts e session.spec.ts com store.ts cobrem BFF, proxy, conversão, formulários e jornada com seis perfis nas cinco páginas, em 360 e 1280 px |
| 12 | StoreTest.plansAndProgress usa pg_stat_statements e EXPLAIN ANALYZE. O workflow CD-003 roda em push e pull request |

### Medição local em 28/12/2026

**79 testes executados e 79 aprovados** com JDK 21, Node.js 24, Docker Desktop e Chromium. Contagem por caso de teste, sem contar novamente as iterações por papel, rota ou largura.

| Etapa | Resultado |
| --- | --- |
| `mvnw clean verify` | 37/37 em 8 classes, 0 falhas, 0 erros e 0 ignorados |
| `npm run lint` e `npm run typecheck` | Ambos com saída 0 |
| `npm test` | 41/41 em 6 arquivos Vitest |
| `npm run build` | Saída 0, 6/6 páginas estáticas geradas e cinco rotas de gestão dinâmicas |
| `.\testar-e2e.ps1` | 1/1 em 37,9 s, incluindo status HTTP 403 nas cinco páginas e limpeza do ambiente isolado |

A [CI remota](https://github.com/kaiqueGeraldo/comanda-digital/actions/runs/52326611419) aprovou a base `d6c33be`. Os resultados acima são do patch local, com seis novos testes Java e dois do Vitest.

O PostgreSQL 17.11 registrou **3 consultas** por requisição com páginas de 1 e 100 itens nas quatro coleções. A amostra usou 102 contas, 100 mesas, 101 categorias e 10.000 produtos com uma variação cada. As consultas correspondem à sessão, contagem e página. Filtrar produtos por categoria acrescenta uma validação de escopo.

| Consulta de produtos | Plano observado | Tempo de execução |
| --- | --- | ---: |
| Primeiros 100 | Index Scan em product_page e joins indexados | 0,563 ms |
| 100 após OFFSET 9.900 | Hash joins e ordenação de 10.000 linhas | 34,174 ms |
| Contagem | Hash joins e agregação | 10,048 ms |

A primeira página aproveita o índice em unidade, nome e ID. Contagem exata pode custar O(N) e a ordenação da página profunda O(N log N). Os índices de ordenação aumentam o custo de escrita. Reavaliar paginação por cursor se o uso de páginas profundas crescer.

Nas cinco disputas por revisão, a fila com dois comandos ficou observável após 29 a 52 ms e os dois terminaram entre 21 e 34 ms depois da liberação. Em outra prova, uma edição independente em A e um cadastro em B terminaram em 55 ms no total enquanto uma mesa de A permanecia bloqueada. São amostras locais com bloqueio deliberado, sem garantia de latência em produção.

## Decisões de implementação

O JWT dura **12 horas** por padrão, sem renovação, para cobrir turnos de pizzaria que atravessam a meia-noite. A duração conta a partir do login. Configure `JWT_TTL_HOURS` com um inteiro positivo para novos tokens. Uma validade maior prolonga a exposição de uma sessão esquecida até a revogação ou expiração. `JWT_SECRET` exige pelo menos 32 bytes UTF-8 sem espaços nas pontas.

A consulta por chave primária traz a unidade no mesmo acesso. A busca de login usa e-mail normalizado único. Ambos os caminhos usam índices B-tree, com custo de busca O(log n) e quantidade constante de consultas. O hash BCrypt de custo 11 roda antes da escrita. Tanto a troca quanto a saída exigem conta ativa, versão atual e unidade ativa quando aplicável. A saída altera somente a versão. O PostgreSQL aceita uma única escrita por versão e a sessão perdedora recebe 401. A versão por conta simplifica a revogação e impede sair de um único dispositivo de forma independente.

A escrita administrativa usa JDBC e TransactionTemplate para controlar o lock por unidade, retornar a linha atualizada e traduzir somente as duas violações únicas conhecidas após rollback. A autenticação continua via JPA com Hibernate em validate. O cadastro é atômico com configurações, proprietário e auditoria. Edições e mudanças de situação usam version e 409. Em timeout recarregue a lista antes de decidir se deve repetir. A desativação incrementa auth_version em lote, com custo proporcional às contas atingidas e locks até o commit.

O BFF limita comandos JSON a 16 KiB, valida campos e encaminha o texto original ao Jackson. A loja usa revisão da raiz, com revisão interna da variação para mudanças de preço. O cadastro de produto e preço é atômico pela API. A ausência de FK inversa permite produto sem preço via escrita SQL direta. A conta inicial depende de uma única réplica. Antes de mudar esse modelo, rever a concorrência do provisionamento.

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/Categories.java

SHA-256 af1c5cd7eab1bd67dc13bae502f6810702eacede9bb8795c27f81d3caa684f55

~~~~~~
package br.com.comanda.catalog;

import br.com.comanda.tenant.*;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/categories")
class Categories extends StoreCollection<Categories.Create,Categories.Update> {
    record Create(@NotNull String name) {}
    record Update(@NotNull String name, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Categories(StoreCommands commands) {
        super(commands,"category","r.name,r.created_at as \"createdAt\",r.updated_at as \"updatedAt\"",
                "","name","CATEGORY","name","active","version");
    }

    protected void validateCreate(Create input) { text(input.name,"name",150); }
    protected void validateUpdate(Update input) { text(input.name,"name",150); }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        commands.jdbc().update("insert into category (tenant_id,id,name) values (?,?,?)",
                tenant,id,input.name);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        commands.jdbc().update("""
                update category set name=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.name,tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/Products.java

SHA-256 193566680ea7e8d1e578cd2e4ba83b64b8c81a089ab32ca061517605b195c45c

~~~~~~
package br.com.comanda.catalog;

import br.com.comanda.tenant.*;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/products")
class Products extends StoreCollection<Products.Create,Products.Update> {
    record Create(@NotNull String categoryId, @NotNull String name, @NotNull @Pattern(regexp="BAR|KITCHEN") String destination,
                  @NotNull String price) {}
    record Update(@NotNull String categoryId, @NotNull String name, @NotNull @Pattern(regexp="BAR|KITCHEN") String destination,
                  @NotNull String price, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Products(StoreCommands commands) {
        super(commands,"product","""
                r.name,r.type,r.destination,r.created_at as "createdAt",r.updated_at as "updatedAt",
                c.id as "categoryId",c.name as "categoryName",c.active as "categoryActive",
                v.price::text as price,(r.active and c.active) as available
                ""","""
                join category c on (c.tenant_id,c.id)=(r.tenant_id,r.category_id)
                join product_variant v on (v.tenant_id,v.product_id)=(r.tenant_id,r.id)
                ""","name","PRODUCT","categoryId","name","type","destination","price","active","version");
    }

    protected void validateCategory(UUID tenant, UUID category) {
        if (commands.jdbc().queryForList("select id from category where tenant_id=? and id=?",
                UUID.class,tenant,category).isEmpty()) throw ApiFailure.missing();
    }

    private Map<String,Object> lock(UUID tenant, UUID category) {
        return commands.jdbc().queryForList("select name,active from category where tenant_id=? and id=? for share",
                tenant,category).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    private void requireActive(Object active) {
        if (!Boolean.TRUE.equals(active))
            throw new ApiFailure(409,"CATEGORY_INACTIVE","Escolha uma categoria ativa.");
    }

    private static void validate(String name, String price, String categoryId) {
        text(name,"name",150);
        decimal(price,false);
        uuid(categoryId,"categoryId");
    }

    protected void validateCreate(Create input) { validate(input.name,input.price,input.categoryId); }
    protected void validateUpdate(Update input) { validate(input.name,input.price,input.categoryId); }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        UUID category=UUID.fromString(input.categoryId);
        requireActive(lock(tenant,category).get("active"));
        commands.jdbc().update("""
                insert into product (tenant_id,id,category_id,name,type,destination) values (?,?,?,?,'SIMPLE',?)
                """,tenant,id,category,input.name,input.destination);
        commands.jdbc().update("insert into product_variant (tenant_id,id,product_id,price) values (?,?,?,?)",
                tenant,UUID.randomUUID(),id,new BigDecimal(input.price));
    }

    protected void references(UUID tenant, Update input, Map<String,Object> row, Boolean active) {
        UUID category=input==null ? (UUID)row.get("categoryId") : UUID.fromString(input.categoryId);
        var target=lock(tenant,category);
        if (category.equals(row.get("categoryId"))) {
            row.put("categoryName",target.get("name"));
            row.put("categoryActive",target.get("active"));
            row.put("available",(boolean)row.get("active") && (boolean)target.get("active"));
        } else {
            StoreCommands.check((long)row.get("version"),input.version);
            requireActive(target.get("active"));
        }
    }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        if (active) requireActive(current.get("categoryActive"));
        super.transition(tenant,id,active,current);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name")) && input.price.equals(row.get("price"))
                && input.destination.equals(row.get("destination")) && input.categoryId.equalsIgnoreCase(row.get("categoryId").toString());
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> row) {
        commands.jdbc().update("""
                update product set name=?,category_id=?,destination=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.name,UUID.fromString(input.categoryId),input.destination,tenant,id);
        if (!input.price.equals(row.get("price")))
            commands.jdbc().update("""
                    update product_variant set price=?,version=version+1,updated_at=clock_timestamp()
                    where tenant_id=? and product_id=?
                    """,new BigDecimal(input.price),tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/TeamAccounts.java

SHA-256 72e41adcdfa87a2206ccf155338739006ca3aa5d1ddcf6bad8dd8fee7cc50559

~~~~~~
package br.com.comanda.identity;

import br.com.comanda.shared.ApiFailure;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public record TeamAccounts(JdbcTemplate jdbc, PasswordEncoder encoder) {
    public static String normalize(String email) { return Passwords.normalize(email); }

    public static void validatePassword(String value) {
        if (!Passwords.valid(value)) throw ApiFailure.invalid("temporaryPassword");
    }

    public String hash(String value) {
        return encoder.encode(value);
    }

    public void lock(Account actor, UUID target) {
        // Ordem de bytes do PostgreSQL, não a comparação de longs com sinal de UUID.
        boolean first = target != null && target.toString().compareTo(actor.id.toString()) < 0;
        boolean found = !first || lockTarget(actor.tenantId(),target);
        if (jdbc.queryForList("""
                select id from user_account where tenant_id=? and id=? and active and not must_change_password
                and role=? and auth_version=? for share
                """, UUID.class, actor.tenantId(),actor.id,actor.role,actor.authVersion).isEmpty())
            throw ApiFailure.revoked();
        if (!first && target != null && !target.equals(actor.id)) found = lockTarget(actor.tenantId(),target);
        if (!found) throw ApiFailure.missing();
    }

    private boolean lockTarget(UUID tenant, UUID id) {
        return !jdbc.queryForList("select id from user_account where tenant_id=? and id=? for update",
                UUID.class,tenant,id).isEmpty();
    }

    public void create(UUID tenant, UUID id, String name, String email, String role, String hash) {
        jdbc.update("""
                insert into user_account (tenant_id,id,name,email,role,password_hash,active,must_change_password)
                values (?,?,?,?,?,?,true,true)
                """,tenant,id,name,email,role,hash);
    }

    public void edit(UUID tenant, UUID id, String name, String email, String role) {
        jdbc.update("""
                update user_account set name=?, email=?, role=?, version=version+1,
                auth_version=auth_version+case when email<>? or role<>? then 1 else 0 end
                where tenant_id=? and id=?
                """,name,email,role,email,role,tenant,id);
    }

    public void status(UUID tenant, UUID id, boolean active) {
        jdbc.update("""
                update user_account set active=?, version=version+1, auth_version=auth_version+?
                where tenant_id=? and id=?
                """,active,active?0:1,tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Tables.java

SHA-256 cd769bafb0d676bbb2759f9eb8db65fce8e9728033acee207a9b9464e8b41ee1

~~~~~~
package br.com.comanda.ordering;

import br.com.comanda.tenant.*;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/tables")
class Tables extends StoreCollection<Tables.Create,Tables.Update> {
    record Create(@NotNull String label, @NotNull @Positive Integer capacity) {}
    record Update(@NotNull String label, @NotNull @Positive Integer capacity, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Tables(StoreCommands commands) {
        super(commands,"dining_table","r.label,r.capacity,r.created_at as \"createdAt\",r.updated_at as \"updatedAt\"",
                "","label","TABLE","label","capacity","active","version");
    }

    protected void validateCreate(Create input) { text(input.label,"label",50); }
    protected void validateUpdate(Update input) { text(input.label,"label",50); }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        commands.jdbc().update("insert into dining_table (tenant_id,id,label,capacity) values (?,?,?,?)",
                tenant,id,input.label,input.capacity);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.label.equals(row.get("label")) && input.capacity.equals(row.get("capacity"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        commands.jdbc().update("""
                update dining_table set label=?,capacity=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.label,input.capacity,tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCollection.java

SHA-256 e59b79a0b3a9a41394236192c8a06d064da294c2c28f06eb3f38ad4adb537d17

~~~~~~
package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

// Cada módulo fornece apenas SQL constante e as regras de alteração da sua raiz.
public abstract class StoreCollection<C,E extends StoreCollection.Edit> {
    public interface Edit { Long version(); }
    public record Status(@NotNull Boolean active, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) {}
    public record Page(List<Map<String,Object>> items, int page, int size, long totalElements) {}

    protected final StoreCommands commands;
    private final String table, projection, joins, order, action;
    private final String[] fields;

    protected StoreCollection(StoreCommands commands, String table, String projection, String joins,
                              String order, String action, String... fields) {
        this.commands=commands;
        this.table=table;
        this.projection="select r.id,r.active,r.version," + projection;
        this.joins=" from " + table + " r " + joins + " where r.tenant_id=?";
        this.order=order;
        this.action=action;
        this.fields=fields;
    }

    protected abstract void validateCreate(C input);
    protected abstract void validateUpdate(E input);
    protected abstract void insert(UUID tenant, UUID id, C input, String hash);
    protected abstract void update(UUID tenant, UUID id, E input, Map<String,Object> current);
    protected abstract boolean unchanged(E input, Map<String,Object> current);
    protected String prepare(Account actor, C input) { return null; }
    protected String scope(Account actor) { return ""; }
    protected void visible(Account actor, Map<String,Object> row) {}
    protected void authorize(Account actor, Map<String,Object> row, E input) {}
    protected void references(UUID tenant, E input, Map<String,Object> row, Boolean active) {}
    protected void validateCategory(UUID tenant, UUID category) { throw ApiFailure.invalid("categoryId"); }
    protected UUID accountTarget(UUID id) { return null; }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        commands.jdbc().update("update "+table+" set active=?,version=version+1,updated_at=clock_timestamp() where tenant_id=? and id=?",
                active,tenant,id);
    }

    private static int number(String value, int min, int max) {
        if (!value.matches("[0-9]{1,8}")) throw ApiFailure.invalid("query");
        int result=Integer.parseInt(value);
        if (result<min || result>max) throw ApiFailure.invalid("query");
        return result;
    }

    private List<Map<String,Object>> rows(String sql, Object... args) {
        var rows=commands.jdbc().queryForList(projection+sql,args);
        rows.forEach(row -> row.replaceAll((key,value) -> value instanceof Timestamp t ? t.toInstant() : value));
        return rows;
    }

    private Map<String,Object> read(UUID tenant, UUID id) {
        return rows(joins+" and r.id=?",tenant,id).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    @GetMapping
    public Page list(@AuthenticationPrincipal Account actor, @RequestParam MultiValueMap<String,String> query) {
        var args=new ArrayList<Object>();
        args.add(actor.tenantId());
        String sql=joins+scope(actor);
        int page=0, size=20;
        UUID category=null;
        for (var entry: query.entrySet()) {
            String value=entry.getValue().getFirst();
            if (entry.getValue().size()!=1 || value==null) throw ApiFailure.invalid("query");
            switch (entry.getKey()) {
                case "page" -> page=number(value,0,21474836);
                case "size" -> size=number(value,1,100);
                case "active" -> {
                    if (!value.matches("true|false")) throw ApiFailure.invalid("active");
                    sql+=" and r.active=?";
                    args.add(Boolean.valueOf(value));
                }
                case "categoryId" -> category=uuid(value,"categoryId");
                default -> throw ApiFailure.invalid("query");
            }
        }
        if (category!=null) {
            validateCategory(actor.tenantId(),category);
            sql+=" and r.category_id=?";
            args.add(category);
        }
        long total=commands.jdbc().queryForObject("select count(*)"+sql,Long.class,args.toArray());
        args.add(size);
        args.add(page*size);
        return new Page(rows(sql+" order by r."+order+",r.id limit ? offset ?",args.toArray()),page,size,total);
    }

    @GetMapping("/{id}")
    public Object detail(@AuthenticationPrincipal Account actor, @PathVariable String id, @RequestParam Map<String,String> query) {
        noQuery(query);
        var row=read(actor.tenantId(),uuid(id));
        visible(actor,row);
        return row;
    }

    @PostMapping(consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public Object create(@AuthenticationPrincipal Account actor, @RequestBody @Valid C input, @RequestParam Map<String,String> query) {
        noQuery(query);
        validateCreate(input);
        String hash=prepare(actor,input);
        return commands.write(actor,null,() -> {
            UUID id=UUID.randomUUID();
            insert(actor.tenantId(),id,input,hash);
            return result(actor,id,"CREATED",Map.of());
        });
    }

    @PutMapping(value="/{id}",consumes="application/json")
    public Object edit(@AuthenticationPrincipal Account actor, @PathVariable String id, @RequestBody @Valid E input,
                       @RequestParam Map<String,String> query) {
        noQuery(query);
        validateUpdate(input);
        return change(actor,uuid(id),input.version(),input,null);
    }

    @PatchMapping(value="/{id}/status",consumes="application/json")
    public Object status(@AuthenticationPrincipal Account actor, @PathVariable String id, @RequestBody @Valid Status input,
                         @RequestParam Map<String,String> query) {
        noQuery(query);
        return change(actor,uuid(id),input.version(),null,input.active());
    }

    private Object change(Account actor, UUID id, long version, E input, Boolean active) {
        UUID tenant=actor.tenantId();
        UUID account=accountTarget(id);
        return commands.write(actor,account,() -> {
            if (account==null && commands.jdbc().queryForList("select id from "+table+" where tenant_id=? and id=? for update",
                    UUID.class,tenant,id).isEmpty()) throw ApiFailure.missing();
            var current=read(tenant,id);
            authorize(actor,current,input);
            references(tenant,input,current,active);
            StoreCommands.check((long)current.get("version"),version);
            if (active!=null) {
                if (active.equals(current.get("active")))
                    throw new ApiFailure(409,"INVALID_TRANSITION","Cadastro já está nessa situação.");
                transition(tenant,id,active,current);
                return result(actor,id,active?"ACTIVATED":"DEACTIVATED",current);
            }
            if (unchanged(input,current)) return current;
            update(tenant,id,input,current);
            return result(actor,id,"UPDATED",current);
        });
    }

    private Object result(Account actor, UUID id, String suffix, Map<String,Object> previous) {
        var row=read(actor.tenantId(),id);
        commands.event(actor,table.toUpperCase(Locale.ROOT),id,action+"_"+suffix,previous,row,fields);
        return row;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreInput.java

SHA-256 e48b7da679b20846b437c088004e0c54325e3d738916c452d81923d2016ffd44

~~~~~~
package br.com.comanda.tenant;

import br.com.comanda.shared.ApiFailure;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class StoreInput {
    private StoreInput() {}

    public static UUID uuid(String input) {
        return uuid(input,"id");
    }

    public static UUID uuid(String input, String field) {
        if (!input.matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")) throw ApiFailure.invalid(field);
        return UUID.fromString(input);
    }

    public static void noQuery(Map<String,?> query) {
        if (!query.isEmpty()) throw ApiFailure.invalid("query");
    }

    public static void text(String value, String field, int limit) {
        if (value.isEmpty() || value.codePointCount(0,value.length())>limit || !value.equals(value.strip())
                || Character.isSpaceChar(value.codePointAt(0)) || Character.isSpaceChar(value.codePointBefore(value.length()))
                || value.codePoints().anyMatch(Character::isISOControl) || !StandardCharsets.UTF_8.newEncoder().canEncode(value))
            throw ApiFailure.invalid(field);
    }

    public static BigDecimal decimal(String value, boolean fee) {
        if (value.matches("(0|[1-9][0-9]{0,11})[.][0-9]{2}")) {
            var amount = new BigDecimal(value);
            if (fee ? amount.compareTo(BigDecimal.valueOf(100))<=0 : amount.signum()>0) return amount;
        }
        throw ApiFailure.invalid(fee?"serviceFeePercentage":"price");
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Team.java

SHA-256 688ab993acb5b312e5c2ec8df2d6b979be06a497fb35291c9410be2b0c392ef4

~~~~~~
package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import br.com.comanda.identity.TeamAccounts;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/team")
class Team extends StoreCollection<Team.Create,Team.Update> {
    private final TeamAccounts accounts;
    private static final String ROLES="ADMIN|OWNER|MANAGER|WAITER|CASHIER|KITCHEN";

    record Create(@NotNull String name, @NotBlank @Email @Size(max=254) String email,
                  @NotNull @Pattern(regexp=ROLES) String role, @NotNull String temporaryPassword) {
        Create { email=TeamAccounts.normalize(email); }
        @Override public String toString() { return "Create"; }
    }
    record Update(@NotNull String name, @NotBlank @Email @Size(max=254) String email,
                  @NotNull @Pattern(regexp=ROLES) String role, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {
        Update { email=TeamAccounts.normalize(email); }
    }

    Team(StoreCommands commands, TeamAccounts accounts) {
        super(commands,"user_account","r.name,r.email,r.role","","name","TEAM_MEMBER","name","email","role","active","version");
        this.accounts=accounts;
    }

    static boolean allowed(String actor, String role) {
        return switch (role) {
            case "WAITER","KITCHEN","CASHIER" -> actor.equals("OWNER") || actor.equals("MANAGER");
            case "MANAGER" -> actor.equals("OWNER");
            default -> false;
        };
    }

    protected UUID accountTarget(UUID id) { return id; }

    protected String scope(Account actor) {
        return actor.role().equals("OWNER") ? "" : " and r.role in ('WAITER','CASHIER','KITCHEN')";
    }

    protected void visible(Account actor, Map<String,Object> row) {
        if (!actor.role().equals("OWNER") && !allowed(actor.role(),(String)row.get("role"))) throw ApiFailure.denied();
    }

    protected void authorize(Account actor, Map<String,Object> row, Update input) {
        if (actor.id().equals(row.get("id")) || !allowed(actor.role(),(String)row.get("role"))
                || input!=null && !allowed(actor.role(),input.role)) throw ApiFailure.denied();
    }

    protected void validateCreate(Create input) {
        text(input.name,"name",150);
        TeamAccounts.validatePassword(input.temporaryPassword);
    }

    protected void validateUpdate(Update input) { text(input.name,"name",150); }

    protected String prepare(Account actor, Create input) {
        if (!allowed(actor.role(),input.role)) throw ApiFailure.denied();
        return accounts.hash(input.temporaryPassword);
    }

    protected void insert(UUID tenant, UUID id, Create input, String hash) {
        accounts.create(tenant,id,input.name,input.email,input.role,hash);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name")) && input.email.equals(row.get("email")) && input.role.equals(row.get("role"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        accounts.edit(tenant,id,input.name,input.email,input.role);
    }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        accounts.status(tenant,id,active);
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/StoreTest.java

SHA-256 2bcfd7aa1756b30d719c1a9753d0b719aaf3fb3f161bb6f3feb2807a4229c7c4

~~~~~~
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpMethod;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class StoreTest extends ApiFixture {
    @Autowired Tokens tokens;
    UUID a,b,ownerId,managerId;
    String owner,manager,other;
    final String password=UUID.randomUUID().toString();
    static final String TEAM="/store/team", TABLE="/store/tables", CAT="/store/categories",
            PRODUCT="/store/products", SETTINGS="/store/settings";
    static final List<String> ROOTS=List.of(TEAM,TABLE,CAT,PRODUCT);

    UUID store() {
        UUID id=UUID.randomUUID();
        sql.update("insert into tenant(id,name,display_name,slug,active,timezone) values (?,'A','Loja',?,true,'America/Manaus')",id,id.toString());
        sql.update("insert into tenant_settings(tenant_id) values (?)",id);
        return id;
    }

    UUID account(UUID tenant,String role) {
        UUID id=UUID.randomUUID();
        sql.update("""
                insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                values (?,?, 'Ana',?, 'unused',?,true,false)
                """,id,tenant,id+"@example.test",role);
        return id;
    }

    String token(UUID id) {
        return "Bearer "+tokens.issue(accounts.findById(id).orElseThrow()).token();
    }

    @BeforeEach void setup() {
        a=store();
        b=store();
        owner=token(ownerId=account(a,"OWNER"));
        manager=token(managerId=account(a,"MANAGER"));
        other=token(account(b,"OWNER"));
    }

    JsonNode call(String method,String path,String bearer,Object body,int expected) throws Exception {
        var req=request(HttpMethod.valueOf(method),path).header("X-Tenant-Id",b);
        if (bearer!=null) req.header("Authorization",bearer);
        if (body!=null) req.contentType("application/json").content(body instanceof String s?s:json.writeValueAsString(body));
        var result=mvc.perform(req).andReturn().getResponse();
        assertEquals(expected,result.getStatus(),method+" "+path);
        String text=result.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertFalse(text.contains(password)||text.contains("passwordHash")||text.contains("authVersion"));
        return json.readTree(text);
    }

    JsonNode read(String path) throws Exception { return call("GET",path,owner,null,200); }
    String add(String path,Object data) throws Exception {
        return call("POST",path,owner,data,201).get("id").asString();
    }
    Map<String,Object> state(boolean active,int version) { return Map.of("version",version,"active",active); }
    Map<String,Object> settings(String fee,String time,int version) {
        return Map.of("serviceFeePercentage",fee,"pizzaPricingRule",version==0?"AVERAGE_PRICE":"HIGHEST_PRICE",
                "businessDayStart",time,"allowWaiterCloseOrder",version==0,"version",version);
    }
    Map<String,Object> product(String category,String price) {
        return new HashMap<>(Map.of("categoryId",category,"name","Suco","destination","BAR","price",price));
    }
    Map<String,Object> member(String email,String role) {
        return new HashMap<>(Map.of("name","Ana","role",role,"email",email,"temporaryPassword",password));
    }

    @Test void settingsAndStrictTokens() throws Exception {
        assertEquals("05:00",read(SETTINGS).get("businessDayStart").asString());
        assertEquals(read(SETTINGS),call("GET",SETTINGS,manager,null,200));
        call("PUT",SETTINGS,manager,settings("0.00","00:00",0),403);
        for (var body:List.of(settings("0.00","00:00",0),settings("100.00","23:59",1))) {
            var result=call("PUT",SETTINGS,owner,body,200);
            assertEquals(body.get("businessDayStart"),result.get("businessDayStart").asString());
            assertEquals(body.get("serviceFeePercentage"),result.get("serviceFeePercentage").asString());
        }
        for (var body:List.of(settings("100.01","05:00",2),settings("1.00","24:00",2),settings("1.00","05:00:00",2)))
            call("PUT",SETTINGS,owner,body,400);
        String valid=json.writeValueAsString(settings("1.00","05:00",2));
        for (String bad:List.of(valid+" {}",valid.replace("{","{\"version\":2,"),valid.replace("{","{\"displayName\":\"X\","),
                valid.replace(":2",":2.0"),valid.replace(":2",":-1"),valid.replace("\"1.00\"","1.00"),
                valid.replace("\"HIGHEST_PRICE\"","1"),valid.replace("false","\"false\""),valid.replace("false","null")))
            call("PUT",SETTINGS,owner,bad,400);
        call("GET",TABLE+"?page=0&page=0",owner,null,400);
        assertEquals(0,sql.queryForObject("select version from tenant where id=?",Integer.class,a));
        sql.update("update tenant set display_name='Nova' where id=?",a);
        assertEquals("Nova",read(SETTINGS).get("displayName").asString());
    }

    @Test void teamPermissionsAuditAndRevocation(CapturedOutput logs) throws Exception {
        read(TEAM+"/"+ownerId);
        call("GET",TEAM+"/"+managerId,manager,null,403);
        for (UUID id:List.of(managerId,ownerId,account(a,"OWNER"))) {
            call("PATCH",TEAM+"/"+id+"/status",manager,state(false,9),403);
            if (!id.equals(managerId)) call("PATCH",TEAM+"/"+id+"/status",owner,state(false,0),403);
        }
        for (String role:List.of("ADMIN","OWNER","MANAGER"))
            call("POST",TEAM,manager,member("a@example.test",role),403);
        String address=UUID.randomUUID()+"@example.test";
        String id=add(TEAM,member(address,"MANAGER"));
        String next=UUID.randomUUID().toString();
        change(login(address,password,200),password,next,204);
        String one=login(address,next,200), two=login(address,next,200);
        for (String role:List.of("WAITER","KITCHEN","CASHIER")) {
            var created=call("POST",TEAM,one,member(UUID.randomUUID()+"@example.test",role),201);
            var edit=Map.of("name","Ana","email",created.get("email").asString(),"role","MANAGER","version",0);
            call("PUT",TEAM+"/"+created.get("id").asString(),one,edit,403);
        }
        assertEquals(3,call("GET",TEAM,manager,null,200).get("totalElements").asInt());
        String updated=UUID.randomUUID()+"@example.test";
        var edit=Map.of("name","Bia","email",updated,"role","WAITER","version",0);
        call("PUT",TEAM+"/"+id,owner,edit,200);
        refused(one);
        refused(two);
        var account=accounts.findByEmail(updated).orElseThrow();
        assertEquals(2,account.authVersion);
        var actions=sql.queryForList("select changes::text from audit_event where target_id=? order by action",String.class,account.id);
        assertEquals(2,actions.size());
        assertEquals(json.valueToTree(Map.of("role","MANAGER","active",true,"version",0)),json.readTree(actions.getFirst()));
        var changes=json.readTree(actions.getLast());
        assertEquals(4,changes.size());
        assertTrue(changes.get("nameChanged").asBoolean() && changes.get("emailChanged").asBoolean());
        assertFalse(actions.toString().contains(password)||logs.getAll().contains(password));
        one=login(updated,next,200);
        two=login(updated,next,200);
        call("PATCH",TEAM+"/"+id+"/status",manager,state(false,1),200);
        call("PATCH",TEAM+"/"+id+"/status",manager,state(true,2),200);
        refused(one);
        refused(two);
    }

    @Test void revokedManagerTakesPrecedenceOverMissingEarlierTarget() throws Exception {
        UUID missing=new UUID(0,0);
        assertTrue(missing.toString().compareTo(managerId.toString())<0);
        String path=TEAM+"/"+missing+"/status";
        call("PATCH",path,manager,state(false,0),404);
        queue("user_account",managerId,
                ()->call("PATCH",TEAM+"/"+managerId+"/status",owner,state(false,0),200),
                ()->{
                    var result=call("PATCH",path,manager,state(false,0),401);
                    assertEquals("INVALID_SESSION",result.get("code").asString());
                    return null;
                });
    }

    @Test void invalidInputPrecedesRevisionAndPolicy() throws Exception {
        String path=TABLE+"/"+add(TABLE,Map.of("label","A","capacity",2));
        call("PATCH",path+"/status",owner,state(false,0),200);
        var error=call("PUT",path,owner,Map.of("label","   ","capacity",3,"version",0),400);
        assertEquals("VALIDATION_ERROR",error.get("code").asString());
        assertTrue(error.get("fields").has("label"));
        var invalid=member("test@example.test","MANAGER");
        invalid.put("temporaryPassword","short");
        assertTrue(call("POST",TEAM,manager,invalid,400).get("fields").has("temporaryPassword"));
        invalid.put("temporaryPassword",password);
        invalid.put("name","   ");
        assertTrue(call("POST",TEAM,manager,invalid,400).get("fields").has("name"));
    }

    @Test void productValidationPrecedesLookup() throws Exception {
        var error=call("POST",PRODUCT,owner,product("invalido","1.00"),400);
        assertTrue(error.get("fields").has("categoryId"));
        assertTrue(call("GET",PRODUCT+"?categoryId=invalido",owner,null,400).get("fields").has("categoryId"));
        var invalid=product(UUID.randomUUID().toString(),"1.00");
        invalid.put("name","   ");
        assertTrue(call("POST",PRODUCT,owner,invalid,400).get("fields").has("name"));
        var edit=product(UUID.randomUUID().toString(),"0.001");
        edit.put("version",0);
        assertTrue(call("PUT",PRODUCT+"/"+UUID.randomUUID(),owner,edit,400).get("fields").has("price"));
    }

    @Test void malformedFiltersPrecedeCategoryLookupInEitherOrder() throws Exception {
        var foreign=call("POST",CAT,other,Map.of("name","B"),201);
        String filter="categoryId="+foreign.get("id").asString();
        call("GET",PRODUCT+"?"+filter,owner,null,404);
        for (String bad:List.of("extra=1","page=-1","size=0","active=1","page=1&page=2")) {
            call("GET",PRODUCT+"?"+filter+"&"+bad,owner,null,400);
            call("GET",PRODUCT+"?"+bad+"&"+filter,owner,null,400);
        }
    }

    @Test void managerCanChangeOperationalRoleButCannotReadOwner() throws Exception {
        call("GET",TEAM+"/"+ownerId,manager,null,403);
        UUID staff=account(a,"WAITER");
        var edit=Map.of("name","Ana","email",staff+"@example.test","role","CASHIER","version",0);
        call("PUT",TEAM+"/"+staff,manager,edit,200);
        assertEquals("CASHIER",call("GET",TEAM+"/"+staff,manager,null,200).get("role").asString());
    }

    @Test void emailOnlyChangeRevokesBothSessions() throws Exception {
        UUID staff=account(a,"WAITER");
        String one=token(staff), two=token(staff);
        call("GET","/auth/me",one,null,200);
        call("GET","/auth/me",two,null,200);
        String address=UUID.randomUUID()+"@example.test";
        var edit=Map.of("name","Ana","email",address,"role","WAITER","version",0);
        call("PUT",TEAM+"/"+staff,manager,edit,200);
        assertEquals(1,accounts.findByEmail(address).orElseThrow().authVersion);
        refused(one);
        refused(two);
    }

    @Test void catalogAndTables() throws Exception {
        var table=Map.of("label","A","capacity",2);
        String path=TABLE+"/"+add(TABLE,table);
        add(TABLE,Map.of("label","01","capacity",2));
        add(TABLE,Map.of("label","1","capacity",2));
        assertEquals("01",read(TABLE).get("items").get(0).get("label").asString());
        call("PATCH",path+"/status",manager,state(false,0),200);
        call("POST",TABLE,owner,Map.of("label","a","capacity",3),409);
        call("POST",TABLE,other,table,201);
        String cat=add(CAT,Map.of("name","Bebidas"));
        call("POST",CAT,owner,Map.of("name","bebidas"),409);
        for (String price:List.of("0.00","1.001","1000000000000.00","1,00","01.00"))
            call("POST",PRODUCT,owner,product(cat,price),400);
        String id=add(PRODUCT,product(cat,"0.01"));
        UUID key=UUID.fromString(id);
        var variant=sql.queryForObject("select id from product_variant where product_id=?",UUID.class,key);
        String revision="select version from product_variant where id=?";
        assertEquals(0L,sql.queryForObject(revision,Long.class,variant));
        String item=PRODUCT+"/"+id;
        var edit=product(cat,"999999999999.99");
        edit.put("version",0);
        call("PUT",item,manager,edit,200);
        assertEquals(variant,sql.queryForObject("select id from product_variant where product_id=?",UUID.class,key));
        assertEquals(1L,sql.queryForObject(revision,Long.class,variant));
        assertEquals("999999999999.99",read(PRODUCT+"?categoryId="+cat).get("items").get(0).get("price").asString());
        var version=read(item).get("version");
        call("PATCH",CAT+"/"+cat+"/status",owner,state(false,0),200);
        var unavailable=read(item);
        assertEquals(version,unavailable.get("version"));
        assertFalse(unavailable.get("available").asBoolean());
        assertTrue(read(item).get("active").asBoolean());
        call("POST",PRODUCT,owner,product(cat,"1.00"),409);
        call("PATCH",item+"/status",owner,state(false,1),200);
        assertEquals("STALE_VERSION",call("PATCH",item+"/status",owner,state(true,1),409).get("code").asString());
        assertEquals("CATEGORY_INACTIVE",call("PATCH",item+"/status",owner,state(true,2),409).get("code").asString());
        call("PATCH",CAT+"/"+cat+"/status",owner,state(true,1),200);
        assertFalse(read(item).get("available").asBoolean());
        call("PATCH",item+"/status",owner,state(true,2),200);
        assertTrue(read(item).get("available").asBoolean());
        for (String statement:List.of("update product_variant set tenant_id='"+b+"'","update product_variant set price=0",
                "update product set destination='X'","update product set type='PIZZA'","update category set tenant_id=null",
                "update dining_table set capacity=0","insert into product_variant(id,tenant_id,product_id,price) select gen_random_uuid(),tenant_id,product_id,1 from product_variant",
                "update product_variant set product_id=gen_random_uuid()"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
    }
    @Test void routeMatrixAndIsolation() throws Exception {
        var admin=accounts.findByEmail(email).orElseThrow();
        UUID pending=account(a,"OWNER");
        sql.update("update user_account set must_change_password=true where id=?",pending);
        sql.update("update user_account set must_change_password=false where id=?",admin.id);
        try {
            var denied=List.of(token(admin.id),token(account(a,"WAITER")),token(account(a,"KITCHEN")),token(account(a,"CASHIER")));
            Map<String,List<String>> routes=new LinkedHashMap<>();
            routes.put(SETTINGS,List.of("GET","PUT"));
            for (String root:ROOTS) {
                String path=root+"/"+UUID.randomUUID();
                routes.put(root,List.of("GET","POST"));
                routes.put(path,List.of("GET","PUT"));
                routes.put(path+"/status",List.of("PATCH"));
            }
            String forced=token(pending);
            for (var entry:routes.entrySet()) for (String method:entry.getValue()) {
                String path=entry.getKey();
                call(method,path,null,"{}",401);
                assertEquals("PASSWORD_CHANGE_REQUIRED",call(method,path,forced,"{}",403).get("code").asString());
                for (String bearer:denied) call(method,path,bearer,"{}",403);
            }
        } finally {
            sql.update("update user_account set must_change_password=? where id=?",admin.mustChangePassword,admin.id);
        }
        String second=token(account(b,"MANAGER"));
        for (boolean left:List.of(true,false)) {
            String local=left?owner:other;
            String foreign=left?other:owner;
            var users=List.of(local,left?manager:second);
            String cat=call("POST",CAT,foreign,Map.of("name","C"),201).get("id").asString();
            for (String actor:users) {
                call("GET",PRODUCT+"?categoryId="+cat,actor,null,404);
                call("POST",PRODUCT,actor,product(cat,"1.00"),404);
            }
            for (String root:ROOTS) {
                var input=new HashMap<String,Object>();
                switch (root) {
                    case TEAM -> input.putAll(Map.of("name","M","role","MANAGER","email","m@example.test"));
                    case TABLE -> input.putAll(Map.of("label","01","capacity",1));
                    case CAT -> input.put("name","C");
                    case PRODUCT -> input.putAll(product(cat,"1.00"));
                }
                String id=root.equals(TEAM)?account(left?b:a,"OWNER").toString():
                        root.equals(CAT)?cat:call("POST",root,foreign,input,201).get("id").asString();
                input.put("version",8);
                for (String actor:users) {
                    String path=root+"/"+id;
                    call("GET",path,actor,null,404);
                    call("PUT",path,actor,input,404);
                    call("PATCH",path+"/status",actor,state(false,8),404);
                    for (var item:call("GET",root,actor,null,200).get("items")) assertNotEquals(id,item.get("id").asString());
                }
            }
        }
    }

    void waiting(int count) {
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(12);
        while (sql.queryForObject("""
                select count(*) from pg_stat_activity where datname=current_database()
                and wait_event_type='Lock' and cardinality(pg_blocking_pids(pid))>0
                """,Integer.class)<count) {
            if (System.nanoTime()>deadline) fail("Fila de locks não observada");
        }
    }

    void queue(String table, UUID id, Callable<?> first, Callable<?> second) throws Exception {
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var connection=dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (var statement=connection.prepareStatement("select 1 from "+table+" where "+
                    (table.equals("tenant_settings")?"tenant_id":"id")+"=? for update")) {
                statement.setObject(1,id);
                assertTrue(statement.executeQuery().next());
                long start=System.nanoTime();
                var one=pool.submit(first);
                waiting(1);
                var two=pool.submit(second);
                waiting(2);
                long release=System.nanoTime();
                connection.rollback();
                one.get(10,TimeUnit.SECONDS);
                two.get(10,TimeUnit.SECONDS);
                System.out.printf("CD003 %s queue_ms=%d finish_ms=%d%n",table,(release-start)/1000000,(System.nanoTime()-release)/1000000);
            }
        }
    }

    @Test @Timeout(60) void optimisticRaces() throws Exception {
        String cat=add(CAT,Map.of("name","C"));
        UUID staff=account(a,"WAITER");
        for (String root:List.of(TABLE,TEAM,PRODUCT,CAT,SETTINGS)) {
            String table=switch(root) {
                case TABLE -> "dining_table";
                case TEAM -> "user_account";
                case CAT -> "category";
                case PRODUCT -> "product";
                default -> "tenant_settings";
            };
            UUID id=switch(root) {
                case TABLE -> UUID.fromString(add(TABLE,Map.of("label","A","capacity",1)));
                case TEAM -> staff;
                case CAT -> UUID.fromString(cat);
                case PRODUCT -> UUID.fromString(add(PRODUCT,product(cat,"1.00")));
                default -> a;
            };
            var edit=new HashMap<String,Object>();
            switch(root) {
                case TEAM -> edit.putAll(Map.of("email",staff+"@example.test","role","WAITER","name","Bia"));
                case TABLE -> edit.putAll(Map.of("label","B","capacity",2));
                case CAT -> edit.put("name","D");
                case PRODUCT -> edit.putAll(product(cat,"2.00"));
                default -> edit.putAll(settings("0.00","00:00",0));
            }
            edit.put("version",0);
            boolean settings=root.equals(SETTINGS);
            String path=settings?root:root+"/"+id;
            String count="select count(*) from audit_event where target_id=?";
            int before=sql.queryForObject(count,Integer.class,id);
            queue(table,id,()->call("PUT",path,owner,edit,200),()->{
                var response=settings?call("PUT",path,owner,settings("1.00","01:00",0),409):
                        call("PATCH",path+"/status",manager,state(false,0),409);
                assertEquals("STALE_VERSION",response.get("code").asString());
                return null;
            });
            call("PUT",path,owner,edit,409);
            edit.put("version",1);
            assertEquals(1,call("PUT",path,owner,edit,200).get("version").asInt());
            if (!settings) assertEquals("INVALID_TRANSITION",call("PATCH",path+"/status",owner,state(true,1),409).get("code").asString());
            assertEquals(before+1,sql.queryForObject(count,Integer.class,id));
        }
    }

    @Test void categoryAndActorRaces() throws Exception {
        for (boolean first:List.of(true,false)) {
            String cat=add(CAT,Map.of("name","C"+first));
            Callable<?> create=()->call("POST",PRODUCT,manager,product(cat,"1.00"),first?201:409);
            Callable<?> deactivate=()->call("PATCH",CAT+"/"+cat+"/status",owner,state(false,0),200);
            queue("category",UUID.fromString(cat),first?create:deactivate,first?deactivate:create);
            var items=read(PRODUCT+"?categoryId="+cat).get("items");
            assertEquals(first?1:0,items.size());
            if (first) assertFalse(items.get(0).get("available").asBoolean());
        }
        UUID staff=account(a,"WAITER");
        queue("user_account",staff,()->call("PUT",TEAM+"/"+staff,owner,
                Map.of("name","Ana","email",staff+"@example.test","role","MANAGER","version",0),200),
                ()->call("PATCH",TEAM+"/"+staff+"/status",manager,state(false,0),403));
        queue("user_account",managerId,()->call("PATCH",TEAM+"/"+managerId+"/status",owner,state(false,0),200),
                ()->call("POST",TABLE,manager,Map.of("label","A","capacity",1),401));
        assertEquals(0,read(TABLE).get("totalElements").asInt());
    }

    @Test void rollbackAndEmailRace() throws Exception {
        String address=UUID.randomUUID()+"@example.test";
        try (var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            var gate=new CyclicBarrier(2);
            var attempts=List.of(owner,other).stream().map(bearer->pool.submit(()->{
                gate.await();
                return mvc.perform(post(TEAM).header("Authorization",bearer).contentType("application/json")
                        .content(json.writeValueAsString(member(bearer.equals(owner)?address:" "+address.toUpperCase(Locale.ROOT)+" ","WAITER"))))
                        .andReturn().getResponse().getStatus();
            })).toList();
            assertEquals(Set.of(201,409),Set.of(attempts.getFirst().get(),attempts.getLast().get()));
        }
        String cat=add(CAT,Map.of("name","A"));
        String id=add(PRODUCT,product(cat,"1.00"));
        sql.execute("alter table audit_event add constraint fail_event check (tenant_id<>'"+a+"') not valid");
        try {
            call("PATCH",TEAM+"/"+managerId+"/status",owner,state(false,0),503);
            var edit=product(cat,"2.00");
            edit.put("version",0);
            call("PUT",PRODUCT+"/"+id,owner,edit,503);
            var create=product(cat,"2.00");
            create.put("name","Novo");
            call("POST",PRODUCT,owner,create,503);
        } finally { sql.execute("alter table audit_event drop constraint fail_event"); }
        assertEquals(1,sql.queryForObject("select count(*) from product where tenant_id=?",Integer.class,a));
        assertEquals("1.00",read(PRODUCT+"/"+id).get("price").asString());
        call("GET",SETTINGS,manager,null,200);
    }

    @Test @Timeout(90) void plansAndProgress() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        String cat=add(CAT,Map.of("name","C"));
        sql.update("""
                insert into product(id,tenant_id,category_id,name,type,destination)
                select gen_random_uuid(),?,?,'P'||i,'SIMPLE','BAR' from generate_series(1,10000) i
                """,a,UUID.fromString(cat));
        sql.update("""
                insert into product_variant(id,tenant_id,product_id,price)
                select gen_random_uuid(),tenant_id,id,1 from product where tenant_id=?
                """,a);
        sql.update("insert into category(id,tenant_id,name) select gen_random_uuid(),?,'C'||i from generate_series(1,100) i",a);
        sql.update("insert into dining_table(id,tenant_id,label,capacity) select gen_random_uuid(),?,'T'||i,2 from generate_series(1,100) i",a);
        sql.update("""
                insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                select gen_random_uuid(),?,'Team',i||'@volume.test','unused','WAITER',true,false from generate_series(1,100) i
                """,a);
        sql.execute("analyze product;analyze product_variant;analyze category");
        for (String root:ROOTS) for (int size:List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            var result=read(root+"?size="+size);
            assertEquals(size,result.get("items").size());
            int calls=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where query ilike 'select %'
                    and query not like '%pg_stat_statements%'
                    """,Integer.class);
            System.out.printf("CD003 %s n=%d size=%d calls=%d%n",root,result.get("totalElements").asInt(),size,calls);
            assertEquals(3,calls);
        }
        String from="""
                from product r join category c on (c.tenant_id,c.id)=(r.tenant_id,r.category_id)
                join product_variant v on (v.tenant_id,v.product_id)=(r.tenant_id,r.id) where r.tenant_id=?
                """;
        for (String suffix:List.of(" order by r.name,r.id limit 100"," order by r.name,r.id limit 100 offset 9900","")) {
            String select=suffix.isEmpty()?"count(*) ":"r.*,c.name,c.active,v.price::text ";
            sql.queryForList("explain (analyze,buffers) select "+select+from+suffix,String.class,a)
                    .forEach(line->System.out.println("CD003 PLAN "+line));
        }
        String locked=add(TABLE,Map.of("label","A","capacity",1));
        String free=add(TABLE,Map.of("label","B","capacity",1));
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var blocker=dataSource.getConnection()) {
            blocker.setAutoCommit(false);
            try (var statement=blocker.prepareStatement("select 1 from dining_table where id=? for update")) {
                statement.setObject(1,UUID.fromString(locked));
                statement.execute();
                var blocked=pool.submit(()->call("PATCH",TABLE+"/"+locked+"/status",owner,state(false,0),200));
                waiting(1);
                long start=System.nanoTime();
                pool.submit(()->call("PATCH",TABLE+"/"+free+"/status",owner,state(false,0),200)).get(5,TimeUnit.SECONDS);
                pool.submit(()->call("POST",TABLE,other,Map.of("label","A","capacity",1),201)).get(5,TimeUnit.SECONDS);
                System.out.println("CD003 independent_ms="+(System.nanoTime()-start)/1000000);
                assertFalse(blocked.isDone());
                blocker.rollback();
                blocked.get();
            }
        }
    }
    @Test @Timeout(60) void globalAndSessionRaces() throws Exception {
        var admin=accounts.findByEmail(email).orElseThrow();
        sql.update("update user_account set must_change_password=false where id=?",admin.id);
        try {
            String global=token(admin.id);
            for (boolean createFirst:List.of(true,false)) {
                UUID tenant=store();
                String local=token(account(tenant,"OWNER"));
                String address=UUID.randomUUID()+"@example.test";
                Callable<?> create=()->call("POST",TEAM,local,member(address,"WAITER"),createFirst?201:401);
                Callable<?> disable=()->call("PATCH","/admin/tenants/"+tenant+"/status",global,state(false,0),200);
                queue("tenant",tenant,createFirst?create:disable,createFirst?disable:create);
                var added=accounts.findByEmail(address);
                assertEquals(createFirst,added.isPresent());
                added.ifPresent(user->assertEquals(1,user.authVersion));
                refused(local);
            }
        } finally {
            sql.update("update user_account set must_change_password=? where id=?",admin.mustChangePassword,admin.id);
        }
        String hash=encoder.encode(password);
        for (boolean sessionFirst:List.of(true,false)) for (boolean rotate:List.of(true,false)) {
            UUID staff=account(a,"WAITER");
            sql.update("update user_account set password_hash=? where id=?",hash,staff);
            String user=token(staff);
            String next=UUID.randomUUID().toString();
            Callable<?> session=()->{
                var req=post(rotate?"/auth/change-password":"/auth/logout").header("Authorization",user);
                if (rotate) req.contentType("application/json").content(json.writeValueAsString(
                        Map.of("currentPassword",password,"newPassword",next)));
                assertEquals(sessionFirst?204:401,mvc.perform(req).andReturn().getResponse().getStatus());
                return null;
            };
            Callable<?> promote=()->call("PUT",TEAM+"/"+staff,owner,Map.of("name","Ana","email",staff+"@example.test",
                    "role","CASHIER","version",0),200);
            queue("user_account",staff,sessionFirst?session:promote,sessionFirst?promote:session);
            var current=accounts.findById(staff).orElseThrow();
            assertEquals(sessionFirst?2:1,current.authVersion);
            assertEquals(1,current.version);
            assertEquals("CASHIER",current.role);
            assertTrue(encoder.matches(rotate && sessionFirst?next:password,current.passwordHash));
        }
    }

    @Test void allActionsAndCategoryPrecedence() throws Exception {
        String cat=add(CAT,Map.of("name","Geral"));
        String inactive=add(CAT,Map.of("name","Antiga"));
        call("PATCH",CAT+"/"+inactive+"/status",owner,state(false,0),200);
        String product=add(PRODUCT,product(cat,"1.00"));
        var move=product(inactive,"1.00");
        move.put("version",1);
        String path=PRODUCT+"/"+product;
        assertEquals("STALE_VERSION",call("PUT",path,owner,move,409).get("code").asString());
        move.put("categoryId",UUID.randomUUID().toString());
        call("PUT",path,owner,move,404);
        move.put("version",0);
        move.put("categoryId",inactive);
        assertEquals("CATEGORY_INACTIVE",call("PUT",path,owner,move,409).get("code").asString());
        move.put("categoryId",cat);
        move.put("price","2.00");
        move.put("name","SUCO");
        call("PUT",path,owner,move,200);
        String table=add(TABLE,Map.of("label","X","capacity",1));
        call("PUT",TABLE+"/"+table,owner,Map.of("label","Y","capacity",2,"version",0),200);
        call("PUT",CAT+"/"+cat,owner,Map.of("name","Bebidas","version",0),200);
        String address=UUID.randomUUID()+"@example.test";
        String staff=add(TEAM,member(address,"KITCHEN"));
        call("PUT",TEAM+"/"+staff,owner,Map.of("name","Bia","email",address,"role","KITCHEN","version",0),200);
        assertEquals(0,accounts.findByEmail(address).orElseThrow().authVersion);
        call("PUT",SETTINGS,owner,settings("0.00","00:00",0),200);
        for (String item:List.of(path,TABLE+"/"+table,CAT+"/"+cat,TEAM+"/"+staff)) {
            call("PATCH",item+"/status",owner,state(false,1),200);
            if (item.equals(path)) assertEquals("PRODUCT_CONFLICT",call("POST",PRODUCT,owner,product(cat,"1.00"),409).get("code").asString());
            call("PATCH",item+"/status",owner,state(true,2),200);
        }
        var actions=sql.queryForList("""
                select distinct action from audit_event where tenant_id=? and actor_id=? and actor_role='OWNER'
                and reason is null and jsonb_exists(changes,'version')
                """,String.class,a,ownerId);
        assertEquals(17,actions.size());
        for (String prefix:List.of("TEAM_MEMBER","TABLE","CATEGORY","PRODUCT"))
            for (String suffix:List.of("CREATED","UPDATED","ACTIVATED","DEACTIVATED"))
                assertTrue(actions.contains(prefix+"_"+suffix));
        assertTrue(actions.contains("SETTINGS_UPDATED"));
    }
}

~~~~~~

## comanda-digital-frontend/src/app/api/[...path]/route.ts

SHA-256 4062926a64b715b137dd65ce195a8c76502ebf9963406f8475301a15706a995d

~~~~~~
import { NextRequest, NextResponse } from "next/server";
import { storeRoute, storeQuery, validStoreBody, validatedBody, storeResult } from "../../../store-contracts";
import { backend, cookieName, identity } from "../../../session";
import { allowed, list, pagination, payload, summary, tenant } from "../../../contracts";

const headers = { "Cache-Control": "private, no-store" };
const problem = (status: number, code: string, message: string, fields?: Record<string, string>) =>
  NextResponse.json({ code, message, fields }, { status, headers });

function cookie(response: NextResponse, value = "", expiresAt = 0) {
  response.cookies.set(cookieName, value, {
    httpOnly: true, secure: process.env.NODE_ENV === "production",
    sameSite: "lax", path: "/", expires: new Date(expiresAt * 1000),
  });
  return response;
}

const messages = new Map([
  ["CATEGORY_INACTIVE","Escolha uma categoria ativa."], ["NOT_FOUND","Cadastro não encontrado."],
  ["ACCOUNT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["TABLE_CONFLICT","Essa identificação já está em uso."],
  ["CATEGORY_CONFLICT","Esse nome de categoria já está em uso."],
  ["PRODUCT_CONFLICT","Esse nome de produto já está em uso nesta categoria."],
  ["UNSUPPORTED_MEDIA_TYPE", "Envie os dados em JSON."],
  ["FORBIDDEN","Acesso negado."], ["PASSWORD_CHANGE_REQUIRED","Altere sua senha."],
  ["TENANT_NOT_FOUND","Unidade não encontrada."], ["TENANT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["INVALID_TRANSITION","A unidade já está nessa situação."],
  ["STALE_VERSION","A unidade foi alterada. Recarregue os dados para continuar."],
  ["VALIDATION_ERROR","Confira os dados informados."], ["INVALID_CREDENTIALS","E-mail ou senha inválidos."],
]);

async function failure(response: Response, store: boolean) {
  if (response.status === 500) return problem(500, "INTERNAL_ERROR", "Erro interno. Tente novamente.");
  if (response.status >= 500) throw new Error();
  const { code, fields } = await response.json();
  const message = store && code === "STALE_VERSION" ? "Outra pessoa alterou este cadastro. Recarregue os dados para continuar."
    : store && code === "INVALID_TRANSITION" ? "Cadastro já está nessa situação." : messages.get(code);
  if (!message) throw new Error();
  const safe = fields && Object.fromEntries(Object.keys(fields)
    .filter(key => /^(id|page|size|version|active|role|temporaryPassword|label|capacity|categoryId|destination|price|serviceFeePercentage|pizzaPricingRule|allowWaiterCloseOrder|businessDayStart|email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
    .map(key => [key, key === "currentPassword" ? "Confira a senha atual." : "Confira este campo."]));
  return problem(response.status, code, message, safe);
}

async function hasLogoutBody(body: ReadableStream<Uint8Array>) {
  const reader = body.getReader();
  try {
    for (;;) {
      const {done,value} = await reader.read();
      if (done) return false;
      if (value.byteLength) {
        await reader.cancel();
        return true;
      }
    }
  } catch {
    return true;
  } finally {
    reader.releaseLock();
  }
}

async function route(req: NextRequest) {
  const path = req.nextUrl.pathname.slice(4);
  const method = req.method;
  const store = storeRoute(path);
  const methods = store?.methods ?? allowed(path);
  if (!methods) return problem(404, "NOT_FOUND", "Rota desconhecida.");
  if (!methods.includes(method)) return problem(405, "METHOD_NOT_ALLOWED", "Método não permitido.");
  const origin = process.env.APP_ORIGIN;
  if (method !== "GET" && (!origin || req.headers.get("origin") !== origin))
    return problem(403, "INVALID_ORIGIN", "Origem inválida.");

  const login = path === "/auth/login";
  const logout = path === "/auth/logout";
  const token = login ? undefined : req.cookies.get(cookieName)?.value;
  const invalid = () => cookie(problem(401, "INVALID_SESSION", "Sessão inválida. Entre novamente."));
  const unconfirmed = () => cookie(problem(503, "LOGOUT_UNCONFIRMED",
    "Sessão local removida. Não foi possível confirmar a saída nos outros dispositivos."));
  if (!login && !token) return logout ? unconfirmed() : invalid();

  const bad = () => problem(400, "VALIDATION_ERROR", "Dados inválidos.");
  const params = req.nextUrl.searchParams;
  const query = store?.collection && method === "GET" ? storeQuery(store.resource,params)
    : path === "/admin/tenants" && method === "GET" ? pagination(params) : "";
  if (query === null || ((store || path.startsWith("/admin/")) && !query && params.size)) return bad();
  let body;
  if (logout && req.body && await hasLogoutBody(req.body)) return bad();
  if (method !== "GET" && !logout) {
    if (!/^application\/json(?:\s*;\s*charset=utf-8)?$/i.test(req.headers.get("content-type") ?? ""))
      return problem(415,"UNSUPPORTED_MEDIA_TYPE","Envie os dados em JSON.");
    const raw = await validatedBody(req,data => store ? validStoreBody(store.resource,method,data) : !!payload(path,method,data));
    if (!raw) return bad();
    body = raw;
  }

  try {
    const response = await backend(method, path + query, token, body);
    if (logout && response.status !== 204) return unconfirmed();
    if (response.status === 401 && !login) return invalid();
    if (!response.ok) return await failure(response,!!store);
    if (logout || path === "/auth/change-password") {
      if (response.status !== 204) throw new Error();
      return cookie(new NextResponse(null, { status: 204, headers }));
    }
    const data = await response.json();
    if (store) {
      if (response.status !== (method === "POST" ? 201 : 200)) throw new Error();
      return NextResponse.json(storeResult(store.resource,store.collection && method === "GET",data),
        {headers,status:response.status});
    }
    if (path === "/auth/me") return NextResponse.json(identity(data), { headers });
    if (login) {
      if (!data.token || !(data.expiresAt > Date.now() / 1000)) throw new Error();
      return cookie(NextResponse.json(identity(data.identity), { headers }), data.token, data.expiresAt);
    }
    const result = path === "/admin/summary" ? summary(data) : method === "GET" ? list(data) : tenant(data);
    return NextResponse.json(result, { headers, status:response.status });
  } catch {
    return logout ? unconfirmed() : problem(503, "UNAVAILABLE", "Serviço indisponível. Tente novamente.");
  }
}

export { route as GET, route as POST, route as HEAD, route as PUT, route as DELETE, route as PATCH, route as OPTIONS };

~~~~~~

## comanda-digital-frontend/src/app/gestao/editor.tsx

SHA-256 ef646d483256d9cd683258ba5c943a20e100035b1f124f05f5c0369585e24d95

~~~~~~
"use client";

import { type FormEvent, useEffect, useId, useRef, useState } from "react";
import { Submit } from "../../components";
import { type Action, type Page, type Row, decimal, localized, names, roles, rules, destinations } from "./model";
import { Pager, useStore } from "./pagination";

type Failure = {code:string; message:string; fields?:Record<string,string>};

function CategoryPicker({row,error}:{row?:Row; error?:string}) {
  const [page,setPage] = useState(0);
  const [choice,choose] = useState({id:row?.categoryId,name:row?.categoryName});
  const {data,notice} = useStore<Page>("categories?active=true&page="+page,0);
  return <div>
    <label htmlFor="categoryId">Categoria</label>
    <select name="categoryId" id="categoryId" value={choice.id ?? ""} aria-invalid={!!error}
      aria-describedby={error?"categoryId-error":undefined} onChange={event => {
        const selected = event.target.selectedOptions[0];
        choose({id:selected.value,name:selected.text});
      }}>
      <option value="">Escolha uma categoria</option>
      {choice.id && !data?.items.some(c => c.id===choice.id) && <option value={choice.id}>{choice.name}</option>}
      {data?.items.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
    </select>
    {error && <p className="error" id="categoryId-error">{error}</p>}
    {notice}
    {data && !data.totalElements && <p>Crie ou reative uma categoria para cadastrar produtos.</p>}
    {data && data.totalElements>data.size && <Pager data={data} setPage={setPage} />}
  </div>;
}

export function Editor({action,owner,finish}:{action:Action; owner:boolean; finish:(message?:string)=>void}) {
  const {resource,row,status} = action;
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const pending = useRef(false);
  const [busy,setBusy] = useState(false);
  const [failure,fail] = useState<Failure>();
  const [confirm,ask] = useState(false);
  const reload = failure && ["STALE_VERSION","UNCERTAIN","NOT_FOUND","INVALID_TRANSITION","CATEGORY_INACTIVE"].includes(failure.code);
  const verb = status ? row?.active ? "Desativar" : "Ativar" : row ? "Editar" : "Cadastrar";
  const target = row?.name ?? row?.label;

  useEffect(() => {
    const modal = dialog.current!;
    modal.showModal();
    return () => modal.close();
  },[]);
  useEffect(() => {
    const modal = dialog.current!;
    if (busy) return;
    if (failure) (modal.querySelector<HTMLElement>('[aria-invalid="true"]') ?? modal.querySelector<HTMLElement>('[role="alert"]'))?.focus();
    else if (confirm) modal.querySelector<HTMLElement>('[data-confirm]')?.focus();
  },[failure,busy,confirm]);

  function forget() {
    const password = dialog.current?.querySelector<HTMLInputElement>('input[type="password"]');
    if (password) password.value="";
  }
  function close(message?:string) {
    forget();
    dialog.current?.close();
    finish(message);
  }

  async function submit(event:FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (pending.current || reload) return;
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form));
    const body: Record<string,unknown> = status ? {active:!row!.active} : {...values};
    if (row) body.version=row.version;
    const fields:Record<string,string> = {};
    for (const [key,value] of Object.entries(values)) {
      const text = String(value);
      if (!text.trim()) fields[key]="Preencha este campo.";
      if (key === "price" || key === "serviceFeePercentage") {
        const amount = decimal(text);
        if (!amount || (key==="price" ? amount==="0.00" || amount.length>15 :
          amount.length>6 || (amount.length===6 && amount!=="100.00")))
          fields[key]=key==="price"?"Informe um preço positivo com até duas casas decimais.":"Informe de 0 a 100 com até duas casas decimais.";
        body[key]=amount;
      }
      if (key==="capacity") {
        if (!/^\d+$/.test(text) || Number(text)<1 || Number(text)>2147483647) fields[key]="Use um inteiro positivo até 2147483647.";
        body[key]=Number(text);
      }
    }
    if (resource==="settings") body.allowWaiterCloseOrder=values.allowWaiterCloseOrder==="true";
    if (Object.keys(fields).length) {
      forget();
      fail({code:"VALIDATION_ERROR",message:"Confira os dados informados.",fields});
      return;
    }
    if (!status && resource==="team" && row && !confirm &&
        (row.role!==values.role || row.email!==String(values.email).trim().toLowerCase())) {
      fail(undefined);
      ask(true);
      return;
    }
    pending.current=true;
    setBusy(true);
    fail(undefined);
    try {
      const path="/api/store/"+resource+(row?.id?"/"+row.id:"")+(status?"/status":"");
      const response=await fetch(path,{method:status?"PATCH":row?"PUT":"POST",
        headers:{"Content-Type":"application/json"},body:JSON.stringify(body)});
      if (response.status===401) return location.replace("/login");
      if (response.status===403) return location.reload();
      if (response.ok) return close(status?"Situação atualizada.":"Dados salvos.");
      if (response.status>=500) throw new Error();
      fail(await response.json());
    } catch {
      fail({code:"UNCERTAIN",message:"Resultado incerto. Recarregue os dados antes de tentar novamente."});
    } finally {
      forget();
      pending.current=false;
      setBusy(false);
      ask(false);
    }
  }

  function field(name:string,label:string,value?:string|number,options?:Record<string,string>) {
    const error=failure?.fields?.[name];
    const props={name,id:name,defaultValue:value,required:true,"aria-invalid":!!error,"aria-describedby":error?name+"-error":undefined};
    const password=name==="temporaryPassword";
    return <div>
      <label htmlFor={name}>{label}</label>
      {options ? <select {...props}>{Object.entries(options).map(([key,title]) => <option key={key} value={key}>{title}</option>)}</select> :
        <input {...props} type={password?"password":name==="email"?"email":name==="businessDayStart"?"time":"text"}
          inputMode={name==="capacity"?"numeric":["price","serviceFeePercentage"].includes(name)?"decimal":undefined}
          autoComplete={password?"new-password":"off"} />}
      {error && <p id={name+"-error"} className="error">{error}</p>}
    </div>;
  }

  return <dialog className="editor" ref={dialog} aria-labelledby={titleId} onCancel={event => {
    event.preventDefault();
    if (!pending.current) close(reload?"":undefined);
  }}>
    <h2 id={titleId}>{verb} {names[resource]}</h2>
    <form noValidate onSubmit={submit}>
      {status ? <p>{verb} <strong>{target}</strong>?
        {resource==="categories" && row?.active && " Os produtos desta categoria ficarão indisponíveis."}
        {resource==="team" && row?.active && " Todas as sessões desta pessoa serão encerradas."}</p> :
        <div className={confirm?"hidden":""}>
        <fieldset disabled={busy || reload}>
          {resource==="settings" ? <>
            {field("serviceFeePercentage","Taxa de serviço (%)",localized(row?.serviceFeePercentage))}
            {field("pizzaPricingRule","Preço da pizza",row?.pizzaPricingRule,rules)}
            {field("allowWaiterCloseOrder","Permitir que o garçom receba e feche a comanda",String(row?.allowWaiterCloseOrder),{false:"Não",true:"Sim"})}
            {field("businessDayStart","Início do dia operacional",row?.businessDayStart)}
          </> : resource==="tables" ? <>
            {field("label","Identificação",row?.label)}
            {field("capacity","Capacidade",row?.capacity)}
          </> : field("name","Nome",row?.name)}
          {resource==="team" && <>
            {field("email","E-mail",row?.email)}
            {field("role","Perfil",row?.role ?? "WAITER",Object.fromEntries(Object.entries(roles).filter(([key]) =>
              key!=="OWNER" && (key!=="MANAGER" || owner))))}
            {!row && <>{field("temporaryPassword","Senha temporária")}
              <p>Use pelo menos 8 caracteres e até 72 bytes. Entregue a senha fora do sistema. A troca será obrigatória no primeiro acesso.</p></>}
          </>}
          {resource==="products" && <>
            <CategoryPicker row={row} error={failure?.fields?.categoryId} />
            {field("destination","Destino",row?.destination,destinations)}
            {field("price","Preço (R$)",localized(row?.price))}
          </>}
        </fieldset>
        </div>}
      {confirm && <p tabIndex={-1} data-confirm>Alterar o perfil ou e-mail de {target} encerrará todas as sessões dessa pessoa.</p>}
      {failure && <p role="alert" tabIndex={-1} className="error">{failure.message}</p>}
      <div className="actions">
        {reload ? <button type="button" onClick={() => close("")}>Recarregar dados</button> : <>
          <button type="button" disabled={busy} onClick={() => close()}>Cancelar</button>
          <Submit busy={busy}>{status || confirm?"Confirmar":"Salvar"}</Submit>
        </>}
      </div>
    </form>
  </dialog>;
}

~~~~~~

## comanda-digital-frontend/tests/management.test.tsx

SHA-256 63458815dbcebc5e624905229c56a444ebd8694a2649aa51dbda80adf3c9c6af

~~~~~~
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, it, vi, expect } from "vitest";
import { Editor } from "../src/app/gestao/editor";
import { Management } from "../src/app/gestao/management";

beforeEach(()=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
});
afterEach(()=>{cleanup();vi.unstubAllGlobals();});

it("mantém a seleção de categoria da segunda página e converte o preço",async()=>{
  const api=vi.fn()
    .mockResolvedValueOnce(Response.json({items:[{id:"a",name:"Primeira"}],page:0,size:1,totalElements:2}))
    .mockResolvedValueOnce(Response.json({items:[{id:"b",name:"Segunda"}],page:1,size:1,totalElements:2}))
    .mockResolvedValueOnce(Response.json({},{status:201}));
  vi.stubGlobal("fetch",api);
  const finish=vi.fn();
  render(<Editor owner action={{resource:"products"}} finish={finish} />);
  fireEvent.click(await screen.findByText("Próxima"));
  await screen.findByText("Segunda");
  fireEvent.change(screen.getByLabelText("Categoria"),{target:{value:"b"}});
  fireEvent.change(screen.getByLabelText("Nome"),{target:{value:"Café"}});
  fireEvent.change(screen.getByLabelText("Preço (R$)"),{target:{value:"1.234,50"}});
  fireEvent.click(screen.getByText("Salvar"));
  await waitFor(()=>expect(finish).toHaveBeenCalledOnce());
  expect(JSON.parse(api.mock.lastCall?.[1].body)).toEqual({categoryId:"b",name:"Café",price:"1234.50",destination:"KITCHEN"});
});

it("mantém o gerente em leitura e recupera a consulta após falha",async()=>{
  vi.stubGlobal("fetch",vi.fn().mockRejectedValueOnce(new Error()).mockResolvedValueOnce(Response.json({
    displayName:"Loja",timezone:"America/Manaus",serviceFeePercentage:"10.00",businessDayStart:"05:00",
    pizzaPricingRule:"HIGHEST_PRICE",allowWaiterCloseOrder:false,version:0,
  })));
  render(<Management area="configuracoes" owner={false} />);
  fireEvent.click(await screen.findByText("Tentar novamente"));
  await screen.findByText("05:00");
  expect(screen.queryByRole("button")).toBeNull();
});

it("limita opções, bloqueia duplo envio e descarta a senha após timeout",async()=>{
  const pending=Promise.withResolvers<Response>();
  const api=vi.fn(()=>pending.promise);
  vi.stubGlobal("fetch",api);
  render(<Editor owner={false} action={{resource:"team"}} finish={vi.fn()} />);
  const dialog=screen.getByRole("dialog",{name:"Cadastrar integrante"});
  expect(dialog.getAttribute("aria-labelledby")).toBe(screen.getByRole("heading").id);
  expect(screen.queryByText("Gerente")).toBeNull();
  const password=screen.getByLabelText("Senha temporária") as HTMLInputElement;
  fireEvent.change(password,{target:{value:"sentinel"}});
  fireEvent.change(screen.getByLabelText("Nome"),{target:{value:"Ana"}});
  fireEvent.change(screen.getByLabelText("E-mail"),{target:{value:"a@example.test"}});
  fireEvent.click(screen.getByText("Salvar"));
  for (const field of dialog.querySelectorAll("input,select")) expect(field.matches(":disabled")).toBe(true);
  fireEvent.submit(password.form!);
  pending.reject(new Error());
  const reload=await screen.findByText("Recarregar dados");
  expect(reload.matches(":disabled")).toBe(false);
  expect(password.matches(":disabled")).toBe(true);
  expect(api).toHaveBeenCalledOnce();
  expect(password.value.length).toBe(0);
  expect(screen.queryByText("Salvar")).toBeNull();
});

~~~~~~

## comanda-digital-frontend/tests/store.test.ts

SHA-256 9b8f49f8dfae793bb4af6a635d3fb0388f8cacf5659d679657185be86e25abaa

~~~~~~
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { NextRequest } from "next/server";
import { POST } from "../src/app/api/[...path]/route";
import { decimal, localized } from "../src/app/gestao/model";
import { proxy } from "../src/proxy";

const origin="http://localhost:3100";
const id="12345678-1111-2222-3333-123456789abc";
const api=vi.fn();
beforeEach(()=>{
  vi.stubEnv("API_URL","http://api");
  vi.stubEnv("APP_ORIGIN",origin);
  vi.stubGlobal("fetch",api.mockReset());
});
afterEach(()=>{vi.unstubAllGlobals();vi.unstubAllEnvs();});

function request(path:string,method="GET",body?:string,source=origin,type="application/json") {
  return POST(new NextRequest(origin+"/api/store/"+path,{method,body,
    headers:{origin:source,cookie:"cd_session=server","Content-Type":type,Authorization:"Bearer ignored","X-Tenant-Id":id}}));
}

it("encaminha a categoria e a situação juntas na lista de produtos",async()=>{
  const path="products?categoryId="+id+"&active=true";
  api.mockResolvedValueOnce(Response.json({items:[],page:0,size:20,totalElements:0}));
  expect((await request(path)).status).toBe(200);
  expect(api).toHaveBeenCalledWith("http://api/store/"+path,expect.objectContaining({method:"GET"}));
});

it("interrompe a leitura do logout no primeiro byte e preserva a sessão",async()=>{
  const cancel=vi.fn();
  const pull=vi.fn((controller:ReadableStreamDefaultController<Uint8Array>)=>{
    if (pull.mock.calls.length>1) throw new Error("Leitura além do primeiro byte");
    controller.enqueue(Uint8Array.of(32));
  });
  const options={method:"POST",headers:{origin,cookie:"cd_session=server"},duplex:"half" as const,
    body:new ReadableStream({pull,cancel},{highWaterMark:0})};
  const req=new NextRequest(origin+"/api/auth/logout",options);
  const buffer=vi.spyOn(req,"text");
  const result=await POST(req);
  expect(result.status).toBe(400);
  expect(buffer).not.toHaveBeenCalled();
  expect(pull).toHaveBeenCalledOnce();
  expect(cancel).toHaveBeenCalledOnce();
  expect(result.headers.has("set-cookie")).toBe(false);
  expect(api).not.toHaveBeenCalled();
});

it("converte decimais localizados sem ponto flutuante",()=>{
  for (const [input,expected] of Object.entries({"12":"12.00","12,5":"12.50","12,50":"12.50",
    "1.234,50":"1234.50","0000,01":"0.01","999.999.999.999,99":"999999999999.99"})) {
    expect(decimal(input)).toBe(expected);
    expect(decimal(localized(expected))).toBe(expected);
  }
  for (const value of ["","1,234","1.23","12,500"," 12","-1","1e2","1.23.456","1,","1.234,555"])
    expect(decimal(value)).toBeNull();
});

it("nega localmente rota, mídia, tamanho, método, origem e contratos inválidos",async()=>{
  for (const method of ["POST","PUT","PATCH"]) for (const source of ["",origin+".example"]) {
    const path=method==="POST"?"tables":"tables/"+id+(method==="PATCH"?"/status":"");
    expect((await request(path,method,"{}",source)).status).toBe(403);
  }
  for (const path of ["team/"+id+"%2Fstatus","team/"+id+"%2E","settings/x","orders","products/1","tables/"+id+"/other"])
    expect((await request(path)).status).toBe(404);
  for (const path of ["tables?active=True","products?categoryId=123","team?page=0&page=1","settings?tenantId=x","categories?size=101"])
    expect((await request(path)).status).toBe(400);
  expect((await request("categories","DELETE")).status).toBe(405);
  expect((await request("categories","POST","{}",origin,"text/plain")).status).toBe(415);
  for (const body of ['{"name":null}','{"name":"C","tenantId":"X"}','{"name":"C"}{}',"[]",JSON.stringify({name:"A".repeat(16385)})])
    expect((await request("categories","POST",body)).status).toBe(400);
  for (const version of [-1,"1",false,null,1.2,Number.MAX_SAFE_INTEGER+1])
    expect((await request("tables/"+id+"/status","PATCH",JSON.stringify({version,active:true}))).status).toBe(400);
  expect(api).not.toHaveBeenCalled();
});

it("preserva os tokens originais e limita os campos e erros",async()=>{
  const raw='{"version":1.0, "active":false,"active":true}';
  for (const code of ["CATEGORY_INACTIVE","ACCOUNT_CONFLICT","TABLE_CONFLICT","CATEGORY_CONFLICT","PRODUCT_CONFLICT","NOT_FOUND","STALE_VERSION"]) {
    const status=code==="NOT_FOUND"?404:409;
    api.mockResolvedValueOnce(Response.json({code,message:"private",fields:{price:"private",token:"private"}},{status}));
    const response=await request("tables/"+id+"/status","PATCH",raw);
    expect(response.status).toBe(status);
    expect(response.headers.get("cache-control")).toBe("private, no-store");
    expect(response.headers.has("set-cookie")).toBe(false);
    const body=await response.json();
    expect(body.code).toBe(code);
    expect(body.fields).toEqual({price:"Confira este campo."});
    expect(body.message).not.toContain("private");
    expect(api.mock.lastCall?.[1]).toMatchObject({body:raw,method:"PATCH",redirect:"error",
      headers:{Authorization:"Bearer server","Content-Type":"application/json"}});
    expect(api.mock.lastCall?.[1].headers).not.toHaveProperty("X-Tenant-Id");
  }
});

it("projeta detalhes e listas, trata upstream incompatível sem apagar cookie",async()=>{
  const row={id,name:"Ana",email:"a@example.test",role:"OWNER",active:true,version:1};
  const privateRow={...row,hash:"private"};
  api.mockResolvedValueOnce(Response.json(privateRow))
    .mockResolvedValueOnce(Response.json({items:[privateRow],page:0,size:1,totalElements:1}))
    .mockResolvedValueOnce(Response.json({name:"private"})).mockRejectedValueOnce(new Error());
  expect(await (await request("team/"+id)).json()).toEqual(row);
  expect((await (await request("team?size=1")).json()).items).toEqual([row]);
  for (let i=0;i<2;i++) {
    const result=await request("team/"+id);
    expect(result.status).toBe(503);
    expect(result.headers.has("set-cookie")).toBe(false);
  }
});

it("proxy distingue expiração, troca obrigatória, timeout e negação antes do streaming",async()=>{
  const req=new NextRequest(origin+"/gestao",{headers:{cookie:"cd_session=test"}});
  api.mockResolvedValueOnce(new Response(null,{status:401}))
    .mockResolvedValueOnce(Response.json({role:"ADMIN",mustChangePassword:true}))
    .mockRejectedValueOnce(new Error()).mockResolvedValueOnce(new Response(null,{status:503}))
    .mockResolvedValueOnce(Response.json({role:"ADMIN",name:"private",mustChangePassword:false}));
  expect((await proxy(req)).headers.get("location")).toBe(origin+"/login");
  expect((await proxy(req)).headers.get("location")).toBe(origin+"/alterar-senha");
  for (let i=0;i<2;i++) {
    const retry=await proxy(req);
    expect(retry.status).toBe(503);
    expect(retry.headers.has("set-cookie")).toBe(false);
    expect(await retry.text()).toContain("Tentar novamente");
  }
  const denied=await proxy(req);
  expect(denied.status).toBe(403);
  expect(await denied.text()).not.toContain("private");
});

~~~~~~
