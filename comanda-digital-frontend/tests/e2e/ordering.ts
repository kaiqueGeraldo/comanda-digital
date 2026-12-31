import { test, expect, type Page, type Browser, type APIRequestContext } from "@playwright/test";
import { execFileSync } from "node:child_process";
import { randomUUID } from "node:crypto";

export async function matrix(api:APIRequestContext,origin:string,role:string) {
  const id=randomUUID(), order="/orders/"+id;
  const s="s",k="k",c="c",both="sc";
  const shifts="/cash-register/shifts",shift=shifts+"/"+id;
  const zero="0.00",amounts={CASH:zero,PIX:zero,CREDIT_CARD:zero,DEBIT_CARD:zero};
  const expectedTotals={paymentCount:0,movementCount:0,depositAmount:zero,withdrawalAmount:zero,
    cashAppliedAmount:zero,expectedAmounts:amounts};
  const close={version:0,expectedTotals,countedAmounts:amounts};
  const scope:Record<string,string>={manager:"sckg",owner:"sckg",waiter:s,kitchen:k,cashier:c,admin:""};
  const routes:[string,string,object?][]=[
    ["/reports/summary","g"],["/reports/products","g"],["/reports/shifts","g"],["/reports/orders","g"],["/reports/cancellations","g"],
    ["/cancellations","g"],[order+"/transfers",s,{version:0,fromTableId:id,toTableId:randomUUID(),expectedFromLabel:"01",expectedToLabel:"12"}],
    ["/orders/items/"+id+"/cancellations",s,{orderId:id,orderVersion:0,itemVersion:0,quantity:1,reason:"Teste",deliveredException:false}],
    ["/cancellations/"+id+"/decision","g",{orderId:id,itemId:id,orderVersion:0,itemVersion:0,version:0,decision:"APPROVE"}],
    ["/orders",both],[order,both],["/orders/products",s],["/orders/pizzas?ids="+id,s],["/orders/categories",s],["/orders/tables",s],
    ["/orders/ready-items",s],["/kitchen/items",k],["/orders",s,{serviceType:"TABLE",tableId:id}],
    [order+"/closing",both,{version:0}],[order+"/reopen",both,{version:0}],[order+"/cancel",s,{version:0,reason:"Teste"}],
    [order+"/batches",s,{version:0,items:[{productId:id,quantity:1,expectedUnitPrice:"1.00"}]}],
    [shifts+"/current",c],[shift,c],[shifts,c,{openingFloat:zero}],
    [shift+"/movements",c,{type:"DEPOSIT",amount:"1.00",reason:"Reserva"}],[shift+"/close",c,close],
    [order+"/payments",c,{version:0,receivedAmount:"1.00",method:"PIX",shiftId:id}],
    ["/orders/items/"+id+"/deliver",s,{version:2}],["/kitchen/items/"+id+"/advance",k,{version:0,productionStatus:"READY"}],
  ];
  expect((await api.get("/gestao/relatorios")).status()).toBe(scope[role].includes("g")?200:403);
  for(const [url,group,data] of routes) {
    const res=await api.fetch("/api"+url,{method:data?"POST":"GET",data,headers:{Origin:origin,"Idempotency-Key":randomUUID()}});
    const allowed=[...group].some(g=>scope[role].includes(g));
    const success=url===shifts?201:data||url===order||url===shift?404:200;
    expect(res.status(),role+" "+url).toBe(allowed?success:403);
    expect(res.headers()["cache-control"]).toContain("no-store");
    if(allowed&&url===shifts) {
      const {shiftId}=await res.json();
      const closed=await api.post("/api"+shifts+"/"+shiftId+"/close",{
        data:close,headers:{Origin:origin,"Idempotency-Key":randomUUID()}});
      expect(closed.status(),role+" fecha o turno da matriz").toBe(200);
    }
  }
}

