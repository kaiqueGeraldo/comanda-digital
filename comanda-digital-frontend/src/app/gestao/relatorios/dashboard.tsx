"use client";

import {useState,type ReactNode} from "react";
import {RefreshCw} from "lucide-react";
import {Badge,Button,Card,EmptyState,Input,Select} from "../../../components/ui";
import {identify,labels,methods,money} from "../../../operations/model";
import {cents} from "../../../operations/settlement";
import type {Summary,Page} from "../../../report-contracts";
import {available,compatible,display,percentage,periods,step,time,windowLabel} from "./calendar";
import {DetailModal,type Target} from "./detail";
import {useRead} from "./read";

const sections={products:"Produtos mais vendidos",shifts:"Turnos",orders:"Comandas",cancellations:"Cancelamentos"};
type Section=keyof typeof sections;
const headings={
  products:["Produto","Categoria atual","Unidades válidas","Receita"],
  shifts:["Abertura e responsável","Movimentações","Parcelas e aplicado","Conferência"],
  orders:["Comanda","Fechamento","Consumo e serviço","Total"],
  cancellations:["Comanda e produto","Solicitação","Decisão","Valor cancelado"],
};
const coverage={hasClosedOrders:"vendas",hasCancelledOrders:"comandas canceladas",hasConfirmedPayments:"recebimentos",hasDecisions:"decisões"};

function Overview({summary}:{summary:Summary}){
  const {sales:s,receipts:r,movements:m,undated}=summary;
  const missing=Object.keys(coverage).filter(k=>undated[k as keyof typeof coverage]).map(k=>coverage[k as keyof typeof coverage]);
  return <>
    {missing.length>0&&<div className="coverage"><strong>Há histórico sem data operacional</strong>
      <p>Registros sem dia ficam fora dos períodos nos seguintes grupos — {missing.join(", ")}.</p></div>}
    <div className="report-grid">
      <Card><h2>Vendas fechadas</h2><p>Por data de fechamento</p>
        <strong className="amount">{money(s.total)}</strong>
        <p>{s.closedCount} comandas · {s.tableCount} mesa · {s.counterCount} balcão</p>
        <dl>{[["Subtotal",s.subtotal],["Serviço",s.serviceFeeAmount],["Ticket médio",s.averageTicket]].map(([name,value])=>
          <div key={name} className="row"><dt>{name}</dt><dd>{money(value)}</dd></div>)}</dl>
        <p>Uma venda pode incluir parcelas de outros dias. Compare os totais sem somá-los.</p>
      </Card>
      <Card><h2>Recebimentos confirmados</h2><p>Por confirmação · {r.paymentCount} parcelas</p>
        <strong className="amount">{money(r.appliedAmount)}</strong>
        {r.methods.map(m=>{
          const share=percentage(m.appliedAmount,r.appliedAmount);
          return <div key={m.method}><div className="row"><span>{methods[m.method]} ({m.paymentCount})</span>
            <strong>{money(m.appliedAmount)} · {share.toLocaleString("pt-BR")}%</strong></div>
            <div className="bar" aria-hidden><div style={{width:share+"%"}}/></div></div>;
        })}
      </Card>
    </div>
    <Card className="row"><h2>Movimentações</h2><strong>Suprimentos {money(m.depositAmount)}</strong>
      <strong>Sangrias {money(m.withdrawalAmount)}</strong></Card>
  </>;
}

