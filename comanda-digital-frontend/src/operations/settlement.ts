import type {Detail} from "./model";

export function serviceDescription(order:Detail,choice=""){
  if(order.status==="CANCELLED") return "Comanda encerrada sem consumo";
  if(order.serviceFeePercentage===null) return "Pagamento anterior ao controle de turnos";
  const simulation=["OPEN","CLOSING"].includes(order.status)&&order.serviceFeeApplied==null;
  const applied=simulation?choice==="yes":order.serviceFeeApplied;
  const label=simulation&&!choice?"Serviço a definir":applied?"Com serviço":"Serviço dispensado";
  return label+" · "+order.serviceFeePercentage.replace(".",",")+"%"+(simulation?" (simulação)":"");
}

export const cents=(s:string)=>BigInt(s.replace(".",""));
export function decimal(n:bigint) {
  const s=(n<0n?-n:n).toString().padStart(3,"0");
  return (n<0n?"-":"")+s.slice(0,-2)+"."+s.slice(-2);
}
export function inputAmount(s:string,digits=18) {
  if(!/^(?:\d+|[1-9]\d{0,2}(?:\.\d{3})+)(?:,\d{1,2})?$/.test(s)) return;
  const [whole,fraction=""]=s.replaceAll(".","").split(",");
  const normalized=whole.replace(/^0+(?=\d)/,"");
  if(normalized.length<=digits) return normalized+"."+fraction.padEnd(2,"0");
}
export const fee=(subtotal:bigint,rate:string)=>(subtotal*cents(rate)+5000n)/10000n;
export function divide(balance:bigint,people:string) {
  if(!/^[1-9]\d*$/.test(people)) return [];
  const n=BigInt(people), q=balance/n,r=balance%n;
  return [...(r?[{from:1n,to:r,value:q+1n}]:[]),{from:r+1n,to:n,value:q}];
}
