import { expect, type APIRequestContext, type Page } from "@playwright/test";
import { randomUUID } from "node:crypto";

export async function checkPages(page:Page,status:number,href?:string) {
  for (const suffix of ["","/equipe","/configuracoes","/cardapio","/mesas"]) {
    const result = await page.goto("/gestao"+suffix);
    expect(result?.status()).toBe(status);
    if (status===403) {
      expect(result?.headers()["cache-control"]).toContain("no-store");
      await expect(page.getByText("Acesso negado")).toBeVisible();
      await expect(page.getByRole("link")).toHaveAttribute("href",href!);
      await expect(page.locator("body")).not.toContainText(/Unidade|@example/);
    }
    await fits(page);
  }
}

export async function deniedStore(api:APIRequestContext,origin:string,status:number,code="FORBIDDEN") {
  const settings={serviceFeePercentage:"10.00",businessDayStart:"05:00",pizzaPricingRule:"HIGHEST_PRICE",
    allowWaiterCloseOrder:false,version:0};
  const requests:[string,string,object?][]=[["GET","settings"],["PUT","settings",settings]];
  for (const [root,input] of Object.entries({
    team:{name:"Ana",role:"WAITER",email:"ana@example.test"},tables:{label:"A",capacity:2},
    products:{categoryId:randomUUID(),name:"Suco",price:"1.00",destination:"BAR"},categories:{name:"Bebidas"},
  })) {
    const path=root+"/"+randomUUID();
    requests.push(["GET",root],["GET",path],["POST",root,root==="team"?{...input,temporaryPassword:randomUUID()}:input],
      ["PUT",path,{...input,version:0}],["PATCH",path+"/status",{version:0,active:false}]);
  }
  for(const [collection,data] of Object.entries({sizes:{name:"M",maxFlavors:2},flavors:{name:"A",prices:[]},options:{name:"B",prices:[]}})){
    const root="products/"+randomUUID()+"/"+collection, path=root+"/"+randomUUID();
    requests.push(["GET",root],["GET",path],["POST",root,collection==="options"?{...data,kind:"ADDON"}:data],
      ["PUT",path,{...data,version:0}],["PATCH",path+"/status",{version:0,active:false}]);
  }
  expect(requests).toHaveLength(37);
  for (const [method,path,data] of requests) {
    const result=await api.fetch("/api/store/"+path,{method,data,headers:{Origin:origin}});
    expect(result.status(),path).toBe(status);
    if (status===403) expect((await result.json()).code).toBe(code);
  }
}

async function fits(page:Page) {
  expect(await page.evaluate(() => document.documentElement.scrollWidth<=innerWidth &&
    Array.from(document.querySelectorAll("dialog[open]")).every(d=>d.scrollWidth<=d.clientWidth))).toBe(true);
}

