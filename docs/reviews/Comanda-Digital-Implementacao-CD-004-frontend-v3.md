# Revisão do CD-004 · Frontend v3

Revise em pt-BR apenas as duas ressalvas da v2. O objetivo é verificar o tratamento local da quantidade e a recuperação de falhas no celular em 360 px. A API e os demais fluxos já foram revisados e ficam fora deste recorte.

Decisões fechadas incluem limitar a edição a inteiros entre zero e 999, permitir zero como campo em edição, impedir o envio abaixo de uma unidade e ignorar quantidades não positivas na estimativa em centavos. Diante de erro definitivo, focar o alerta. Em resultado incerto ou pendência restaurada, focar o bloco com a ação de verificação. Conferir rolagem, teclado, retorno do diálogo e ausência de mudanças de foco causadas pelo polling.

Questões em aberto para a revisão incluem possíveis diferenças entre jsdom e o navegador e lacunas na cobertura de recuperação de pagamento. Aponte achados por gravidade com arquivo e trecho, evidência, impacto, recomendação e teste sugerido. Conclua com parecer sobre cada ressalva.

---

## comanda-digital-frontend/src/operations/cart.tsx

~~~~~~tsx
import { useState } from "react";
import { Collection, useView } from "./live";
import { estimate, money, restore, save, type Line, type Page, type Product } from "./model";
import { destinations } from "../app/gestao/model";
import type { Act } from "./workstation";

type Draft={lines:Line[];version:number};

export function Cart({storage,version,epoch,act,disabled,changed}:{
  storage:string;version:number;epoch:number;act:Act;disabled:boolean;changed:(ok:boolean)=>void;
}) {
  const [draft,setDraft]=useState<Draft>(()=>restore<Draft>(storage)??{lines:[],version});
  const [category,setCategory]=useState("");
  const {lines}=draft;
  const ids=[...new Set(lines.map(line=>line.productId))].join(",");
  const current=useView<Page<Product>>(ids?"/orders/products?size=50&ids="+ids:"",epoch,false);
  const products=new Map(current.data?.items.map(p=>[p.id,p]));
  const unavailable=lines.some(line=>!products.has(line.productId));
  const review=lines.map(line=>({...line,expectedUnitPrice:products.get(line.productId)?.price??line.expectedUnitPrice}));
  const priceChange=review.some((line,i)=>line.expectedUnitPrice!==lines[i].expectedUnitPrice);
  const update=(next:Line[],revision=draft.version)=>{
    const value={version:revision,lines:next};
    setDraft(value);
    changed(save(storage,next.length?value:undefined));
  };
  const edit=(index:number,patch:Partial<Line>)=>update(lines.map((line,i)=>i===index?{...line,...patch}:line));
  const menu="/orders/products"+(category?"?categoryId="+category:"");
  return <div className="cart">
    <Collection<{name:string;id:string}> title="Categorias" url="/orders/categories" live={false} grid epoch={epoch}
      render={row=><button key={row.id} aria-pressed={category===row.id} onClick={()=>setCategory(category===row.id?"":row.id)}>{row.name}</button>}/>
    {category && <button onClick={()=>setCategory("")}>Todas as categorias</button>}
    <Collection<Product> title="Produtos" key={menu} url={menu} live={false} epoch={epoch} grid
      render={p=><button key={p.id} disabled={disabled||lines.length>=50}
        onClick={()=>update([...lines,{productId:p.id,name:p.name,expectedUnitPrice:p.price,quantity:1}],lines.length?draft.version:version)}>
        {p.name} · {money(p.price)}<br/>{destinations[p.destination]}</button>}/>
    <h2>Carrinho · {lines.length}/50</h2>
    {!lines.length?<p>Selecione um produto para começar.</p>:<>
      <p>Rascunho</p>{current.notice}
      <form onSubmit={event=>{
        event.preventDefault();
        const items=lines.map(({productId,quantity,expectedUnitPrice,notes})=>
          ({productId,quantity,expectedUnitPrice,...(notes?.trim()?{notes:notes.trim()}:{})}));
        act("batches",{version,items},"Enviar "+items.length+" linha(s) · "+estimate(lines));
      }}>
        <fieldset disabled={disabled} className="stack">
          {lines.map((line,i)=><div className="tile" key={i}>
            <strong>{line.name} · {money(line.expectedUnitPrice)}</strong>
            {current.fresh && (!products.has(line.productId)?<p className="error">Indisponível. Remova ou substitua.</p>:
              review[i].expectedUnitPrice!==line.expectedUnitPrice && <p>Preço atual {money(review[i].expectedUnitPrice)}</p>)}
            <label>Quantidade<input type="number" required min={1} max={999} step={1} value={line.quantity||""}
              onChange={e=>edit(i,{quantity:Math.max(0,Math.min(999,Math.trunc(Number(e.target.value))||0))})}/></label>
            <label>Observação<input maxLength={250} value={line.notes??""} onChange={e=>edit(i,{notes:e.target.value})}/></label>
            <button type="button" onClick={()=>update(lines.filter((_,j)=>i!==j))}>Remover</button>
          </div>)}
          <strong>Total estimado {estimate(lines)}</strong>
          {current.fresh && !unavailable && priceChange && <div>
            <p>Novo total {estimate(review)}</p>
            <button type="button" onClick={()=>update(review,version)}>Confirmar novos preços</button>
          </div>}
          {draft.version!==version && <p>A comanda mudou. Revise o rascunho antes do envio.</p>}
          <button className="primary" disabled={!current.fresh||priceChange||unavailable}>Enviar pedido</button>
          <button type="button" onClick={()=>update([])}>Descartar rascunho</button>
        </fieldset>
      </form>
    </>}
  </div>;
}

