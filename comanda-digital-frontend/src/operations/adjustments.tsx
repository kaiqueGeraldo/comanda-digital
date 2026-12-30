import { useState } from "react";
import { Button,Card,EmptyState,Input,Select } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { Ingredients } from "./pizza-sheet";
import { identify,labels,type Cancellation,type Detail,type Page,type PanelRow,type Table } from "./model";
import type { Act } from "./workstation";
import type { useView } from "./live";

export type Destinations={
  page?:number;
  setPage:(page?:number)=>void;
  free:ReturnType<typeof useView<Page<Table>>>;
};

export function Transfer({order,targets,act,disabled}:{order:Detail;targets:Destinations;act:Act;disabled:boolean}) {
  const {page,setPage,free}=targets;
  const [reason,setReason]=useState("");
  return <>
    <Button disabled={disabled} onClick={()=>{setReason("");setPage(0);}}>Transferir mesa</Button>
    {page!==undefined&&<Modal title={"Transferir mesa · "+identify(order)} dismiss={()=>setPage()} closeButton>
      <div className="scroll stack">
        <label>Motivo opcional<Input maxLength={250} value={reason} onChange={e=>setReason(e.target.value)}/></label>
        {free.notice}
        {free.data&&<>
          {!free.data.items.length&&<EmptyState>Nenhuma mesa livre</EmptyState>}
          {free.data.items.map(t=><button key={t.tableId} className="card" disabled={disabled||!free.fresh}
            onClick={()=>act("transfers",{version:order.version,fromTableId:order.tableId,toTableId:t.tableId,
              expectedFromLabel:order.tableLabel,expectedToLabel:t.label,...(reason.trim()?{reason:reason.trim()}:{})},
              "Transferir comanda "+order.number+" da mesa "+order.tableLabel+" para a mesa "+t.label+"?")}>
            Mesa {t.label} · {t.capacity} lugares
          </button>)}
          <div className="row">
            <button disabled={!page} onClick={()=>setPage(page-1)}>Anterior</button>
            <button disabled={(page+1)*free.data.size>=free.data.totalElements} onClick={()=>setPage(page+1)}>Próxima</button>
          </div>
        </>}
      </div>
    </Modal>}
  </>;
}

export function History({entry:r,print=false,zone}:{entry:Cancellation;print?:boolean;zone?:string}) {
  const date=(value:string)=>new Date(value).toLocaleString("pt-BR",{timeZone:zone});
  if(print) return r.decidedAt?<p>{labels[r.status]} · {r.quantity} un. · {date(r.decidedAt)}</p>:null;
  return <div className="request-history">
    <b>{labels[r.status]} · {r.quantity} un. {r.deliveredException&&" · Exceção após entrega"}</b>
    <p>{r.requestedByName} · {date(r.requestedAt)} · {r.reason}</p>
    {r.decidedAt&&<p>Decisão de {r.decidedByName} · {date(r.decidedAt)} {r.decisionReason&&" · "+r.decisionReason}</p>}
  </div>;
}

export function CancelItem({order,item,act,disabled}:{order:Detail;item:Detail["items"][number];act:Act;disabled:boolean}) {
  const [open,show]=useState(false);
  const exception=item.productionStatus==="DELIVERED";
  const title=exception?"Cancelar entregue por exceção":"Cancelar item";
  return <>
    <button disabled={disabled} onClick={()=>show(true)}>{title}</button>
    {open&&<Modal title={title+" · "+identify(order)} dismiss={()=>show(false)} closeButton>
      <form className="stack" onSubmit={e=>{
        e.preventDefault();
        const data=new FormData(e.currentTarget);
        const quantity=Number(data.get("quantity"));
        const reason=String(data.get("reason")).trim();
        if(!reason||disabled) return;
        show(false);
        act("/orders/items/"+item.itemId+"/cancellations",{orderId:order.orderId,orderVersion:order.version,
          itemVersion:item.version,quantity,reason,deliveredException:exception},
          (exception?"Cancelar imediatamente por exceção":"Solicitar cancelamento de")+" "+quantity+" × "+item.productName+" · "+reason);
      }}>
        <strong>{item.productName}</strong>
        {item.pizza&&<Ingredients pizza={item.pizza}/>}
        {item.notes&&<p>{item.notes}</p>}
        <p>{exception?"A confirmação reduz a cobrança imediatamente.":"A linha inteira ficará pausada até a decisão."}</p>
        <label>Quantidade<Select name="quantity">{Array.from({length:item.validQuantity},(_,i)=>
          <option key={i} value={i+1}>{i+1}</option>)}</Select></label>
        <label>Motivo do cancelamento<Input name="reason" required pattern=".*\S.*" maxLength={250}/></label>
        <Button type="submit" disabled={disabled}>Continuar</Button>
      </form>
    </Modal>}
  </>;
}

function Decision({row,disabled,decide}:{row:PanelRow;disabled:boolean;decide:Act}) {
  const [reject,show]=useState(false);
  const r=row.request;
  function review(reason?:string) {
    show(false);
    decide("/cancellations/"+r.requestId+"/decision",{orderId:row.orderId,itemId:r.itemId,orderVersion:row.orderVersion,
      itemVersion:row.itemVersion,version:r.version,decision:reason?"REJECT":"APPROVE",...(reason?{decisionReason:reason}:{})},
      (reason?"Rejeitar":"Aprovar")+" cancelamento de "+r.quantity+" × "+row.productName+" · "+identify(row)+
      (reason?" · Manter cobrança · "+reason:" · Restarão "+(row.validQuantity-r.quantity)+" unidades válidas"));
  }
  return <>
    <Button disabled={disabled} onClick={()=>review()}>Aprovar</Button>
    <button disabled={disabled} onClick={()=>show(true)}>Rejeitar</button>
    {reject&&<Modal title={"Rejeitar · "+identify(row)} dismiss={()=>show(false)} closeButton>
      <form className="stack" onSubmit={e=>{
        e.preventDefault();
        const reason=String(new FormData(e.currentTarget).get("reason")).trim();
        if(reason&&!disabled) review(reason);
      }}>
        <label>Motivo da rejeição<Input name="reason" required pattern=".*\S.*" maxLength={250}/></label>
        <Button type="submit" disabled={disabled}>Continuar</Button>
      </form>
    </Modal>}
  </>;
}

export function Requests({rows,disabled,open,decide}:{rows:PanelRow[];disabled:boolean;open:(id:string)=>void;decide:Act}) {
  if(!rows.length) return <EmptyState>Nenhuma solicitação</EmptyState>;
  return <div className="requests">{rows.map(row=><Card key={row.request.requestId} className="request stack">
    <strong>{identify(row)}</strong>
    <h2>{row.productName} · {labels[row.productionStatus]}</h2>
    {row.pizza&&<Ingredients pizza={row.pizza}/>}
    {row.notes&&<p>{row.notes}</p>}
    <p>Original {row.quantity} · Válida {row.validQuantity} · Cancelada {row.cancelledQuantity}</p>
    <History entry={row.request}/>
    <div className="row">
      {row.request.status==="REQUESTED"&&<Decision {...{row,disabled,decide}}/>}
      <button onClick={()=>open(row.orderId)}>Abrir comanda</button>
    </div>
  </Card>)}</div>;
}
