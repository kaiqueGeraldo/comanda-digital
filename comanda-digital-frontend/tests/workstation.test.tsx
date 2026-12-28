// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { Workstation } from "../src/operations/workstation";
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

async function submit() {
  await waitFor(()=>expect((screen.getByText("Enviar pedido") as HTMLButtonElement).disabled).toBe(false),{timeout:4000});
  fireEvent.click(screen.getByText("Enviar pedido"));
  await screen.findByRole("dialog");
  fireEvent.click(screen.getByText("Confirmar"));
}

it("limita a quantidade na aba e ignora valores negativos em rascunhos antigos",async()=>{
  vi.stubGlobal("fetch",async()=>page([{id,price:"6.00",name:"Café",destination:"BAR"}]));
  render(<Cart storage={draft} version={0} epoch={0} act={vi.fn()} disabled={false} changed={vi.fn()}/>);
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
  await screen.findByText(/A comanda mudou. Revise/);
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
  fireEvent.click(screen.getByText("Sair"));
  await screen.findByText(/pendências locais/);
  expect(api).toHaveBeenCalledTimes(1);
});