~~~~~~

## comanda-digital-frontend/src/operations/model.ts

~~~~~~ts
import { localized } from "../app/gestao/model";

export type Area="salao"|"cozinha"|"caixa";
export type Page<T>={items:T[];page:number;size:number;totalElements:number};
export type Ticket={orderId:string;number:string;tableLabel:string|null;customerLabel:string|null;serviceType:string};
type Item={itemId:string;productName:string;quantity:number;notes:string|null;sentAt:string;
  destination:string;productionStatus:string;version:number};
export type Card=Ticket & Item;
export type Summary=Ticket & {subtotal:string;status:string;version:number};
export type Detail=Summary & {items:(Item & {unitPrice:string;totalPrice:string})[]};
export type Table={tableId:string;label:string;capacity:number;state:string;orderId:string|null;number:string|null};
export type Product={id:string;name:string;price:string;destination:string};
export type Line={productId:string;name:string;expectedUnitPrice:string;quantity:number;notes?:string};
export type Intent={key:string;path:string;body:string};
export type Receipt={number:string;receivedAmount:string;method:string;confirmedAt:string};
export const methods:Record<string,string>={CASH:"Dinheiro",PIX:"Pix",CREDIT_CARD:"Cartão de crédito",DEBIT_CARD:"Cartão de débito"};
export const labels:Record<string,string>={OPEN:"Aberta",CLOSING:"Fechando",CLOSED:"Paga",CANCELLED:"Encerrada",
  PENDING:"Na fila",IN_PROGRESS:"Em preparo",READY:"Pronto",DELIVERED:"Entregue",FREE:"Livre",OCCUPIED:"Ocupada"};
export const identify=(order:Ticket)=>(order.tableLabel?"Mesa "+order.tableLabel:"Balcão · "+order.customerLabel)+" · Nº "+order.number;
export const money=(value:string)=>"R$ "+localized(value);
export function estimate(lines:Line[]) {
  const cents=lines.reduce((sum,line)=>sum+(line.quantity>0
    ? BigInt(line.expectedUnitPrice.replace(".",""))*BigInt(line.quantity)
    : BigInt(0)),BigInt(0));
  const value=String(cents).padStart(3,"0");
  return money(value.slice(0,-2)+"."+value.slice(-2));
}

export function save(key:string,value?:unknown) {
  try {
    if (value===undefined) sessionStorage.removeItem(key);
    else sessionStorage.setItem(key,JSON.stringify(value));
    return true;
  } catch { return false; }
}

