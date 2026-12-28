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
