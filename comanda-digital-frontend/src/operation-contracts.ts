import { pagination, uuid } from "./contracts";
import { project } from "./store-contracts";

type Rule = (value:unknown)=>boolean;
type Rules = Record<string,Rule>;
export const canonical = new RegExp("^"+uuid+"$");
const matches = (pattern:RegExp):Rule => v=>typeof v==="string" && pattern.test(v);
const id=matches(canonical);
const integer:Rule=v=>Number.isSafeInteger(v) && Number(v)>=0;
const string:Rule=v=>typeof v==="string";
const text=(max:number):Rule=>v=>typeof v==="string" && v.length>0 && v.trim()===v &&
  [...v].length<=max && !/[\p{Cc}\p{Cs}]/u.test(v);
const nullable=(rule:Rule):Rule=>v=>v===null || rule(v);
const money=matches(/^(0|[1-9]\d{0,17})\.\d{2}$/);
const price=matches(/^(?!0\.00$)(0|[1-9]\d{0,11})\.\d{2}$/);
const method=matches(/^(CASH|PIX|CREDIT_CARD|DEBIT_CARD)$/);
const destination=matches(/^(KITCHEN|BAR)$/);
const productionStatus=matches(/^(PENDING|IN_PROGRESS|READY|DELIVERED)$/);
const serviceType=matches(/^(TABLE|COUNTER)$/);
const state=matches(/^(FREE|OCCUPIED|CLOSING)$/);
const status=matches(/^(OPEN|CLOSING|CLOSED|CANCELLED)$/);
const version=integer;
const exact=(data:unknown,rules:Rules)=>Object.keys(project(data,rules)).length===Object.keys(data as object).length;
const ids:Rule=v=>{
  if(typeof v!=="string") return false;
  const list=v.toLowerCase().split(",");
  return list.length<=50 && list.every(id) && new Set(list).size===list.length;
};
const filters:Record<string,Rules>={
  tables:{state}, categories:{}, products:{categoryId:id,ids}, orders:{serviceType,status:matches(/^(OPEN|CLOSING)$/)},
  cancellations:{bucket:matches(/^(PENDING|HISTORY)$/)}, kitchen:{destination}, "ready-items":{},
};
const collections=new Map([["/cancellations","cancellations"],["/orders/pizzas","pizzas"],["/orders","orders"],["/orders/products","products"],["/orders/categories","categories"],
  ["/orders/tables","tables"],["/orders/ready-items","ready-items"],["/kitchen/items","kitchen"]]);
const order=new RegExp("^/orders/"+uuid+"(?:/(closing|reopen|cancel|batches|payments|transfers))?$");
export function operation(path:string,verb:string) {
  if(path==="/cash-register/shifts") return {name:"openShift",methods:["POST"]};
  if(path==="/cash-register/shifts/current") return {name:"current",methods:["GET"]};
  if(new RegExp("^/orders/items/"+uuid+"/cancellations$").test(path)) return {name:"request",methods:["POST"]};
  if(new RegExp("^/cancellations/"+uuid+"/decision$").test(path)) return {name:"decision",methods:["POST"]};
  const shift=new RegExp("^/cash-register/shifts/"+uuid+"(?:/(movements|close))?$").exec(path);
  if(shift) return shift[1]?{name:shift[1],methods:["POST"]}:{name:"report",methods:["GET"]};
  const collection=collections.get(path);
  if(collection==="orders" && verb==="POST") return {name:"open",methods:["POST"]};
  if(collection) return {name:collection,methods:["GET"]};
  const match=order.exec(path);
  if(match) return match[1]?{name:match[1],methods:["POST"]}:{name:"detail",methods:["GET"]};
  if(new RegExp("^/orders/items/"+uuid+"/deliver$").test(path)) return {name:"deliver",methods:["POST"]};
  if(new RegExp("^/kitchen/items/"+uuid+"/advance$").test(path)) return {name:"advance",methods:["POST"]};
}

export function operationQuery(name:string,params:URLSearchParams) {
  if(name==="pizzas") return params.size===1&&ids(params.get("ids"))?"?"+params.toString():null;
  if(!params.size) return "";
  if(!filters[name]) return null;
  const rest=new URLSearchParams(params);
  for(const [key,rule] of Object.entries(filters[name])) {
    if(rest.has(key) && (rest.getAll(key).length!==1 || !rule(rest.get(key)))) return null;
    rest.delete(key);
  }
  return pagination(rest)===null?null:"?"+params.toString();
}