export async function ordering(browser:Browser,origin:string,password:string,owner:APIRequestContext) {
  const headers={Origin:origin};
  const session=async(role:string,width:number)=>{
    const context=await browser.newContext({baseURL:origin,viewport:{width,height:880}});
    expect((await context.request.post("/api/auth/login",{headers,data:{email:role+"@example.test",password}})).status()).toBe(200);
    const page=await context.newPage();
    if (role==="kitchen") await page.addInitScript(()=>{
      let pulses=0;
      const start=OscillatorNode.prototype.start;
      OscillatorNode.prototype.start=function(when?:number) {
        start.call(this,when);
        pulses++;
      };
      Object.assign(window,{pulses:()=>pulses});
      const Native=EventSource;
      let last="", beforeCut="", blocked=false, interrupt:(()=>void)|undefined;
      window.EventSource=class extends Native {
        constructor(url:string|URL,options?:EventSourceInit) {
          super(url,options);
          interrupt=()=>{this.close();this.dispatchEvent(new Event("error"));};
          last=String(url);
          if(blocked) {
            this.close();
            queueMicrotask(()=>this.dispatchEvent(new Event("error")));
          }
        }
      };
      Object.assign(window,{
        cut:()=>{beforeCut=last;blocked=true;interrupt?.();},
        resumeChannel:()=>{blocked=false;window.dispatchEvent(new Event("online"));},
        replacedChannel:()=>!!beforeCut && !!last && last!==beforeCut,
      });
    });
    await page.goto("/inicio");
    return page;
  };
  for(const label of ["01","02","03","04"]){
    expect((await owner.post("/api/store/tables",{headers,data:{label,capacity:4}})).status()).toBe(201);
  }
  const floor=await session("waiter",360), kitchen=await session("kitchen",820), till=await session("cashier",1280);
  for(const page of [till,floor,kitchen]) page.setDefaultTimeout(20000);
  const click=(page:Page,name:string)=>page.getByRole("button",{name,exact:true}).click();
  const confirm=(page:Page)=>page.locator("dialog[open]").filter({hasText:"Confirmar"}).getByRole("button",{name:"Confirmar",exact:true}).click();
  const fits=async(page:Page)=>expect(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth &&
    Array.from(document.querySelectorAll("dialog[open],.scroll")).every(el=>el.scrollWidth<=el.clientWidth))).toBe(true);
  const capture=async(page:Page,name:string)=>{
    await fits(page);
    await page.screenshot({path:test.info().outputPath(name+".png")});
  };
  await click(till,"Abrir turno");
  await till.getByLabel("Fundo de troco").fill("100");
  await click(till,"Revisar");
  await confirm(till);
  await expect(till.getByText(/Turno aberto/)).toBeVisible();
  const {shift:{shiftId}}=await (await owner.get("/api/cash-register/shifts/current")).json();
  const {serviceFeePercentage}=await (await owner.get("/api/store/settings")).json();
  const printBoth=async(title:string,adjusted=false,device=till)=>{
    console.log("CD-007 · impressão de "+title);
    for(const format of ["thermal-80mm","a4-doc"]) {
      await device.getByLabel("Formato de impressão").selectOption(format);
      await device.evaluate(()=>{
        window.print=()=>{
          const paper=document.querySelector(".paper")!.cloneNode(true);
          document.body.appendChild(paper);
        };
      });
      const button=device.getByRole("button",{name:"Imprimir "+title});
      await button.click();
      await expect(button).toBeFocused();
      await device.emulateMedia({media:"print"});
      const paper=device.locator(".paper."+format);
      await expect(paper).toBeVisible();
      await expect(paper).toContainText(title,{ignoreCase:true});
      if(adjusted){
        await expect(paper).toContainText("Cancelada 1");
        await expect(paper).toContainText("Aprovado");
        await expect(paper).not.toContainText("Motivo interno");
      }
      await expect(device.locator(".top")).toBeHidden();
      await expect(device.locator(".reports")).toBeHidden();
      await expect(paper.locator("button,select,input")).toHaveCount(0);
      await expect(paper).not.toContainText("Motivo interno");
      expect(await paper.evaluate(el=>el.scrollWidth<=el.clientWidth)).toBe(true);
      const pdf=await device.pdf({preferCSSPageSize:true,...(format==="thermal-80mm"?{width:"80mm",height:"250mm"}:{format:"A4"})});
      expect(pdf.byteLength).toBeGreaterThan(1000);
      await device.evaluate(()=>document.querySelector(".paper")!.remove());
      await device.emulateMedia({media:"screen"});
    }
  };
  const first=floor.getByRole("button",{name:/Mesa 01.*Livre/});
  await expect(first).toBeVisible();
  await capture(floor,"mesas");
  expect(await floor.locator(".listing .tabs").evaluate(el=>el.scrollWidth<=el.clientWidth)).toBe(true);
  await first.click();
  await confirm(floor);
  await click(floor,"Comanda");
  const close=floor.getByRole("button",{name:"Encerrar sem consumo"});
  await close.click();
  const reason=floor.getByLabel("Motivo do encerramento");
  await expect(reason).toBeFocused();
  await floor.keyboard.press("Escape");
  await expect(close).toBeFocused();
  await close.click();
  await reason.fill("Cliente mudou de mesa");
  await click(floor,"Continuar");
  await confirm(floor);
  await expect(first).toBeVisible();
  const cart=floor.getByRole("button",{name:/Ver carrinho/});
  await click(floor,"Balcão");
  await click(floor,"Novo balcão");
  await floor.getByLabel("Nome ou senha de retirada").fill("B12");
  await click(floor,"Abrir balcão");
  await expect(floor.getByRole("dialog").getByText("Voltar")).toBeFocused();
  await floor.keyboard.press("Escape");
  await expect(floor.getByRole("button",{name:"Abrir balcão"})).toBeFocused();
  await click(floor,"Abrir balcão");
  await confirm(floor);
  const search=floor.getByRole("searchbox",{name:"Buscar no cardápio"});
  await search.fill("café");
  await expect(floor.getByRole("button",{name:/Suco/})).toHaveCount(0);
  await search.fill("su");
  await floor.getByRole("button",{name:/Suco/}).click();
  await capture(floor,"cardapio");
  await cart.click();
  await floor.keyboard.press("Escape");
  await expect(cart).toBeFocused();
  await cart.click();
  await floor.getByLabel("Observação").fill("Sem gelo");
  await capture(floor,"carrinho");
  await floor.reload();
  await cart.click();
  await expect(floor.getByLabel("Observação")).toHaveValue("Sem gelo");
  await fits(floor);
  const p=(await (await owner.get("/api/store/products")).json()).items.find((row:{name:string})=>row.name==="Suco");
  expect((await owner.put("/api/store/products/"+p.id,{headers,data:{
    version:p.version,categoryId:p.categoryId,name:p.name,destination:p.destination,price:"13.50",
  }})).status()).toBe(200);
  await click(floor,"Enviar pedido");
  await confirm(floor);
  await cart.click();
  await expect(floor.getByText(/Novo total/)).toContainText("13,50");
  await click(floor,"Confirmar novos preços");
  await floor.route("**/batches",async route=>{
    const result=await route.fetch();
    expect(result.status()).toBe(201);
    await route.abort();
  },{times:1});
  await click(floor,"Enviar pedido");
  await confirm(floor);
  await expect(floor.getByText(/Resultado incerto/)).toBeVisible();
  await floor.reload();
  await click(floor,"Verificar envio");
  await expect(floor.getByText("Enviado",{exact:true})).toBeVisible();
  await expect(kitchen.getByText("Sem gelo")).toBeVisible();
  await expect(kitchen.locator("body")).not.toContainText(/R\$|subtotal/i);
  await capture(kitchen,"cozinha");
  await click(till,"Balcão");
  await till.getByRole("searchbox").fill("B12");
  await till.getByRole("button",{name:/B12.*13,50/}).click();
  await till.getByRole("radio",{name:"Pix"}).check();
  await till.getByLabel("Sem serviço").check();
  await till.getByLabel("Valor recebido").fill("13,50");
  for(const width of [360,820,1280]){
    await till.setViewportSize({width,height:800});
    await capture(till,"caixa-"+width);
  }
  await click(till,"Quitar comanda");
  await till.route("**/payments",async route=>{await route.fetch();await route.abort();},{times:1});
  await confirm(till);
  await expect(till.getByText(/Resultado incerto/)).toBeVisible();
  await till.reload();
  await click(till,"Verificar pagamento");
  await expect(till.getByText(/Comprovante/)).toBeVisible();
  await expect(till.getByText(/Pix · R/)).toBeVisible();
  await click(kitchen,"Iniciar preparo");
  await click(kitchen,"Marcar como pronto");
  await click(floor,"Voltar");
  await click(floor,"Prontos");
  await click(floor,"Marcar como entregue");
  await expect(floor.getByText("Nenhum resultado.")).toBeVisible();
  const pages=[floor,kitchen,till];
  let reads=0, kitchenReads=0, attempts=0;
  const readTimes:number[]=[];
  for(const page of pages) {
    await expect(page.locator(".sync")).toHaveText(/Conectado/);
    page.on("request",r=>{
      const path=new URL(r.url()).pathname;
      if(page===kitchen && path==="/api/events/tickets") attempts++;
      if(r.method()==="GET" && /^\/api\/(orders|kitchen|cash-register)/.test(path)) {
        reads++;
        if(page===kitchen) { kitchenReads++; readTimes.push(Date.now()); }
      }
    });
  }
  await floor.waitForTimeout(600);
  reads=0;
  await floor.waitForTimeout(15000);
  expect(reads).toBe(0);

  for(const [name,price,destination] of [["Café","6.00","BAR"],["Sanduíche","18.00","KITCHEN"]])
    expect((await owner.post("/api/store/products",{headers,data:{name,price,destination,categoryId:p.categoryId}})).status()).toBe(201);
  async function create(path:string,data:object){
    const response=await owner.post("/api/store/products"+path,{headers,data});
    expect(response.status()).toBe(201);
    return (await response.json()).id as string;
  }
  const pizza=await create("",{name:"Pizza da casa",type:"PIZZA",destination:"KITCHEN",categoryId:p.categoryId});
  const sizeId=await create("/"+pizza+"/sizes",{name:"Grande",maxFlavors:4});
  const small=await create("/"+pizza+"/sizes",{name:"Pequena",maxFlavors:1});
  const part=async(name:string,price:string,kind?:string)=>create("/"+pizza+(kind?"/options":"/flavors"),
    {name,...(kind?{kind}:{}),prices:[{sizeId,price},...(name==="Calabresa"?[{sizeId:small,price:"35.00"}]:[])]});
  const flavorIds=[await part("Calabresa","50.00"),await part("Portuguesa","60.00")];
  const crustId=await part("Catupiry","8.00","CRUST"),addonIds=[await part("Bacon","4.00","ADDON")];
  await click(till,"Voltar");
  await click(till,"Todas");
  await till.getByRole("searchbox").fill("");
  await click(floor,"Mesas");
  await first.click();
  await confirm(floor);
  const fast={timeout:3000};
  await expect(till.locator(".summary").filter({hasText:"Mesa 01"})).toBeVisible(fast);
  await click(kitchen,"Ativar som");
  await expect(kitchen.getByText("Som ativo")).toBeVisible();
  await click(floor,"Adicionar Café");
  await click(floor,"Adicionar Café");
  const mount=floor.getByRole("button",{name:"Montar pizza"});
  await mount.click();
  await floor.keyboard.press("Escape");
  await expect(mount).toBeFocused();
  await mount.click();
  await floor.getByRole("radio",{name:/Grande/}).check();
  await floor.getByRole("checkbox",{name:/Calabresa/}).check();
  floor.once("dialog",dialog=>dialog.accept());
  await floor.getByRole("radio",{name:/Pequena/}).check();
  await expect(floor.getByRole("checkbox",{name:/Calabresa/})).not.toBeChecked();
  await floor.getByRole("radio",{name:/Grande/}).check();
  await floor.getByRole("checkbox",{name:/Calabresa/}).check();
  await floor.getByLabel("Buscar sabores").fill("Portu");
  await floor.getByRole("checkbox",{name:/Portuguesa/}).check();
  await floor.getByRole("radio",{name:/Catupiry/}).check();
  await floor.getByRole("checkbox",{name:/Bacon/}).check();
  await floor.getByLabel("Quantidade").fill("2");
  await expect(floor.getByRole("dialog")).toContainText("144,00");
  for (const width of [1280,820,360]) {
    await floor.setViewportSize({width,height:880});
    await capture(floor,"pizza-"+width);
  }
  await click(floor,"Adicionar ao carrinho");
  await floor.reload();
  await expect(cart).toContainText("156,00");
  await cart.click();
  await click(floor,"Enviar pedido");
  await confirm(floor);
  await expect(kitchen.locator(".production.new")).toHaveCount(2,fast);
  await expect(till.locator(".summary")).toContainText("156,00",fast);
  await expect(kitchen.locator(".production").filter({hasText:"Calabresa"})).toContainText("½ Portuguesa");
  await expect(kitchen.locator("body")).not.toContainText(/R\$|subtotal/i);
  expect(await kitchen.evaluate(()=>Reflect.get(window,"pulses")())).toBe(1);
  for(const width of [360,820,1280]) {
    await kitchen.setViewportSize({width,height:880});
    await capture(kitchen,"cozinha-ao-vivo-"+width);
    await expect(kitchen.locator(".top .sync")).toHaveCount(1);
  }
  await till.locator(".summary").click();
  await till.getByRole("radio",{name:"Pix"}).check();
  await till.getByLabel("Sem serviço").check();
  await till.getByLabel("Valor recebido").fill("156");
  await click(till,"Dividir saldo");
  await till.getByLabel("Pessoas").fill("3");
  await printBoth("pré-conta");
  await expect(till.getByLabel("Valor recebido")).toHaveValue("156");
  await click(floor,"Voltar");
  for (const n of [1,2]) {
    await kitchen.getByRole("button",{name:"Iniciar preparo"}).first().click();
    await click(kitchen,"Marcar como pronto");
    await expect(floor.locator(".floor-nav b")).toHaveText(String(n),fast);
  }
  await click(floor,"Prontos");
  await floor.getByRole("button",{name:"Marcar como entregue"}).first().click();
  await expect(floor.getByRole("button",{name:"Marcar como entregue"})).toHaveCount(1,fast);
  await click(floor,"Marcar como entregue");
  await expect(floor.getByRole("button",{name:"Marcar como entregue"})).toHaveCount(0,fast);
  await click(floor,"Mesas");
  await floor.getByRole("button",{name:/Mesa 01.*Ocupada/}).click();
  await click(floor,"Comanda");
  await click(till,"Quitar comanda");
  await click(floor,"Solicitar conta");
  await confirm(floor);
  const modal=till.getByRole("dialog");
  await expect(modal.getByText("Confirmar",{exact:true})).toBeDisabled(fast);
  await expect(modal.getByText(/A comanda mudou/)).toBeVisible(fast);
  await till.keyboard.press("Escape");
  await expect(till.getByText("Reabrir comanda")).toBeVisible(fast);
  await click(floor,"Voltar");
  await click(till,"Quitar comanda");
  await confirm(till);
  await expect(first).toBeVisible(fast);

  const command=async(path:string,data:object)=>{
    const result=await owner.post("/api/orders"+path,{headers:{...headers,"Idempotency-Key":randomUUID()},data});
    expect(result.status()).toBe(201);
    return result.json();
  };
  const counter=await command("",{serviceType:"COUNTER",customerLabel:"SSE-05"});
  await click(floor,"Balcão");
  await floor.getByRole("button",{name:/SSE-05/}).click();
  await click(floor,"Adicionar Suco");
  await cart.click();
  const notes=floor.getByLabel("Observação");
  await notes.fill("Sem gelo");
  await notes.press("ArrowLeft");
  readTimes.length=0;
  kitchenReads=0;
  await kitchen.evaluate(()=>Reflect.get(window,"cut")());
  await command("/"+counter.orderId+"/batches",{version:0,items:[{productId:pizza,quantity:1,expectedUnitPrice:"72.00",
    pizza:{sizeId,flavorIds,crustId,addonIds,expectedPricingRule:"HIGHEST_PRICE"}}]});
  await expect(floor.getByText("Revisei a comanda")).toBeVisible(fast);
  await expect(notes).toBeFocused();
  expect(await notes.evaluate(el=>(el as HTMLInputElement).selectionStart)).toBe(7);
  await command("/"+counter.orderId+"/payments",{version:1,method:"PIX",receivedAmount:"72.00",shiftId,applyServiceFee:false,expectedServiceFeePercentage:serviceFeePercentage});
  await expect(floor.getByText(/Rascunho preservado/)).toBeVisible(fast);
  await expect(notes).toHaveValue("Sem gelo");
  await expect(floor.getByText("Enviar pedido")).toBeDisabled();
  await click(floor,"Descartar rascunho");
  await expect(kitchen.getByText(/SSE-05/)).toBeVisible({timeout:6200});
  await expect(kitchen.locator(".production.new")).toHaveCount(0);
  await expect.poll(()=>kitchenReads,{timeout:12500}).toBeGreaterThanOrEqual(3);
  for (const n of [1,2]) expect(readTimes[n]-readTimes[n-1]).toBeGreaterThanOrEqual(4500);
  const beforeResume=kitchenReads;
  await kitchen.evaluate(()=>Reflect.get(window,"resumeChannel")());
  await expect(kitchen.locator(".sync")).toHaveText(/Conectado/,fast);
  expect(await kitchen.evaluate(()=>Reflect.get(window,"replacedChannel")())).toBe(true);
  await expect.poll(()=>kitchenReads,fast).toBeGreaterThan(beforeResume);
  await kitchen.waitForTimeout(500);
  kitchenReads=0;
  await kitchen.waitForTimeout(5500);
  expect(kitchenReads).toBe(0);
  if (!/^cd002-test-[a-f0-9]{32}$/.test(process.env.COMPOSE_PROJECT_NAME ?? "")) throw new Error("Exige Compose descartável");
  execFileSync("docker",["restart","--time","45",process.env.CD_API_ID!],{stdio:"ignore"});
  await expect(kitchen.locator(".sync")).not.toHaveText(/Conectado/);
  await expect.poll(async()=>fetch("http://127.0.0.1:"+process.env.CD_API_PORT+"/health",{signal:AbortSignal.timeout(4000)}).then(r=>r.status).catch(()=>0),{timeout:180000}).toBe(200);
  await expect(kitchen.locator(".sync")).toHaveText(/Conectado/,{timeout:90000});
  await expect(kitchen.getByText(/SSE-05/)).toBeVisible();
  await expect(kitchen.locator(".production.new")).toHaveCount(0);
  expect(await kitchen.evaluate(()=>Reflect.get(window,"pulses")())).toBe(1);
  await click(till,"Voltar");
  const manager=await session("manager",360);
  manager.setDefaultTimeout(20000);
  console.log("CD-008 · transferência, pausa, retomada e decisão");
  await manager.goto("/gestao/cancelamentos");
  await expect(manager.locator(".sync")).toHaveText(/Conectado/);
  await floor.goto("/salao");
  const tableId=(await (await owner.get("/api/orders/tables?state=FREE")).json()).items.find((t:{label:string})=>t.label==="01").tableId;
  expect((await owner.post("/api/store/tables",{headers,data:{label:"12",capacity:4}})).status()).toBe(201);
  const drink=await owner.post("/api/store/products",{headers,data:{name:"Refrigerante",categoryId:p.categoryId,price:"6.00",destination:"BAR"}});
  expect(drink.status()).toBe(201);
  const opened=await command("",{serviceType:"TABLE",tableId});
  await command("/"+opened.orderId+"/batches",{version:0,items:[{productId:(await drink.json()).id,quantity:3,expectedUnitPrice:"6.00"}]});
  const ticket=kitchen.locator(".production").filter({hasText:"Refrigerante"});
  await ticket.getByText("Iniciar preparo").click();
  await floor.getByRole("button",{name:/Mesa 01.*Ocupada/}).click();
  await search.fill("Suco");
  await click(floor,"Adicionar Suco");
  await click(floor,"Comanda");
  await click(floor,"Transferir mesa");
  await floor.getByRole("dialog").getByText(/Mesa 12/).click();
  await confirm(floor);
  await expect(ticket).toContainText("Mesa 12",fast);
  await click(floor,"Cardápio");
  await expect(search).toHaveValue("Suco");
  await expect(cart).toContainText("13,50");
  await cart.click();
  await click(floor,"Descartar rascunho");
  await click(floor,"Comanda");
  await till.goto("/caixa");
  await till.locator(".summary").filter({hasText:"Mesa 12"}).click();
  for(const reject of [true,false]){
    await click(floor,"Cancelar item");
    await floor.getByLabel("Motivo do cancelamento").fill("Motivo interno "+ "A".repeat(220));
    await click(floor,"Continuar");
    await confirm(floor);
    await expect(ticket).toContainText("CANCELAMENTO SOLICITADO",fast);
    await expect(ticket.getByText("Marcar como pronto")).toBeDisabled();
    await expect(till.getByText(/Recebimento suspenso/)).toBeVisible(fast);
    await expect(till.locator(".financial")).toContainText("18,00");
    await expect(manager.locator(".request")).toContainText("Refrigerante",fast);
    for(const width of [360,820,1280]){
      await manager.setViewportSize({width,height:880});
      await fits(manager);
    }
    if(reject){
      await click(manager,"Rejeitar");
      await manager.getByLabel("Motivo da rejeição").fill("Revisar");
      await click(manager,"Continuar");
    }else await click(manager,"Aprovar");
    await confirm(manager);
    await expect(ticket.getByText("Marcar como pronto")).toBeEnabled(fast);
    await expect(ticket).toContainText(reject?"3 ×":"2 ×");
  }
  await click(manager,"Histórico");
  await expect(manager.locator(".request")).toHaveCount(2);
  await expect(till.locator(".financial")).toContainText("12,00",fast);
  await printBoth("pré-conta",true);
  await ticket.getByText("Marcar como pronto").click();
  await till.getByLabel("Sem serviço").check();
  await till.getByLabel("Pix",{exact:true}).check();
  await till.getByLabel("Valor recebido").fill("12");
  await click(till,"Quitar comanda");
  await confirm(till);
  await expect(till.getByText(/Comprovante/)).toBeVisible();
  await click(till,"Voltar");
  console.log("CD-007 · recebimento misto");
  await manager.goto("/caixa");
  const settings=await (await owner.get("/api/store/settings")).json();
  const {pizzaPricingRule,businessDayStart,version}=settings;
  expect((await owner.put("/api/store/settings",{headers,data:{pizzaPricingRule,businessDayStart,version,
    serviceFeePercentage:"10.00",allowWaiterCloseOrder:true}})).status()).toBe(200);
  const mixed=await command("",{serviceType:"COUNTER",customerLabel:"Misto"});
  await command("/"+mixed.orderId+"/batches",{version:0,items:[{productId:pizza,quantity:1,expectedUnitPrice:"72.00",
    pizza:{sizeId,flavorIds,crustId,addonIds,expectedPricingRule:"HIGHEST_PRICE"}}]});
  await floor.goto("/salao");
  await click(floor,"Balcão");
  await floor.getByRole("button",{name:/Misto/}).click({timeout:15000});
  await click(floor,"Comanda");
  await click(floor,"Receber");
  const sheet=floor.getByRole("dialog");
  await sheet.getByLabel("Com serviço").check();
  await sheet.getByLabel("Pix").check();
  await sheet.getByLabel("Valor recebido").fill("60");
  await expect(sheet.getByText(/Sangria|Fechar com preparo/)).toHaveCount(0);
  await fits(floor);
  await click(floor,"Registrar parcial");
  await confirm(floor);
  await expect(floor.getByText(/Saldo restante.*19,20/)).toBeVisible();
  await expect(kitchen.locator("body")).not.toContainText(/R\$|subtotal|serviço/i);
  for(const width of [360,820,1280]){
    await manager.setViewportSize({width,height:880});
    await expect(manager.getByText(/Turno aberto/)).toBeVisible();
    await fits(manager);
  }
  await manager.getByRole("button",{name:/Misto/}).click({timeout:15000});
  await manager.getByLabel("Dinheiro",{exact:true}).check();
  await manager.getByLabel("Valor recebido").fill("20");
  await click(manager,"Quitar comanda");
  await confirm(manager);
  await expect(manager.getByText(/Troco R\$ 0,80/)).toBeVisible();
  await click(manager,"Voltar");
  await click(till,"Conferir e fechar");
  console.log("CD-007 · conferência concorrente");
  await expect(till.getByLabel(/Contado em/)).toHaveCount(4);
  for(const field of await till.getByLabel(/Contado em/).all()) await field.fill("0");
  await click(manager,"Suprimento");
  await manager.getByLabel("Valor",{exact:true}).fill("20");
  await manager.getByLabel("Motivo",{exact:true}).fill("Reserva");
  await click(manager,"Revisar");
  await confirm(manager);
  await expect(till.getByText(/Lançamentos alterados/)).toBeVisible(fast);
  await expect(till.getByLabel("Contado em Dinheiro")).toHaveValue("0");
  await click(till,"Revisei os lançamentos");
  await manager.context().close();
  await click(till,"Fechar turno");
  await confirm(till);
  await expect(till.getByRole("button",{name:"Imprimir conferência de turno"})).toBeVisible();
  await printBoth("conferência de turno");
  await till.keyboard.press("Escape");
  const reports=await session("manager",360);
  const connections:string[]=[];
  await reports.goto("about:blank");
  reports.on("request",r=>{if(r.url().includes("/events/"))connections.push(r.resourceType());});
  await reports.goto("/gestao/relatorios");
  await expect(reports.getByText("Vendas fechadas")).toBeVisible();
  for(const width of [360,820,1280]){
    await reports.setViewportSize({width,height:880});
    for(const tab of ["Produtos mais vendidos","Cancelamentos","Turnos","Comandas"]){
      await click(reports,tab);
      await expect(reports.getByText(/Lista consultada em/)).toBeVisible();
      await fits(reports);
    }
  }
  for(const [tab,button,title] of [["Comandas","Ver comanda","pré-conta"],["Turnos","Ver conferência","conferência de turno"]]){
    await click(reports,tab);
    const trigger=reports.getByRole("button",{name:button,exact:true}).first();
    await trigger.focus();
    await reports.keyboard.press("Enter");
    await expect(reports.getByLabel("Formato de impressão")).toBeVisible();
    await printBoth(title,false,reports);
    await reports.keyboard.press("Escape");
    await expect(trigger).toBeFocused();
  }
  expect(connections).toEqual([]);
  await reports.context().close();
  const team=await (await owner.get("/api/store/team")).json();
  const cook=team.items.find((row:{role:string})=>row.role==="KITCHEN");
  expect((await owner.patch("/api/store/team/"+cook.id+"/status",{headers,data:{active:false,version:cook.version}})).status()).toBe(200);
  await expect(kitchen.getByText(/Sessão inválida/)).toBeVisible({timeout:2000});
  await kitchen.waitForTimeout(300);
  const stopped=kitchenReads+attempts;
  await kitchen.waitForTimeout(35000);
  expect(kitchenReads+attempts).toBe(stopped);
  for(const page of pages) {
    await fits(page);
    await page.context().close();
  }
}