function Results({data,section,open,blocked}:{blocked:boolean;data:Page;section:Section;open:(target:Target)=>void}){
  const zone=data.context.timezone;
  const detail=(id:string)=><button disabled={blocked} onClick={()=>open({id,shift:false})}>Ver comanda</button>;
  function cells(row:Page["items"][number]):[string,ReactNode[]] {
    if("productId" in row) return [row.productId,[<><strong>{row.productName}</strong><p>{row.itemType==="PIZZA"?"Pizza":"Simples"}</p></>,
      row.currentCategoryName,row.validQuantity,money(row.revenue)]];
    if("requestId" in row) return [row.requestId,[<>Nº {row.number}<p>{row.quantity} × {row.productName}</p></>,
      <>{row.requestedByName}<p>{time(row.requestedAt,zone)}</p></>,
      <><Badge state={row.status}>{labels[row.status]}</Badge>{row.deliveredException&&<strong> Exceção entregue</strong>}
        <p>{row.decidedByName} · {time(row.decidedAt,zone)}</p>Dia {display(row.decidedOperationalDate)}</>,
      <>{money(row.cancelledAmount)}{detail(row.orderId)}</>]];
    if("orderId" in row) return [row.orderId,[<><strong>{identify(row)}</strong><p><Badge state={row.status}>{row.status==="CLOSED"?"Paga":"Cancelada"}</Badge></p></>,
      <>Dia {display(row.closedOperationalDate)}<p>{time(row.closedAt,zone)}</p></>,
      <>Subtotal {money(row.subtotal)}<p>Serviço {money(row.serviceFeeAmount)}</p></>,<>{money(row.total)}{detail(row.orderId)}</>]];
    return [row.shiftId,[<><strong>Dia {display(row.operationalDate)}</strong><p>{row.openedByName} · {time(row.openedAt,zone)}</p>
      {row.closedAt?<p>Fechado por {row.closedByName} · {time(row.closedAt,zone)}</p>:<Badge state="OPEN">Aberto · parcial</Badge>}</>,
      <>Fundo {money(row.openingFloat)}<p>Suprimentos {money(row.movements.depositAmount)}</p>Sangrias {money(row.movements.withdrawalAmount)}</>,
      row.methods.map(m=><p key={m.method}>{methods[m.method]} ({m.paymentCount}) · {money(m.appliedAmount)}</p>),
      row.status==="OPEN"?"Em andamento":<>{row.reconciliation.map(l=>{
        const delta=cents(l.differenceAmount);
        return <p key={l.method}>{methods[l.method]} · {delta===0n?"Conferido":(delta>0n?"Sobra +":"Falta ")+money(l.differenceAmount)}</p>;
      })}<button disabled={blocked} onClick={()=>open({id:row.shiftId,shift:true})}>Ver conferência</button></>]];
  }
  const headers=headings[section];
  return <>
    <p>Lista consultada em {time(data.context.queriedAt,zone)}</p>
    {!data.items.length?<EmptyState>{sections[section]} · Nenhum resultado neste período e filtros.</EmptyState>:
      <table className="card" aria-label={sections[section]}>
        <thead><tr>{headers.map(h=><th key={h} scope="col">{h}</th>)}</tr></thead>
        <tbody>{data.items.map(row=>{
          const [id,values]=cells(row);
          return <tr key={id}>{values.map((value,i)=><td key={headers[i]} data-label={headers[i]}>{value}</td>)}</tr>;
        })}</tbody>
      </table>}
  </>;
}