const rule=matches(/^(HIGHEST_PRICE|AVERAGE_PRICE)$/);
const kind=matches(/^(CRUST|ADDON)$/);
const component=matches(/^(0|[1-9]\d{0,11})\.\d{2}$/);
const unit:Rule=v=>typeof v==="string"&&/^(?!0\.00$)(0|[1-9]\d{0,13})\.\d{2}$/.test(v)
  && BigInt(v.replace(".",""))<=BigInt("2199999999999978");
const array=(rules:Rules):Rule=>v=>Array.isArray(v)&&v.every(row=>exact(row,rules));
const max:Rule=v=>integer(v)&&Number(v)>=1&&Number(v)<=4;
const configuration={pizzaPricingRule:rule,items:array({productId:id,name:string,destination,
  sizes:array({sizeId:id,name:string,maxFlavors:max}),
  flavors:array({flavorId:id,name:string,prices:array({sizeId:id,price})}),
  options:array({optionId:id,name:string,kind,prices:array({sizeId:id,price:component})})})};
const distinct=(min:number,limit:number):Rule=>v=>Array.isArray(v)&&v.length>=min&&v.length<=limit&&v.every(id)
  &&new Set(v.map(value=>value.toLowerCase())).size===v.length;
const selection:Rule=v=>{
  const rules:Rules={sizeId:id,flavorIds:distinct(1,4),addonIds:distinct(0,20),expectedPricingRule:rule};
  const pizza=v as {addonIds:string[];crustId?:string};
  if(Object.hasOwn(pizza,"crustId")) rules.crustId=id;
  return exact(v,rules)&&!pizza.addonIds.some(a=>a.toLowerCase()===pizza.crustId?.toLowerCase());
};
function composition(detail:boolean):Rule {
  const fields:Rules={sizeName:string,
    flavors:array({name:string,fractionNumerator:v=>v===1,fractionDenominator:max,...(detail?{price}:{})}),
    options:array({name:string,kind,...(detail?{price:component}:{})})};
  if(detail) Object.assign(fields,{pricingRule:rule,basePrice:price,addonsPrice:money});
  return v=>exact(v,fields);
}

function line(row:unknown) {
  const rules:Rules={productId:id,quantity:v=>integer(v)&&Number(v)>=1&&Number(v)<=999,expectedUnitPrice:price};
  if(Object.hasOwn(row as object,"pizza")) Object.assign(rules,{pizza:selection,expectedUnitPrice:unit});
  if(Object.hasOwn(row as object,"notes")) rules.notes=text(250);
  return exact(row,rules);
}

const positive:Rule=v=>money(v)&&v!=="0.00";
const rate=matches(/^(?:(?:0|[1-9]\d?)\.\d{2}|100\.00)$/);
const bool:Rule=v=>typeof v==="boolean";
const date=matches(/^\d{4}-\d{2}-\d{2}$/);
const instant=matches(/^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d(?:\.\d{1,9})?Z$/);
const large=matches(/^(0|[1-9]\d{0,18})\.\d{2}$/);
const counted=matches(/^(0|[1-9]\d{0,27})\.\d{2}$/);
const gross=matches(/^(0|[1-9]\d{0,28})\.\d{2}$/);
const signed=matches(/^(?!-0\.00$)-?(0|[1-9]\d{0,28})\.\d{2}$/);
const expectedAmounts:Rule=v=>exact(v,{CASH:signed,PIX:gross,CREDIT_CARD:gross,DEBIT_CARD:gross});
const countedAmounts:Rule=v=>exact(v,{CASH:counted,PIX:counted,CREDIT_CARD:counted,DEBIT_CARD:counted});
const totals:Rule=v=>exact(v,{paymentCount:integer,movementCount:integer,depositAmount:gross,withdrawalAmount:gross,
  cashAppliedAmount:gross,expectedAmounts});
const movement={type:matches(/^(DEPOSIT|WITHDRAWAL)$/),amount:positive,reason:text(250)};
const shift=(closed:boolean):Rule=>v=>exact(v,{shiftId:id,status:s=>s===(closed?"CLOSED":"OPEN"),openedBy:id,
  openedAt:instant,openingFloat:money,operationalDate:date,closedBy:closed?id:x=>x===null,closedAt:closed?instant:x=>x===null,version});
const report=(closed:boolean):Rule=>v=>exact(v,{shift:shift(closed),totals,reconciliation:rows=>Array.isArray(rows)&&
  rows.length===(closed?4:0)&&rows.every((row,i)=>exact(row,{method:m=>m===["CASH","PIX","CREDIT_CARD","DEBIT_CARD"][i],
    expectedAmount:i===0?signed:gross,countedAmount:counted,differenceAmount:signed}))});
const payment={paymentId:id,paymentStatus:matches(/^CONFIRMED$/),method,receivedAmount:positive,appliedAmount:positive,
  changeAmount:money,confirmedAt:instant,receivedBy:id,shiftId:id,operationalDate:date};
