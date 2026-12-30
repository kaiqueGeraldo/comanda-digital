// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { Workstation } from "../src/operations/workstation";
import { assemble } from "../src/operations/pizza";
import { Cart } from "../src/operations/cart";
import { estimate } from "../src/operations/model";
import type { Identity } from "../src/session";

const id="550e8400-e29b-41d4-a716-446655440000";
const user:Identity={id,name:"Ana",email:"ana@test.local",role:"WAITER",tenantId:id,tenantName:"Loja",mustChangePassword:false};
const draft="cd4:"+id+":"+id+":draft:"+id;
const line={productId:id,expectedUnitPrice:"6.00",name:"Café",quantity:2,notes:"Sem açúcar"};
const page=(items:unknown[])=>Response.json({items,size:20,page:0,totalElements:items.length});

beforeEach(()=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;this.dispatchEvent(new Event("close"));};
  sessionStorage.setItem(draft,JSON.stringify({version:0,lines:[line]}));
});
afterEach(()=>{cleanup();sessionStorage.clear();vi.unstubAllGlobals();});

it("libera o salão depois de 403 definitivo na verificação de pagamento",async()=>{
  sessionStorage.removeItem(draft);
  const key=crypto.randomUUID(),path="/orders/"+id+"/payments";
  const slot="cd4:"+id+":"+id+":intent:salao:payments:"+key;
  const body=JSON.stringify({version:1,shiftId:id,method:"PIX",receivedAmount:"1.00"});
  sessionStorage.setItem(slot,JSON.stringify({key,path,body}));
  const api=vi.fn(async(url:string)=>{
    if(url==="/api"+path) return Response.json({code:"FORBIDDEN"},{status:403});
    if(url.endsWith(id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",
      serviceType:"TABLE",status:"OPEN",subtotal:"0.00",version:1,items:[]});
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  render(<Workstation area="salao" user={user}/>);
  fireEvent.click(await screen.findByText("Verificar pagamento"));
  await screen.findByText("Permissão alterada. Confira o pagamento com um responsável antes de cobrar novamente.");
  expect(api).toHaveBeenCalledWith("/api"+path,expect.objectContaining({body,method:"POST",
    headers:expect.objectContaining({"Idempotency-Key":key})}));
  expect(sessionStorage.getItem(slot)).toBeNull();
  expect(screen.queryByText("Verificar pagamento")).toBeNull();
  fireEvent.click(screen.getByText("Voltar"));
  fireEvent.click(screen.getByRole("button",{name:"Balcão"}));
  fireEvent.click(screen.getByText("Novo balcão"));
  expect(screen.getByRole("dialog",{name:"Novo balcão"})).toBeTruthy();
});

async function submit() {
  if(!screen.queryByText("Enviar pedido"))fireEvent.click(await screen.findByText(/Ver carrinho/));
  await waitFor(()=>expect((screen.getByText("Enviar pedido") as HTMLButtonElement).disabled).toBe(false),{timeout:4000});
  fireEvent.click(screen.getByText("Enviar pedido"));
  await screen.findByRole("dialog");
  fireEvent.click(screen.getByText("Confirmar"));
}

it("limita a quantidade na aba e ignora valores negativos em rascunhos antigos",async()=>{
  vi.stubGlobal("fetch",async()=>page([{id,price:"6.00",name:"Café",destination:"BAR"}]));
  render(<Cart storage={draft} version={0} epoch={0} act={vi.fn()} disabled={false} changed={vi.fn()}/>);
  fireEvent.click(screen.getByText(/Ver carrinho/));
  const input=screen.getByLabelText("Quantidade");
  fireEvent.change(input,{target:{value:"-1"}});
  await screen.findByText("Total estimado R$ 0,00");
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines[0].quantity).toBe(0);
  expect(estimate([{...line,quantity:-1,expectedUnitPrice:"0.05"}])).toBe("R$ 0,00");
  fireEvent.change(input,{target:{value:"1000"}});
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines[0].quantity).toBe(999);
});

