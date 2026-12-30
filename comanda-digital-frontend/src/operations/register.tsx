import { useState } from "react";
import { Button,Card,Input } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { methods,money } from "./model";
import { cents,decimal,inputAmount } from "./settlement";
import { Print } from "./print";

export const shifts="/cash-register/shifts";
type Shift={shiftId:string;status:string;version:number;openingFloat:string;openedAt:string;closedAt:string;operationalDate:string};
export type Current={shift:Shift|null;lastClosedShiftId:string|null};
export type Report={shift:Shift;totals:{expectedAmounts:Record<string,string>;paymentCount:number;movementCount:number;
  cashAppliedAmount:string;depositAmount:string;withdrawalAmount:string};
  reconciliation:{method:string;countedAmount:string;differenceAmount:string}[]};
type Confirm=(path:string,body:object,title:string)=>void;

function difference(value:string) {
  const n=cents(value);
  return n===0n?"Sem diferença":(n>0n?"Sobra +":"Falta ")+money(value);
}

export function Register({current,select,confirm,disabled}:{current:Current;select:(id:string)=>void;confirm:Confirm;disabled:boolean}) {
  const [type,setType]=useState("");
  const [value,setValue]=useState("");
  const [reason,setReason]=useState("");
  function resetMovement(next:string) {
    setValue("");
    setReason("");
    setType(next);
  }
  const shift=current.shift;
  const amount=inputAmount(value);
  const title=type==="DEPOSIT"?"Suprimento":type==="WITHDRAWAL"?"Sangria":"Abrir turno";
  return <Card className="stack register">
    {shift?<><strong>Turno aberto · {shift.operationalDate}</strong>
      <p>{new Date(shift.openedAt).toLocaleString("pt-BR")} · Fundo {money(shift.openingFloat)}</p>
      <div className="row"><button onClick={()=>resetMovement("DEPOSIT")}>Suprimento</button>
        <button onClick={()=>resetMovement("WITHDRAWAL")}>Sangria</button></div>
      <Button onClick={()=>select(shift.shiftId)}>Conferir e fechar</Button></>:
      <><strong>Caixa fechado</strong><Button onClick={()=>resetMovement("OPEN")}>Abrir turno</Button></>}
    {current.lastClosedShiftId&&<button onClick={()=>select(current.lastClosedShiftId!)}>Última conferência</button>}
    {type&&<Modal title={title} dismiss={()=>resetMovement("")} closeButton>
      <form className="stack" onSubmit={e=>{
        e.preventDefault();
        if(!amount||disabled) return;
        setType("");
        if(shift) confirm(shifts+"/"+shift.shiftId+"/movements",{type,amount,reason:reason.trim()},title+" · "+money(amount)+" · "+reason.trim());
        else confirm(shifts,{openingFloat:amount},"Abrir turno com fundo de "+money(amount));
      }}>
        <label>{shift?"Valor":"Fundo de troco"}<Input required inputMode="decimal" value={value} onChange={e=>setValue(e.target.value)}/></label>
        {!!value&&(!amount||!!shift&&amount==="0.00")&&<p role="alert">Confira o valor em reais. Movimentos exigem valor positivo.</p>}
        {shift&&<label>Motivo<Input required maxLength={250} pattern=".*\S.*" value={reason} onChange={e=>setReason(e.target.value)}/></label>}
        <Button type="submit" disabled={disabled||!amount||!!shift&&amount==="0.00"}>Revisar</Button>
      </form>
    </Modal>}
  </Card>;
}

export function Reconciliation({report,store,confirm,disabled,fresh,zone}:{
  zone?:string;
  report:Report;store:string;confirm:Confirm;disabled:boolean;fresh:boolean;
}) {
  const [inputs,setInputs]=useState<Record<string,string>>({});
  const {shift,totals}=report;
  const [previous,setPrevious]=useState(totals);
  const changed=JSON.stringify(previous)!==JSON.stringify(totals);
  const closed=shift.status==="CLOSED";
  const counts=Object.fromEntries(Object.keys(methods).map(k=>[k,inputAmount(inputs[k]??"",28)]));
  const rows=Object.entries(methods).map(([key,label])=>{
    const expected=totals.expectedAmounts[key];
    const saved=report.reconciliation.find(l=>l.method===key);
    const counted=saved?.countedAmount??counts[key];
    const delta=saved?.differenceAmount??(counted?decimal(cents(counted)-cents(expected)):undefined);
    return {label,key,expected,counted,delta};
  });
  const content=<section className="financial">
    <h3>Dia operacional · {shift.operationalDate}</h3>
    <p>Abertura {new Date(shift.openedAt).toLocaleString("pt-BR",{timeZone:zone})}</p>
    {closed&&<p>Fechamento {new Date(shift.closedAt).toLocaleString("pt-BR",{timeZone:zone})}</p>}
    <p>Fundo {money(shift.openingFloat)} · Dinheiro aplicado {money(totals.cashAppliedAmount)}</p>
    <p>Suprimentos {money(totals.depositAmount)} · Sangrias {money(totals.withdrawalAmount)}</p>
    <p>{totals.paymentCount} pagamentos · {totals.movementCount} movimentos</p>
    {rows.map(({label,key,expected,counted,delta})=><article key={key} className="entry">
      <strong>{label} · Esperado {money(expected)}</strong>
      {expected.startsWith("-")&&<p>⚠ Dinheiro esperado negativo</p>}
      {closed?<p>Contado {money(counted!)}</p>:<label>Contado em {label}
        <Input required inputMode="decimal" aria-invalid={!!inputs[key]&&!counted} value={inputs[key]??""} onChange={e=>setInputs({...inputs,[key]:e.target.value})}/></label>}
      {!closed&&!!inputs[key]&&!counted&&<p role="alert">Informe um valor não negativo com até duas casas decimais.</p>}
      {delta&&<p>{difference(delta)}</p>}
    </article>)}
  </section>;
  return <div className="stack">
    {changed&&!closed&&<div role="alert">Lançamentos alterados. Antes, {previous.paymentCount} pagamentos e {previous.movementCount} movimentos.
      {rows.map(r=>previous.expectedAmounts[r.key]!==r.expected&&<p key={r.key}>{r.label} de {money(previous.expectedAmounts[r.key])} para {money(r.expected)}</p>)}
      <button disabled={!fresh} onClick={()=>setPrevious(totals)}>Revisei os lançamentos</button></div>}
    {content}
    {closed?<Print title="Conferência de turno" store={store} fresh={fresh}>{content}</Print>:
      <Button disabled={disabled||!fresh||changed||Object.values(counts).some(v=>!v)} onClick={()=>confirm(shifts+"/"+shift.shiftId+"/close",
        {version:shift.version,expectedTotals:totals,countedAmounts:counts},"Encerrar turno definitivamente? "+
          rows.map(r=>r.label+" · Esperado "+money(r.expected)+" · Contado "+money(r.counted!)+" · "+difference(r.delta!)).join(" / "))}>Fechar turno</Button>}
  </div>;
}