const balance={serviceFeeApplied:bool,serviceFeePercentage:rate,serviceFeeAmount:money,total:large,paidAmount:large,remainingBalance:large};
const financial={...balance,serviceFeeApplied:nullable(bool),serviceFeePercentage:nullable(rate),activeShiftId:nullable(id),canReceive:bool,
  payments:(v:unknown)=>Array.isArray(v)&&v.every(p=>exact(p,p.shiftId===null?
    {...payment,shiftId:x=>x===null,operationalDate:x=>x===null}:payment))};

export function operationBody(name:string,input:unknown) {
  const data=input as Record<string,unknown>;
  switch(name) {
    case "transfers":return exact(data,{version,fromTableId:id,toTableId:id,expectedFromLabel:text(50),expectedToLabel:text(50),
      ...("reason" in data?{reason:text(250)}:{})})&&String(data.fromTableId).toLowerCase()!==String(data.toTableId).toLowerCase();
    case "request":return exact(data,{orderId:id,orderVersion:version,itemVersion:version,quantity,reason:text(250),deliveredException:bool});
    case "decision":return exact(data,{orderId:id,itemId:id,orderVersion:version,itemVersion:version,version,
      decision:matches(/^(APPROVE|REJECT)$/),...(data.decision==="REJECT"?{decisionReason:text(250)}:{})});
    case "openShift":return exact(data,{openingFloat:money});
    case "movements":return exact(data,movement);
    case "close":return exact(data,{version,expectedTotals:totals,countedAmounts});
    case "open":return data.serviceType==="TABLE"?exact(data,{serviceType,tableId:id}):exact(data,{serviceType,customerLabel:text(80)});
    case "batches":return exact(data,{version,items:v=>Array.isArray(v)&&v.length>=1&&v.length<=50&&v.every(line)});
    case "cancel":return exact(data,{version,reason:text(250)});
    case "payments":{
      const rules:Rules={version,method,receivedAmount:money};
      if("shiftId" in data) {
        Object.assign(rules,{shiftId:id,receivedAmount:positive});
        if("applyServiceFee" in data || "expectedServiceFeePercentage" in data)
          Object.assign(rules,{applyServiceFee:bool,expectedServiceFeePercentage:rate});
      }
      if("overrideReason" in data || "overridePendingProduction" in data)
        Object.assign(rules,{overrideReason:text(250),overridePendingProduction:(v:unknown)=>v===true});
      return exact(data,rules);
    }
    case "advance":return exact(data,{version,productionStatus:matches(/^(IN_PROGRESS|READY)$/)});
    case "deliver":case "closing":case "reopen":return exact(data,{version});
    default:return false;
  }
}

const orderState={orderId:id,number:matches(/^\d{9}$/),version,status};
const identity={orderId:id,number:orderState.number,serviceType,tableLabel:nullable(string),customerLabel:nullable(string)};
const quantity:Rule=v=>integer(v)&&Number(v)>0&&Number(v)<=999;
const count:Rule=v=>integer(v)&&Number(v)<=999;
const quantities={quantity,validQuantity:count,cancelledQuantity:count};
const transfer={transferId:id,orderId:id,orderVersion:version,fromTableId:id,toTableId:id,fromLabel:text(50),toLabel:text(50),
  transferredBy:id,transferredByName:text(150),transferredAt:instant,reason:nullable(text(250))};