it("foca a confirmação pendente quando a rede falha no envio do lote",async()=>{
  const api=vi.fn(async(url:string,options:RequestInit)=>{
    if(options.method==="POST") throw new TypeError("Sem conexão");
    if(url.endsWith("/orders/"+id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",
      serviceType:"TABLE",status:"OPEN",subtotal:"0.00",version:0,items:[]});
    if(url.includes("/products?")) return page([{id,price:"6.00",name:"Café",destination:"BAR"}]);
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  render(<Workstation area="salao" user={user}/>);
  await submit();
  await screen.findByText(/Resultado incerto/);
  expect(api).toHaveBeenCalledWith("/api/orders/"+id+"/batches",expect.objectContaining({method:"POST"}));
  const pending=screen.getByText("Aguardando confirmação").parentElement;
  await waitFor(()=>expect(document.activeElement).toBe(pending));
  expect(pending?.contains(screen.getByText("Verificar envio"))).toBe(true);
});

it("preserva o rascunho na disputa, usa nova revisão e nova chave apenas depois de revisar",async()=>{
  let version=0;
  const sent:{key:string;body:string}[]=[];
  const api=vi.fn(async(url:string,options:RequestInit)=>{
    if(options.method==="POST") {
      sent.push({key:new Headers(options.headers).get("Idempotency-Key")!,body:String(options.body)});
      version++;
      return version===1?Response.json({code:"STALE_VERSION",message:"Revise"},{status:409}):Response.json({orderId:id},{status:201});
    }
    if(url.endsWith("/orders/"+id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",serviceType:"TABLE",
      status:"OPEN",subtotal:"0.00",version,items:[]});
    if(url.includes("/products?")) return page([{id,price:"6.00",name:"Café",destination:"BAR"}]);
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  expect(Object.keys(sessionStorage)).toContain(draft);
  render(<Workstation area="salao" user={user}/>);
  await submit();
  const alert=await screen.findByText("Revise");
  await waitFor(()=>expect(document.activeElement).toBe(alert));
  fireEvent.click(screen.getByText(/Ver carrinho/));
  await screen.findByText(/A comanda mudou. Revise/);
  expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(true);
  fireEvent.click(screen.getByText("Revisei a comanda"));
  expect(sent).toHaveLength(1);
  expect((screen.getByLabelText("Observação") as HTMLInputElement).value).toBe(line.notes);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines).toEqual([line]);
  await submit();
  await screen.findByText("Enviado");
  expect(sent[0].key).not.toEqual(sent[1].key);
  expect(JSON.parse(sent[1].body)).toEqual({...JSON.parse(sent[0].body),version:1});
  expect(sessionStorage.getItem(draft)).toBeNull();
  expect(api.mock.calls.some(([url])=>url.includes("ids="+id))).toBe(true);
});

it("revalida 25 produtos em uma consulta e reconfirma o preço do último",async()=>{
  const lines=Array.from({length:25},()=>({...line,productId:crypto.randomUUID()}));
  sessionStorage.setItem(draft,JSON.stringify({version:0,lines}));
  const queries:URLSearchParams[]=[];
  vi.stubGlobal("fetch",async(url:string)=>{
    const query=new URL(url,"http://localhost").searchParams;
    if(!query.has("ids")) return page([]);
    queries.push(query);
    const items=lines.map(({productId},i)=>({id:productId,price:i===24?"7.00":"6.00"}));
    return Response.json({items,page:0,size:50,totalElements:items.length});
  });
  render(<Cart storage={draft} version={0} epoch={0} act={vi.fn()} disabled={false} changed={vi.fn()}/>);
  fireEvent.click(screen.getByText(/Ver carrinho/));
  await screen.findByText("Novo total R$ 302,00");
  expect(queries).toHaveLength(1);
  expect(queries[0].get("size")).toBe("50");
  expect(queries[0].get("ids")?.split(",")).toEqual(lines.map(l=>l.productId));
  expect(screen.queryByText(/Indisponível/)).toBeNull();
  fireEvent.click(screen.getByText("Confirmar novos preços"));
  expect((screen.getByText("Enviar pedido") as HTMLButtonElement).disabled).toBe(false);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines[24].expectedUnitPrice).toBe("7.00");
});

it("não restaura dados de outro usuário e avisa antes de limpar a aba",async()=>{
  const api=vi.fn(async()=>page([]));
  vi.stubGlobal("fetch",api);
  render(<Workstation area="salao" user={{...user,id:"other"}}/>);
  await screen.findByText("Nenhum resultado.");
  expect(screen.queryByText(/Retomar rascunho/)).toBeNull();
  expect(screen.queryByLabelText("Observação")).toBeNull();
  fireEvent.click(screen.getByLabelText("Minha conta"));
  fireEvent.click(screen.getByText("Sair"));
  await screen.findByText(/pendências locais/);
  expect(api.mock.calls).toHaveLength(2);
  expect(api.mock.calls.map(call=>(call as unknown[])[0])).toEqual(["/api/orders/tables?page=0","/api/orders/ready-items?size=1"]);
});

it("preserva o foco da busca ao atualizar e bloqueia a confirmação que ficou obsoleta",async()=>{
  let version=0;
  const api=vi.fn(async(url:string,options:RequestInit)=>{
    if(options.method==="POST") throw new Error("Envio inesperado");
    if(url.endsWith("/orders/"+id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",
      serviceType:"TABLE",status:"OPEN",subtotal:"0.00",version,items:[]});
    if(url.includes("ids=")) return page([{id,price:"6.00",name:"Café",destination:"BAR"}]);
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  render(<Workstation area="salao" user={user}/>);
  const search=await screen.findByRole("searchbox");
  search.focus();
  fireEvent.change(search,{target:{value:"café"}});
  fireEvent(document,new Event("visibilitychange"));
  await waitFor(()=>expect(api.mock.calls.filter(([path])=>path.endsWith("/orders/"+id)).length).toBeGreaterThan(1));
  expect(document.activeElement).toBe(search);
  expect((search as HTMLInputElement).value).toBe("café");
  fireEvent.click(screen.getByText(/Ver carrinho/));
  await waitFor(()=>expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(false));
  fireEvent.click(screen.getByText("Enviar pedido"));
  const confirm=screen.getByText("Confirmar");
  expect(confirm.matches(":disabled")).toBe(false);
  version++;
  fireEvent(document,new Event("visibilitychange"));
  await screen.findByText(/A comanda mudou. Volte/);
  expect(confirm.matches(":disabled")).toBe(true);
  fireEvent.click(confirm);
  expect(api.mock.calls.some(([,options])=>options.method==="POST")).toBe(false);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines).toEqual([line]);
});

function pizzaDraft(){
  const flavorIds=[crypto.randomUUID(),crypto.randomUUID()];
  const product={productId:id,name:"Pizza",destination:"KITCHEN",sizes:[{sizeId:id,name:"M",maxFlavors:2}],
    flavors:flavorIds.map((flavorId,i)=>({flavorId,name:"Sabor "+i,prices:[{sizeId:id,price:"12.00"}]})),options:[]};
  const pizza=assemble(product,{sizeId:id,flavorIds,addonIds:[],expectedPricingRule:"HIGHEST_PRICE"},2,"Sem sal")!;
  sessionStorage.setItem(draft,JSON.stringify({version:0,lines:[pizza]}));
  return product;
}

it("reconfirma a regra no rascunho mesmo sem alteração do preço",async()=>{
  const product=pizzaDraft();
  const api=vi.fn(async()=>Response.json({pizzaPricingRule:"AVERAGE_PRICE",items:[product]}));
  vi.stubGlobal("fetch",api);
  const send=vi.fn();
  render(<Cart storage={draft} version={0} epoch={0} act={send} disabled={false} showMenu={false} changed={vi.fn()}/>);
  fireEvent.click(screen.getByText(/Ver carrinho/));
  const confirm=await screen.findByText("Confirmar novos preços");
  expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(true);
  fireEvent.click(confirm);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines[0].pizza.expectedPricingRule).toBe("AVERAGE_PRICE");
  fireEvent.click(screen.getByText("Enviar pedido"));
  expect(send.mock.calls[0][1].items[0]).toEqual({productId:id,quantity:2,notes:"Sem sal",expectedUnitPrice:"12.00",
    pizza:{sizeId:id,flavorIds:product.flavors.map(f=>f.flavorId),addonIds:[],expectedPricingRule:"AVERAGE_PRICE"}});
  expect(api).toHaveBeenCalledOnce();
});

it("bloqueia pizza restaurada com máximo menor e permite remover",async()=>{
  const product=pizzaDraft();
  product.sizes[0].maxFlavors=1;
  vi.stubGlobal("fetch",async()=>Response.json({pizzaPricingRule:"HIGHEST_PRICE",items:[product]}));
  render(<Cart storage={draft} version={0} epoch={0} act={vi.fn()} disabled={false} showMenu={false} changed={vi.fn()}/>);
  fireEvent.click(screen.getByText(/Ver carrinho/));
  await screen.findByText("Indisponível. Remova ou substitua.");
  expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(true);
  fireEvent.click(screen.getByText("Remover"));
  expect(sessionStorage.getItem(draft)).toBeNull();
});

it("preserva a intenção de pizza após falha sem reprecificar o envio incerto",async()=>{
  pizzaDraft();
  const pizza=JSON.parse(sessionStorage.getItem(draft)!).lines[0].pizza;
  const body=JSON.stringify({version:0,items:[{productId:id,pizza,quantity:2,expectedUnitPrice:"12.00"}]});
  const key=crypto.randomUUID();
  const api=vi.fn(async(url:string,init:RequestInit)=>{
    if(init.method==="POST") throw new Error();
    if(url.endsWith("/orders/"+id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",
      serviceType:"TABLE",status:"OPEN",subtotal:"0.00",version:0,items:[]});
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  const slot="cd4:"+id+":"+id+":intent:salao:batches";
  sessionStorage.setItem(slot,JSON.stringify({key,path:"/orders/"+id+"/batches",body}));
  render(<Workstation area="salao" user={user}/>);
  fireEvent.click(await screen.findByText("Verificar envio"));
  await screen.findByText(/Resultado incerto/);
  expect(api.mock.calls.some(([url])=>url.includes("/orders/pizzas"))).toBe(false);
  expect(api.mock.calls.find(([,init])=>init.method==="POST")?.[1]).toMatchObject({body,headers:{"Idempotency-Key":key}});
  expect(sessionStorage.getItem(slot)).not.toBeNull();
});

it.each([
  ["transfers","Verificar transferência","/orders/"+id+"/transfers",
    {version:1,fromTableId:id,toTableId:crypto.randomUUID(),expectedFromLabel:"01",expectedToLabel:"12"}],
  ["request","Verificar solicitação","/orders/items/"+id+"/cancellations",
    {orderId:id,orderVersion:2,itemVersion:0,quantity:1,reason:"Erro",deliveredException:false}],
  ["decision","Verificar decisão","/cancellations/"+id+"/decision",
    {orderId:id,itemId:id,orderVersion:3,itemVersion:1,version:0,decision:"APPROVE"}],
] as const)("CD-008 recupera %s mesmo após a saída da lista",async(op,label,path,input)=>{
  sessionStorage.clear();
  const area=op==="decision"?"cancelamentos":"salao";
  const key=crypto.randomUUID(),body=JSON.stringify(input);
  const slot="cd4:"+id+":"+id+":intent:"+area+":"+op+":"+key;
  sessionStorage.setItem(slot,JSON.stringify({key,path,body}));
  const api=vi.fn(async(url:string,init:RequestInit)=>{
    if(init.method==="POST") return Response.json({}, {status:op==="decision"?200:201});
    if(url==="/api/orders/"+id) return Response.json({orderId:id,number:"123456789",tableLabel:"12",
      serviceType:"TABLE",status:"CLOSED",subtotal:"0.00",version:4,items:[]});
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  render(<Workstation area={area} user={{...user,role:"MANAGER"}}/>);
  const verify=await screen.findByText(label);
  fireEvent.click(verify);
  fireEvent.click(verify);
  await screen.findByText("Ação confirmada");
  expect(api.mock.calls.filter(([url])=>url==="/api"+path)).toHaveLength(1);
  expect(api).toHaveBeenCalledWith("/api"+path,expect.objectContaining({body,method:"POST",
    headers:expect.objectContaining({"Idempotency-Key":key})}));
  expect(sessionStorage.getItem(slot)).toBeNull();
});
