import { useState } from "react";
import { Cart } from "./cart";
import { identify, labels, methods, money, restore, save, type Detail, type Line } from "./model";
import type { Act } from "./workstation";

export function Consumption({order,checkout,manager,disabled,act,storage,epoch,changed}:{
  order:Detail;checkout:boolean;manager:boolean;disabled:boolean;act:Act;storage:string;epoch:number;changed:(ok:boolean)=>void;
}) {
  const [method,setMethod]=useState("");
  const [override,setOverride]=useState(false);
  const [reason,setReason]=useState("");
  const pending=order.serviceType==="TABLE" && order.items.some(i=>["PENDING","IN_PROGRESS"].includes(i.productionStatus));
  const open=order.status==="OPEN";
  const version=order.version;
  const empty=!order.items.length;
  const active=open || order.status==="CLOSING";
  return <article>
    <h2>{identify(order)}</h2><span className="live">{labels[order.status]}</span>
    {empty?<p>Sem consumo</p>:order.items.map(item=><div key={item.itemId} className="entry">
      <strong>{item.quantity} × {item.productName}</strong> · {item.destination==="BAR"?"Bar":"Cozinha"} · {labels[item.productionStatus]}
      {item.notes && <p>{item.notes}</p>}
      <p>{money(item.unitPrice)} cada · {money(item.totalPrice)}</p>
    </div>)}
    <h3>Subtotal {money(order.subtotal)}</h3>
    {active && <fieldset disabled={disabled} className="stack">
      {!empty && <button onClick={()=>act(open?"closing":"reopen",{version},open?"Solicitar conta":"Reabrir comanda")}>
        {open?"Solicitar conta":"Reabrir comanda"}</button>}
      {!checkout && empty && <form onSubmit={e=>{
        e.preventDefault();
        act("cancel",{version,reason:reason.trim()},"Encerrar sem consumo · "+reason.trim());
      }}>
        <label>Motivo do encerramento<input required pattern=".*\S.*" maxLength={250} value={reason} onChange={e=>setReason(e.target.value)}/></label>
        <button>Encerrar sem consumo</button>
      </form>}
      {checkout && !empty && <form className="stack" onSubmit={e=>{
        e.preventDefault();
        act("payments",{version,method,receivedAmount:order.subtotal,...(pending&&override?
          {overridePendingProduction:true,overrideReason:reason.trim()}:{})},
          "Confirmar recebimento manual de "+money(order.subtotal)+" · "+methods[method]+(pending?" · "+reason.trim():""));
      }}>
        <label>Valor exato<input readOnly value={money(order.subtotal)}/></label>
        <label>Forma de pagamento<select required value={method} onChange={e=>setMethod(e.target.value)}>
          <option value="">Selecione</option>{Object.entries(methods).map(([key,name])=><option key={key} value={key}>{name}</option>)}
        </select></label>
        {pending && <p>Há itens com preparo pendente.</p>}
        {pending && manager && <>
          <label className="check"><input type="checkbox" checked={override} onChange={e=>setOverride(e.target.checked)}/>Fechar com preparo pendente</label>
          {override && <label>Motivo da exceção<input required pattern=".*\S.*" maxLength={250} value={reason} onChange={e=>setReason(e.target.value)}/></label>}
        </>}
        <button className="primary" disabled={pending&&(!manager||!override)}>Receber pagamento</button>
      </form>}
    </fieldset>}
    {!checkout && open && <Cart {...{storage,version,epoch,act,disabled,changed}}/>}
    {!checkout && !open && <SavedDraft storage={storage} changed={changed}/>}
  </article>;
}

function SavedDraft({storage,changed}:{storage:string;changed:(ok:boolean)=>void}) {
  const draft=restore<{lines:Line[]}>(storage);
  return draft?<div><p>Rascunho não enviado · {draft.lines.map(l=>l.name).join(", ")}</p>
    <button onClick={()=>changed(save(storage))}>Descartar rascunho</button></div>:null;
}