const nil:Rule=v=>v===null;
const request:Rule=v=>{
  const r=v as Record<string,unknown>;
  const pending=r.status==="REQUESTED", rejected=r.status==="REJECTED";
  return exact(v,{requestId:id,itemId:id,quantity,reason:text(250),status:matches(/^(REQUESTED|APPROVED|REJECTED)$/),
    requestedBy:id,requestedByName:text(150),requestedAt:instant,deliveredException:bool,
    decidedBy:pending?nil:id,decidedByName:pending?nil:text(150),decidedAt:pending?nil:instant,
    decisionReason:rejected?text(250):nil,version:x=>x===(pending?0:1)})&&
    (!r.deliveredException||(r.status==="APPROVED"&&r.decidedBy===r.requestedBy&&r.decidedAt===r.requestedAt));
};
const resultRules={orderId:id,orderVersion:version,itemVersion:version,validQuantity:count,cancelledQuantity:count,request};
const summary={...identity,hasPendingCancellation:bool,status,version,openedAt:string,subtotal:money};
const detail={...summary,...financial,tableId:nullable(id),transfers:array(transfer),cancellations:(v:unknown)=>Array.isArray(v)&&v.every(request)};
const item={batchId:id,itemId:id,productName:string,...quantities,pendingCancellation:nullable(v=>exact(v,{quantity})),notes:nullable(string),sentAt:string,destination,productionStatus,version};
const card={...identity,...item,startedAt:nullable(string),readyAt:nullable(string)};
const changed={itemId:id,version,productionStatus,changedAt:string};
const outputs:Record<string,Rules>={
  cancellations:{...identity,...quantities,productName:string,notes:nullable(string),productionStatus,orderVersion:version,itemVersion:version,request},
  orders:summary,tables:{tableId:id,label:string,capacity:integer,state,orderId:nullable(id),number:nullable(orderState.number)},
  products:{id,categoryId:id,name:string,destination,price},categories:{id,name:string},kitchen:card,"ready-items":card,
  open:orderState,closing:orderState,cancel:orderState,reopen:orderState,advance:changed,deliver:changed,
  batches:{...orderState,batchId:id,sentAt:string,subtotal:money,itemIds:v=>Array.isArray(v)&&v.every(id)},
  payments:{...orderState,paymentId:id,paymentStatus:matches(/^CONFIRMED$/),method,receivedAmount:money,
    appliedAmount:money,changeAmount:money,confirmedAt:string},
};
export function operationResult(name:string,data:unknown,http:number,legacy=false) {
  if(http!==(["transfers","request","open","batches","payments","openShift","movements"].includes(name)?201:200)) throw new Error();
  const commands:Record<string,Rule>={
    transfers:v=>exact(v,transfer),request:v=>exact(v,resultRules),decision:v=>exact(v,resultRules),
    openShift:shift(false),current:v=>exact(v,{shift:nullable(shift(false)),lastClosedShiftId:nullable(id)}),
    report:v=>report((v as {shift:{status:string}}).shift.status==="CLOSED")(v),close:report(true),
    movements:v=>exact(v,{...movement,movementId:id,shiftId:id,createdBy:id,occurredAt:instant,operationalDate:date}),
    payments:v=>exact(v,legacy?outputs.payments:{...orderState,...payment,...balance,subtotal:money}),
  };
  if(commands[name]) {
    if(!commands[name](data)) throw new Error();
    return data;
  }
  if(name==="detail"&&!exact(data,{...detail,items:Array.isArray})) throw new Error();
  if(name==="pizzas"){
    if(!exact(data,configuration)) throw new Error();
    return data;
  }
  if(name!=="detail"&&!filters[name]) return project(data,outputs[name]);
  const envelope={...(name==="detail"?detail:{page:integer,size:integer,totalElements:integer}),items:Array.isArray};
  if(["cancellations","kitchen","ready-items","orders"].includes(name)&&!exact(data,envelope)) throw new Error();
  const result=project(data,envelope);
  if(!Array.isArray(result.items)) throw new Error();
  const rules=name==="detail"?{...item,validTotalPrice:money,unitPrice:price,totalPrice:money}:outputs[name];
  const rows=result.items.map(row=>{
    const shape:Rules={...rules};
    if(name==="products"){
      shape.type=matches(/^(SIMPLE|PIZZA)$/);
      if(row.type==="PIZZA") delete shape.price;
    }
    if(["detail","ready-items","kitchen","cancellations"].includes(name)){
      if(row.validQuantity+row.cancelledQuantity!==row.quantity || row.pendingCancellation?.quantity>row.validQuantity ||
        (["ready-items","kitchen"].includes(name)&&!row.validQuantity) ||
        (name==="cancellations"&&row.request.status==="REQUESTED"&&row.request.quantity>row.validQuantity)) throw new Error();
      shape.itemType=matches(/^(SIMPLE|PIZZA)$/);
      if(row.itemType==="PIZZA"){
        shape.pizza=composition(name==="detail");
        if(name==="detail") shape.unitPrice=unit;
      }
    }
    if(["detail","ready-items","kitchen","cancellations","orders","products"].includes(name)&&!exact(row,shape)) throw new Error();
    return project(row,shape);
  });
  if(name==="detail"){
    const cents=(value:unknown)=>BigInt(String(value).replace(".",""));
    let subtotal=0n;
    for(const row of rows){
      const total=cents(row.unitPrice)*BigInt(Number(row.validQuantity));
      if(total!==cents(row.validTotalPrice)||cents(row.unitPrice)*BigInt(Number(row.quantity))!==cents(row.totalPrice)) throw new Error();
      subtotal+=total;
    }
    const pending=rows.some(row=>!!row.pendingCancellation);
    if(subtotal!==cents(result.subtotal)||pending!==result.hasPendingCancellation||(pending&&result.canReceive)||
      (result.serviceType==="TABLE")!==(result.tableId!==null)) throw new Error();
  }
  return {...result,items:rows};
}
