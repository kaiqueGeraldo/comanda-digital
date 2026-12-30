import { useState } from "react";
import { Button,Input } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { identify,methods,money,type Detail } from "./model";
import { cents,decimal,divide,fee,inputAmount } from "./settlement";
import { History } from "./adjustments";
import { Print } from "./print";
import { Ingredients } from "./pizza-sheet";
import type { Act } from "./workstation";

export function Checkout({order,store,manager,checkout,act,fresh,disabled}:{
  order:Detail;store:string;manager:boolean;checkout:boolean;act:Act;fresh:boolean;disabled:boolean;
}) {
  const [sheet,show]=useState(false);
  const [choice,choose]=useState("");
  const [method,setMethod]=useState("");
  const [value,setValue]=useState("");
  const [override,allow]=useState(false);
  const [reason,setReason]=useState("");
  const [people,setPeople]=useState("");
  const [divideOpen,toggle]=useState(false);
  const history=Map.groupBy(order.cancellations??[],r=>r.itemId);
  const active=["OPEN","CLOSING"].includes(order.status);
  const first=active && order.serviceFeeApplied==null;
  const rate=order.serviceFeePercentage??"0.00";
  const applied=first?choice==="yes":order.serviceFeeApplied;
  const service=first?(applied?fee(cents(order.subtotal),rate):0n):cents(order.serviceFeeAmount??"0.00");
  const total=cents(order.subtotal)+service;
  const balance=total-cents(order.paidAmount??"0.00");
  const received=inputAmount(value);
  const amount=cents(received??"0.00");
  const excess=amount>balance;
  const invalid=excess && method!=="CASH";
  const change=excess?amount-balance:0n;
  const end=amount>=balance;
  const pending=order.serviceType==="TABLE" && order.items.some(i=>i.validQuantity!==0&&["PENDING","IN_PROGRESS"].includes(i.productionStatus));
  const exception=end && pending && manager && override;
  const groups=divide(balance,people);
  const action=end?"Quitar comanda":"Registrar parcial";
  const description=order.status==="CANCELLED"?"Comanda encerrada sem consumo":
    order.serviceFeePercentage===null?"Pagamento anterior ao controle de turnos":
    (first&&!choice?"Serviço a definir":applied?"Com serviço":"Serviço dispensado")+" · "+rate.replace(".",",")+"%"+(first?" (simulação)":"");
  const summary=<section className="financial">
    <p>Subtotal {money(order.subtotal)}</p>
    <p>{description} · {money(decimal(service))}</p>
    <strong>Total {money(decimal(total))}</strong>
    {order.payments?.map(p=><p key={p.paymentId}>{new Date(p.confirmedAt).toLocaleString("pt-BR")} · {methods[p.method]} ·
      Recebido {money(p.receivedAmount)} · Aplicado {money(p.appliedAmount)} · Troco {money(p.changeAmount)}</p>)}
    <p>Pago {money(order.paidAmount??"0.00")}</p>
    <strong>Saldo restante {money(decimal(balance))}</strong>
    {divideOpen && groups.length>0 && <div>Divisão de {money(decimal(balance))} por {people}
      {groups.map(g=><p key={String(g.from)}>Pessoa {String(g.from)}{g.to>g.from?" a "+g.to:""} · {money(decimal(g.value))} cada</p>)}
    </div>}
  </section>;
  const choiceFields=first&&<fieldset className="methods"><legend>Serviço · {rate.replace(".",",")}%</legend>
    {["yes","no"].map(v=><label key={v}><input type="radio" name="fee" required checked={choice===v}
      onChange={()=>choose(v)}/>{v==="yes"?"Com serviço":"Sem serviço"}</label>)}</fieldset>;
  const form=<form className="stack" onSubmit={e=>{
    e.preventDefault();
    if(!received||invalid||!amount||!fresh||disabled||!order.canReceive||!method||(first&&!choice)||
      (end&&pending&&(!exception||!reason.trim()))) return;
    show(false);
    act("payments",{version:order.version,shiftId:order.activeShiftId,method,receivedAmount:received,
      ...(first?{applyServiceFee:applied,expectedServiceFeePercentage:rate}:{}),
      ...(exception?{overridePendingProduction:true,overrideReason:reason.trim()}: {})},
      [action,"Turno aberto",description,methods[method],"Recebido "+money(received),
        "Aplicado "+money(decimal(amount-change)),"Troco "+money(decimal(change)),
        "Saldo após "+money(decimal(balance-amount+change)),exception?reason.trim():""].filter(Boolean).join(" · "));
  }}>
    <fieldset><legend>Forma de pagamento</legend><div className="methods">
      {Object.entries(methods).map(([key,label])=><label key={key}><input type="radio" name="method" required
        checked={method===key} onChange={()=>setMethod(key)}/>{label}</label>)}
    </div></fieldset>
    <label>Valor recebido<Input required inputMode="decimal" aria-invalid={!!value&&(!received||!amount||invalid)} value={value} aria-describedby="portion"
      onChange={e=>setValue(e.target.value)}/></label>
    <p id="portion">{invalid?"Só dinheiro permite troco.":!received||!amount?"Informe um valor positivo em reais.":
      "Aplicado "+money(decimal(amount-change))+" · Troco "+money(decimal(change))+" · Saldo após "+money(decimal(balance-amount+change))}</p>
    {pending && <p>Aguarde o preparo para quitar.</p>}
    {pending&&end&&manager&&<>
      <label className="check"><input type="checkbox" checked={override} onChange={e=>allow(e.target.checked)}/>Fechar com preparo pendente</label>
      {override&&<label>Motivo da exceção<Input required pattern=".*\S.*" maxLength={250} value={reason} onChange={e=>setReason(e.target.value)}/></label>}
    </>}
    <Button className="pay-action" type="submit" disabled={disabled||!fresh||invalid||!amount||(first&&!choice)||(end&&pending&&!exception)}>{action}</Button>
  </form>;
  return <div className="stack checkout">
    {!sheet&&order.subtotal!=="0.00"&&choiceFields}
    {(!sheet||!order.canReceive)&&summary}
    <button onClick={()=>toggle(!divideOpen)}>Dividir saldo</button>
    {divideOpen&&<label>Pessoas<Input inputMode="numeric" value={people} onChange={e=>setPeople(e.target.value)}/>
      {!groups.length&&"Informe um número inteiro positivo."}</label>}
    <Print verify={order} title="Pré-conta" store={store} fresh={fresh}>
      <h3>{identify(order)}</h3>
      {order.hasPendingCancellation&&<p>Cancelamento solicitado · unidades pendentes ainda cobradas</p>}
      {order.items.map(i=><article key={i.itemId}><b>{i.quantity} × {i.productName}</b>
        {i.pizza&&<Ingredients pizza={i.pizza} financial/>}
        {i.notes&&<p>{i.notes}</p>}<p>{money(i.unitPrice)} cada · Original {i.quantity} · {money(i.totalPrice)}</p>
        <p>Cancelada {i.cancelledQuantity} · Válida {i.validQuantity} · Pendente {i.pendingCancellation?.quantity??0} · Cobrado {money(i.validTotalPrice??i.totalPrice)}</p>
        {history.get(i.itemId)?.map(r=><History key={r.requestId} entry={r} print/>)}</article>)}
      {summary}
    </Print>
    {order.canReceive&&!order.hasPendingCancellation&&(checkout?form:<>
      <Button onClick={()=>show(true)}>Receber</Button>
      {sheet&&<Modal title={"Receber · "+identify(order)} dismiss={()=>show(false)} variant="sheet" closeButton>
        <div className="scroll stack">{choiceFields}{summary}{form}</div>
      </Modal>}
    </>)}
  </div>;
}
