import {serviceDescription} from "../../../operations/settlement";
import {useState} from "react";
import {Modal} from "../../../components/ui/modal";
import {type Detail,identify,methods,money} from "../../../operations/model";
import {Print} from "../../../operations/print";
import {History} from "../../../operations/adjustments";
import {Ingredients} from "../../../operations/pizza-sheet";
import {Reconciliation,type Report} from "../../../operations/register";
import {time} from "./calendar";
import {useRead} from "./read";

export type Target={id:string;shift:boolean};
export function DetailModal({target,store,zone,dismiss,denied}:{denied:()=>void;target:Target;store:string;zone:string;dismiss:()=>void}){
  const [version,refresh]=useState(0);
  const result=useRead<Detail|Report>((target.shift?"cash-register/shifts/":"orders/")+target.id,version,denied);
  const data=result?.data;
  const valid=!result?.error&&data&&(target.shift?"shift" in data&&data.shift.shiftId===target.id&&data.shift.status==="CLOSED"&&
    data.reconciliation.length===4&&Object.keys(methods).every(key=>data.reconciliation.some(l=>l.method===key)):
    "orderId" in data&&data.orderId===target.id);
  return <Modal title={target.shift?"Conferência de turno":"Detalhe da comanda"} dismiss={dismiss} closeButton>
    <div className="stack report-detail">
      <button onClick={()=>refresh(version+1)}>Atualizar</button>
      {!result?<p role="status">Consultando…</p>:!valid?<p role="alert">Não foi possível conferir os dados. Atualize o detalhe.</p>:
        "shift" in data?<Reconciliation zone={zone} report={data} store={store} disabled fresh confirm={()=>{}}/>:
        <OrderDetail denied={denied} order={data} zone={zone} store={store}/>}
    </div>
  </Modal>;
}

function OrderDetail({order,zone,store,denied}:{denied:()=>void;order:Detail;zone:string;store:string}){
  const history=Map.groupBy(order.cancellations,r=>r.itemId);
  const content=(print:boolean)=><section className="financial">
    <h3>{identify(order)} · {order.status==="CLOSED"?"Paga":order.status==="CANCELLED"?"Cancelada":order.status==="OPEN"?"Aberta":"Fechando"}</h3>
    {order.transfers.map(t=><p key={t.transferId}>Mesa {t.fromLabel} → {t.toLabel} · {t.transferredByName} · {time(t.transferredAt,zone)}</p>)}
    {order.items.map(i=><article key={i.itemId}>
      <strong>{i.quantity} × {i.productName} · {money(i.unitPrice)} cada</strong>
      {i.notes&&<p>{i.notes}</p>}
      {i.pizza&&<Ingredients pizza={i.pizza} financial/>}
      <p>Original {money(i.totalPrice)} · Cancelada {i.cancelledQuantity} · Válida {i.validQuantity} · {money(i.validTotalPrice)}</p>
      {history.get(i.itemId)?.map(r=><History key={r.requestId} entry={r} print={print} zone={zone}/>)}
    </article>)}
    <p>Subtotal {money(order.subtotal)}</p>
    <p>{serviceDescription(order)} · {money(order.serviceFeeAmount??"0.00")}</p>
    <strong>Total {money(order.total)}</strong>
    {order.payments.map(p=><p key={p.paymentId}>{time(p.confirmedAt,zone)} · {methods[p.method]} · Recebido {money(p.receivedAmount)} · Aplicado {money(p.appliedAmount)} · Troco {money(p.changeAmount)}</p>)}
    <p>Pago {money(order.paidAmount)} · Saldo {money(order.remainingBalance)}</p>
  </section>;
  return <>{content(false)}<Print title="Pré-conta" denied={denied} verify={order} store={store} fresh>{content(true)}</Print></>;
}