export function Dashboard({store}:{store:string}){
  const [period,setPeriod]=useState("DAY"),[date,setDate]=useState("");
  const [section,select]=useState<Section>("products"),[page,setPage]=useState(0);
  const [status,setStatus]=useState(""),[service,setService]=useState("");
  const [generation,refresh]=useState(0),[retry,repeat]=useState(0);
  const [target,open]=useState<Target>();
  const [denied,revoke]=useState(false);
  const summary=useRead<Summary>("reports/summary?period="+period+(date?"&date="+date:""),generation);
  const data=summary?.data,c=data?.context;
  const filters=section==="orders"?(status?"&status="+status:"")+(service?"&serviceType="+service:""):"";
  const list=useRead<Page>(c?"reports/"+section+"?period="+period+"&date="+c.date+"&page="+page+filters:"",generation+retry,undefined,summary?.error);
  const blocked=!!(summary?.error||list?.error);
  const rows=list?.data;
  const mismatch=c&&rows&&(!compatible(c,rows.context)||rows.page!==page);
  const prev=c?step(c.startDate,period,-1):"",next=c?step(c.startDate,period,1):"";
  function update(anchor=date,unit=period){
    setDate(anchor);setPeriod(unit);setPage(0);refresh(generation+1);open(undefined);
  }
  function change(tab:Section){if(section!==tab||page!==0)repeat(retry+1);select(tab);setPage(0);}
  if(denied||summary?.denied||list?.denied) return <p role="alert">Acesso encerrado.</p>;
  return <section className="reports" aria-label="Relatórios">
    <header className="row"><div><h1>Relatórios</h1><p>{store}</p></div>
      <Button onClick={()=>update()}><RefreshCw/>Atualizar</Button></header>
    <Card>
      <div className="controls">
        {Object.entries(periods).map(([unit,name])=><button key={unit} aria-pressed={unit===period}
          disabled={!!c&&!available(c.date,unit)} onClick={()=>update(c?.date??date,unit)}>{name}</button>)}
        <label>Data<Input type="date" min="0001-01-01" max={period==="YEAR"?"9998-12-31":period==="MONTH"?"9999-11-30":period==="WEEK"?"9999-12-26":"9999-12-30"} value={date||c?.date||""}
          onChange={e=>{if(e.target.value&&e.target.validity.valid)update(e.target.value);}}/></label>
      </div>
      <div className="controls"><button disabled={!prev} onClick={()=>update(prev)}>Anterior</button>
        <button onClick={()=>update("")}>Hoje</button>
        <button disabled={!next||!step(next,period,1)} onClick={()=>update(next)}>Próxima</button></div>
      {c&&<><strong>{windowLabel(c)}</strong><p>Resumo consultado em {time(c.queriedAt,c.timezone)} · {c.timezone} · Início às {c.businessDayStart}</p>
        <p>Horários pelo corte atual. Datas operacionais preservadas.</p></>}
    </Card>
    <p role="status">{!summary?"Consultando resumo…":data&&!summary.error&&!list?"Consultando lista…":""}</p>
    {summary?.error&&<div role="alert">Não foi possível consultar o período. {data&&"Dados desatualizados. "}<button onClick={()=>update()}>Tentar novamente</button></div>}
    {data&&c&&<>
      <Overview summary={data}/>
      <nav aria-label="Seções do relatório" className="controls">{Object.entries(sections).map(([key,name])=>
        <button key={key} disabled={summary?.error} aria-pressed={section===key} onClick={()=>change(key as Section)}>{name}</button>)}</nav>
      {section==="products"&&<p>Por receita sem serviço, depois por unidades válidas. Nome do último lançamento válido e categoria atual.</p>}
      {section==="shifts"&&<p>Turno inteiro por abertura · inclui lançamentos de outros dias.</p>}
      {section==="orders"&&<div className="controls"><label>Situação<Select disabled={summary?.error} value={status} onChange={e=>{setStatus(e.target.value);setPage(0);repeat(retry+1);}}>
        <option value="">Todas</option><option value="CLOSED">Pagas</option><option value="CANCELLED">Canceladas</option></Select></label>
        <label>Atendimento<Select disabled={summary?.error} value={service} onChange={e=>{setService(e.target.value);setPage(0);repeat(retry+1);}}>
          <option value="">Todos</option><option value="TABLE">Mesa</option><option value="COUNTER">Balcão</option></Select></label></div>}
      {section==="cancellations"&&<Card>
        <h2>Cancelamentos por decisão</h2>
        <p>{data.cancellations.approvedCount} aprovações · {data.cancellations.deliveredExceptionCount} exceções entregues · {data.cancellations.rejectedCount} rejeições</p>
        <strong>{data.cancellations.distinctItemCount} itens distintos · {data.cancellations.cancelledQuantity} unidades · {money(data.cancellations.cancelledAmount)}</strong>
        <p>{data.cancellations.cancelledOrderCount} comandas canceladas por encerramento</p>
        <button disabled={summary?.error} onClick={()=>{setStatus("CANCELLED");setService("");change("orders");}}>Ver comandas canceladas</button>
      </Card>}
      {!summary?.error&&list?.error&&<div role="alert">Erro na lista. {rows&&"Dados desatualizados. "}<button onClick={()=>repeat(retry+1)}>Tentar novamente</button></div>}
      {mismatch?<p role="alert">O período ou a configuração mudou. Atualize o relatório.</p>:rows&&<>
        <Results blocked={blocked} data={rows} section={section} open={open}/>
        <nav aria-label="Paginação"><button aria-label="Página anterior" disabled={summary?.error||!page} onClick={()=>{setPage(page-1);repeat(retry+1);}}>Anterior</button>
          <span>Página {page+1} de {Math.max(1,Math.ceil(rows.totalElements/rows.size))} · {rows.totalElements} registros</span>
          <button aria-label="Próxima página" disabled={summary?.error||(page+1)*rows.size>=rows.totalElements||page>=21474836} onClick={()=>{setPage(page+1);repeat(retry+1);}}>Próxima</button></nav>
        {target&&!blocked&&<DetailModal target={target} denied={()=>revoke(true)} store={store} zone={c.timezone} dismiss={()=>open(undefined)}/>}
      </>}
    </>}
  </section>;
}