export async function manage(page:Page,origin:string,width:number) {
  const dialog=page.getByRole("dialog");
  const button=(name:string)=>page.getByRole("button",{name,exact:true});
  const save=async()=>{
    await button("Salvar").click();
    await expect(dialog).toHaveCount(0);
    await expect(page.getByText("Dados salvos.")).toBeVisible();
  };
  const add=button("Cadastrar mesa");
  await add.click();
  await expect(dialog.getByLabel("Identificação")).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(add).toBeFocused();
  await add.click();
  await dialog.getByLabel("Identificação").fill("A".repeat(50));
  await dialog.getByLabel("Capacidade").fill("4");
  await save();
  await expect(page.getByText("A".repeat(50))).toBeVisible();
  await fits(page);
  await button("Editar").click();
  const api=page.context().request;
  const table=(await (await api.get("/api/store/tables")).json()).items[0];
  const headers={Origin:origin};
  const url="/api/store/tables/"+table.id;
  for (const data of ['{"label":"X","capacity":1,"version":0.0}','{"label":"X","label":"Y","capacity":1,"version":0}']) {
    expect((await api.put(url,{data,headers:{...headers,"Content-Type":"application/json"}})).status()).toBe(400);
  }
  expect((await api.put(url,{headers,data:{label:"B",capacity:4,version:0}})).status()).toBe(200);
  await button("Salvar").click();
  await expect(dialog.getByRole("alert")).toContainText("Outra pessoa");
  await button("Recarregar dados").click();
  await expect(page.getByText("B",{exact:true})).toBeVisible();
  await button("Desativar").click();
  await button("Confirmar").click();
  await expect(page.getByText("Inativo",{exact:true})).toBeVisible();
  if(width<1024){
    const menu=button("Abrir menu");
    await menu.click();
    await expect(dialog.getByRole("button",{name:"Fechar"})).toBeFocused();
    await page.keyboard.press("Escape");
    await expect(menu).toBeFocused();
    await menu.click();
  }
  await page.getByRole("link",{name:"Visão geral"}).click();
  await page.getByRole("navigation",{name:"Gestão da loja"}).getByRole("link",{name:/Configurações/}).click();
  await button("Editar configurações").click();
  await dialog.getByLabel("Taxa de serviço (%)").fill("12,5");
  await save();
  await expect(page.getByText("12,50%")).toBeVisible();
  await page.goto("/gestao/cardapio");
  await button("Cadastrar categoria").click();
  await dialog.getByLabel("Nome").fill("Bebidas");
  await save();
  await button("Cadastrar produto").click();
  await dialog.getByLabel("Nome").fill("Suco");
  await dialog.getByLabel("Categoria").selectOption({label:"Bebidas"});
  await dialog.getByLabel("Preço (R$)").fill("12,501");
  await button("Salvar").click();
  await expect(dialog.getByLabel("Preço (R$)")).toBeFocused();
  await dialog.getByLabel("Preço (R$)").fill("12,50");
  await fits(page);
  await save();
  await expect(page.getByText("R$ 12,50")).toBeVisible();
  await button("Cadastrar produto").click();
  await dialog.getByLabel("Nome").fill("ZZ Pizza especial");
  await dialog.getByLabel("Categoria").selectOption({label:"Bebidas"});
  await dialog.getByLabel("Tipo").selectOption("PIZZA");
  await expect(dialog.getByLabel("Preço (R$)")).toHaveCount(0);
  await save();
  await button("Configurar pizza").click();
  await button("Cadastrar tamanho").click();
  const editor=page.locator("dialog[open] dialog[open]");
  await editor.getByLabel("Nome").fill("Família");
  await editor.getByLabel("Máximo de sabores").selectOption("4");
  await editor.getByRole("button",{name:"Salvar"}).click();
  await expect(editor).toHaveCount(0);
  await button("Sabores").click();
  await button("Cadastrar sabor").click();
  await editor.getByLabel("Nome").fill("Marguerita");
  await editor.getByLabel("Preço · Família").fill("42,5");
  await fits(page);
  await editor.getByRole("button",{name:"Salvar"}).click();
  await expect(editor).toHaveCount(0);
  await expect(dialog.getByText("Disponível para venda")).toBeVisible();
  await button("Bordas e adicionais").click();
  await button("Cadastrar opção").click();
  await editor.getByLabel("Nome").fill("Orégano");
  await editor.getByLabel("Tipo").selectOption("ADDON");
  await editor.getByLabel("Preço · Família").fill("0");
  await editor.getByRole("button",{name:"Salvar"}).click();
  await expect(editor).toHaveCount(0);
  await expect(dialog.getByText("Orégano")).toBeVisible();
  await fits(page);
  await page.keyboard.press("Escape");
  await expect(dialog).toHaveCount(0);
  await page.getByRole("row").filter({hasText:"ZZ Pizza especial"}).getByRole("button",{name:"Desativar"}).click();
  await button("Confirmar").click();
  await expect(dialog).toHaveCount(0);
  await fits(page);
  await page.goto("/gestao/equipe");
  await button("Cadastrar integrante").click();
  await dialog.getByLabel("Nome").fill("Maria");
  await dialog.getByLabel("E-mail").fill("maria"+width+"@example.test");
  await dialog.getByLabel("Perfil").selectOption("MANAGER");
  const initial=randomUUID();
  await dialog.getByLabel("Senha temporária").fill(initial);
  await save();
  await expect(page.getByRole("rowheader",{name:"Maria",exact:true})).toBeVisible();
  const profile=await page.context().browser()!.newContext({baseURL:origin,viewport:{width,height:800}});
  const email="maria"+width+"@example.test";
  const fresh=randomUUID();
  const login=async(password:string)=>profile.request.post("/api/auth/login",{headers,data:{email,password}});
  expect((await login(initial)).status()).toBe(200);
  const client=await profile.newPage();
  await client.goto("/gestao/equipe");
  await expect(client).toHaveURL(/alterar-senha$/);
  await client.getByLabel("Senha atual",{exact:true}).fill(initial);
  await client.getByLabel("Nova senha",{exact:true}).fill(fresh);
  await client.getByText("Salvar nova senha").click();
  await expect(client.getByRole("status")).toContainText("Senha alterada");
  expect((await login(fresh)).status()).toBe(200);
  await client.goto("/inicio");
  await expect(client).toHaveURL(/gestao$/);
  const settings=await (await profile.request.get("/api/store/settings")).json();
  const {serviceFeePercentage,pizzaPricingRule,allowWaiterCloseOrder,businessDayStart,version}=settings;
  expect((await profile.request.put("/api/store/settings",{headers,data:{
    serviceFeePercentage,pizzaPricingRule,allowWaiterCloseOrder,businessDayStart,version,
  }})).status()).toBe(403);
  await client.goto("/gestao/equipe");
  await expect(client.getByText("Nenhum cadastro nesta página.")).toBeVisible();
  await fits(page);
  await button("Editar").click();
  await dialog.getByLabel("Perfil").selectOption("WAITER");
  await button("Salvar").click();
  await expect(dialog).toContainText("encerrará todas as sessões");
  await button("Confirmar").click();
  await expect(page.getByText("Garçom")).toBeVisible();
  expect((await profile.request.get("/api/auth/me")).status()).toBe(401);
  await profile.close();
  let attempts=0;
  await page.route("**/api/store/team",async route=>{attempts++; await route.abort();});
  await button("Cadastrar integrante").click();
  await dialog.getByLabel("Nome").fill("José");
  await dialog.getByLabel("E-mail").fill("j@example.test");
  await dialog.getByLabel("Senha temporária").fill(randomUUID());
  await button("Salvar").click();
  await expect(dialog.getByRole("alert")).toContainText("Resultado incerto");
  expect((await dialog.getByLabel("Senha temporária").inputValue()).length).toBe(0);
  await button("Recarregar dados").click();
  expect(attempts).toBe(1);
  await page.goto("/gestao");
}