export function restore<T>(key:string):T|undefined {
  try { return JSON.parse(sessionStorage.getItem(key)??"null")??undefined; }
  catch { return undefined; }
}

export function localKeys(prefix:string) {
  try { return Object.keys(sessionStorage).filter(key=>key.startsWith(prefix)); }
  catch { return []; }
}

~~~~~~

## comanda-digital-frontend/src/operations/workstation.tsx

~~~~~~tsx
"use client";

import { useEffect, useRef, useState } from "react";
import type { Identity } from "../session";
import { canonical, operation, operationBody } from "../operation-contracts";
import { Logout } from "../components";
import { HistoryGuard } from "../app/gestao/history";
import { destinations, roles } from "../app/gestao/model";
import { Collection, Tabs, useView } from "./live";
import { Consumption } from "./detail";
import { identify, labels, localKeys, methods, money, restore, save,
  type Area, type Card, type Detail, type Intent, type Receipt, type Summary, type Table } from "./model";

const titles={salao:"Salão",cozinha:"Cozinha",caixa:"Caixa"};
export type Act=(action:string,body:object,title:string)=>void;
type Confirmation={path:string;body:object;title:string;snapshot?:string};

export function Workstation({area,user}:{area:Area;user:Identity}) {
  const manager=user.role==="OWNER"||user.role==="MANAGER";
  const prefix="cd4:"+user.tenantId+":"+user.id+":";
  const drafts=prefix+"draft:";
  const slot=prefix+"intent:"+area+":";
  const [hydrated,setHydrated]=useState(false);
  const [selected,select]=useState("");
  const [epoch,refresh]=useState(0);
  const [cartGeneration,resetCart]=useState(0);
  const [pending,setPending]=useState<Intent>();
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState("");
  const [success,setSuccess]=useState("");
  const [unsafe,setUnsafe]=useState(false);
  const [saved,setSaved]=useState<string[]>([]);
  const [receipt,setReceipt]=useState<Receipt>();
  const [confirmation,confirm]=useState<Confirmation>();
  const dialog=useRef<HTMLDialogElement>(null);
  const errorRef=useRef<HTMLParagraphElement>(null);
  const pendingRef=useRef<HTMLDivElement>(null);
  const lock=useRef(false);
  const [filter,setFilter]=useState("");
  const [customer,setCustomer]=useState("");
  const kitchen=area==="cozinha",checkout=area==="caixa",ready=filter==="ready";
  const detail=useView<Detail>(selected?"/orders/"+selected:"",epoch);
  const disabled=!!pending||busy||!hydrated;
  const snapshot=JSON.stringify(detail.data);
  const outdated=!!confirmation?.snapshot && (!detail.fresh||confirmation.snapshot!==snapshot);
  function changed(ok:boolean) {
    if(!ok) setUnsafe(true);
    setSaved(localKeys(drafts));
  }
  useEffect(()=>{
    const recover=()=>{
      const key=localKeys(slot)[0];
      const pending=key?restore<Intent>(key):undefined;
      const keys=localKeys(drafts);
      setSaved(keys);
      setPending(pending);
      if(area==="salao") {
        const target=pending?.path.split("/")[2]??keys[0]?.slice(drafts.length);
        if(target&&canonical.test(target)) select(target);
      }
      setHydrated(true);
    };
    const timer=setTimeout(recover,0);
    return ()=>clearTimeout(timer);
  },[area,drafts,slot]);
  useEffect(()=>{
    function warn(e:BeforeUnloadEvent) {
      if(localKeys(prefix).length||unsafe) {e.preventDefault(); e.returnValue=true;}
    }
    window.addEventListener("beforeunload",warn);
    return ()=>window.removeEventListener("beforeunload",warn);
  },[prefix,unsafe]);
  useEffect(()=>{ if(confirmation) dialog.current?.showModal(); },[confirmation]);
  useEffect(()=>{
    if(busy) return;
    const target=pending?pendingRef.current:errorRef.current;
    target?.focus({preventScroll:true});
    target?.scrollIntoView?.({block:"nearest"});
  },[busy,error,pending]);

  function choose(id:string) {
    select(id);
    setReceipt(undefined);
    setSuccess("");
    setError("");
  }

  async function execute(intent:Intent) {
    if(lock.current) return;
    const {path,key,body}=intent;
    const op=operation(path,"POST");
    try {
      if(!op?.methods.includes("POST")||!canonical.test(key)||!operationBody(op.name,JSON.parse(body))) throw new Error();
    } catch {
      setError("Confira os dados da operação.");
      return;
    }
    const storage=slot+op.name;
    lock.current=true;
    setSuccess(""); setError("");
    if(!save(storage,intent)) {
      setUnsafe(true);
      if(!window.confirm("Sem armazenamento. Não será possível recuperar o envio após recarregar. Continuar?")) {
        lock.current=false;
        return;
      }
    }
    setPending(intent);
    setBusy(true);
    try {
      const response=await fetch("/api"+path,{method:"POST",headers:{"Content-Type":"application/json","Idempotency-Key":key},
        body,signal:AbortSignal.timeout(15000)});
      if(response.status>=500) throw new Error();
      const data=await response.json();
      if(response.status===401) {window.location.replace("/login");return;}
      if(!save(storage)) setUnsafe(true);
      setPending(undefined);
      refresh(n=>n+1);
      const target=path.split("/")[2];
      if(!response.ok) {
        if(op.name==="batches") select(target);
        setError(data.message);
        return;
      }
      setSuccess(op.name==="batches"?"Enviado":op.name==="payments"?"Pagamento confirmado":"Ação confirmada");
      if(op.name==="batches") {
        changed(save(drafts+target));
        resetCart(n=>n+1);
      }
      if(op.name==="open") {select(data.orderId);setCustomer("");}
      if(op.name==="payments") {setReceipt(data);select("");}
      if(op.name==="cancel") select("");
    } catch {
      setError("Resultado incerto. Verifique com a mesma chave antes de continuar.");
    } finally {lock.current=false;setBusy(false);}
  }

  function submit(path:string,body:object) {
    if(!disabled) void execute({path,body:JSON.stringify(body),key:crypto.randomUUID()});
  }

  const act:Act=(action,body,title)=>{
    if(detail.data) confirm({path:"/orders/"+selected+"/"+action,body,title:title+" · "+identify(detail.data),snapshot});
  };
  const tables="/orders/tables"+(filter?"?state="+filter:"");
  const queue=ready?"/orders/ready-items":"/kitchen/items"+(filter?"?destination="+filter:"");
  return <div className="admin store ops">
    <HistoryGuard/>
    <nav aria-label="Conta">
      <div><strong>{user.tenantName}</strong><br/>{user.name} · {roles[user.role]}</div>
      <div className="actions"><a href="/alterar-senha">Alterar senha</a><Logout/></div>
    </nav>
    {manager && <a href="/gestao">← Voltar à gestão</a>}
    <h1>{titles[area]}</h1>
    {unsafe && <p role="alert">Armazenamento indisponível. Não feche esta aba.</p>}
    {error && <p ref={errorRef} tabIndex={-1} role="alert" className="error">{error}</p>}
    {success && <p role="status" className="toast">{success}</p>}
    {pending && <div ref={pendingRef} tabIndex={-1} className="tile"><strong>Aguardando confirmação</strong>
      <button disabled={busy} onClick={()=>execute(pending)}>{pending.path.endsWith("/payments")?"Verificar pagamento":"Verificar envio"}</button>
    </div>}
    {receipt && <article className="tile"><h2>Comprovante · Nº {receipt.number}</h2>
      <p>{methods[receipt.method]} · {money(receipt.receivedAmount)}</p>
      <p>{new Date(receipt.confirmedAt).toLocaleString("pt-BR")}</p></article>}
    {!checkout && <Tabs value={filter} change={next=>{setFilter(next);choose("");}}
      options={kitchen?{"":"Todos",KITCHEN:"Cozinha",BAR:"Bar"}:
        {"":"Todas",FREE:"Livres",OCCUPIED:"Ocupadas",CLOSING:"Fechando",counter:"Balcão",ready:"Prontos"}}/>}
    {area==="salao" && saved.map((key,i)=><button key={key} onClick={()=>{setFilter("");choose(key.slice(drafts.length));}}>
      Retomar rascunho {i+1}</button>)}
    {kitchen||ready?<Collection<Card> title={ready?"Prontos":"Fila de preparo"} key={queue} url={queue} epoch={epoch} grid
      render={(row,time)=>{
        const start=row.productionStatus==="PENDING";
        return <article key={row.itemId} className="production">
          <div>{destinations[row.destination]} · {Math.max(0,Math.floor((time-Date.parse(row.sentAt))/60000))} min</div>
          <strong>{identify(row)}</strong><h3>{row.quantity} × {row.productName}</h3>
          {row.notes && <p>{row.notes}</p>}
          <div>{labels[row.productionStatus]}</div>
          <button disabled={disabled} onClick={()=>ready?submit("/orders/items/"+row.itemId+"/deliver",{version:row.version}):
            submit("/kitchen/items/"+row.itemId+"/advance",{version:row.version,productionStatus:start?"IN_PROGRESS":"READY"})}>
            {ready?"Marcar como entregue":start?"Iniciar preparo":"Marcar como pronto"}</button>
        </article>;
      }}/>:<div className="split">
      <div>
        {filter==="counter" && <form onSubmit={e=>{
          e.preventDefault();
          confirm({path:"/orders",body:{serviceType:"COUNTER",customerLabel:customer.trim()},title:"Abrir balcão · "+customer.trim()});
        }}>
          <label>Nome ou senha de retirada<input required pattern=".*\S.*" maxLength={80} value={customer} onChange={e=>setCustomer(e.target.value)}/></label>
          <button disabled={disabled} className="primary">Abrir balcão</button>
        </form>}
        {checkout||filter==="counter"?<Collection<Summary> title="Comandas ativas" epoch={epoch}
          url={checkout?"/orders":"/orders?serviceType=COUNTER"} render={row=>
            <button className="tile" key={row.orderId} aria-pressed={selected===row.orderId} onClick={()=>choose(row.orderId)}>
              {identify(row)}<br/>{labels[row.status]} · {money(row.subtotal)}</button>}/>:
          <Collection<Table> title="Mesas" key={tables} url={tables} epoch={epoch} grid render={row=>
            <button key={row.tableId} disabled={disabled&&!row.orderId} aria-pressed={selected===row.orderId}
              onClick={()=>row.orderId?choose(row.orderId):confirm({path:"/orders",title:"Abrir mesa "+row.label,
                body:{serviceType:"TABLE",tableId:row.tableId}})}>
              Mesa {row.label} · {labels[row.state]}<br/>{row.number?"Nº "+row.number:row.capacity+" lugares"}</button>}/>}
      </div>
      {selected?<div>{detail.notice}
        {detail.data && <Consumption key={selected+":"+cartGeneration} order={detail.data} checkout={checkout}
          manager={manager} disabled={disabled||!detail.fresh} act={act} storage={drafts+selected} epoch={epoch} changed={changed}/>}
      </div>:<p className="subtitle">{checkout?"Selecione uma comanda para conferir o consumo.":"Abra ou selecione um atendimento."}</p>}
    </div>}
    <dialog ref={dialog} aria-labelledby="confirm-title" onClose={()=>confirm(undefined)}>
      <h2 id="confirm-title">{confirmation?.title}</h2>
      {outdated && <p role="alert">A comanda mudou. Volte e confira os dados.</p>}
      <div className="actions"><button onClick={()=>dialog.current?.close()}>Voltar</button>
        <button className="primary" disabled={disabled||outdated} onClick={()=>{
          dialog.current?.close();
          if(confirmation) submit(confirmation.path,confirmation.body);
        }}>Confirmar</button></div>
    </dialog>
  </div>;
}

~~~~~~

## comanda-digital-frontend/tests/workstation.test.tsx

~~~~~~tsx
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

~~~~~~
