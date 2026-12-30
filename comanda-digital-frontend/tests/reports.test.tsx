// @vitest-environment jsdom
import {DetailModal} from "../src/app/gestao/relatorios/detail";
import {act,cleanup,fireEvent,render,screen,waitFor} from "@testing-library/react";
import {afterEach,it,expect,vi} from "vitest";
import {Dashboard} from "../src/app/gestao/relatorios/dashboard";
import {percentage,step,windowLabel} from "../src/app/gestao/relatorios/calendar";
import {reportQuery,reports} from "../src/report-contracts";
import {Print} from "../src/operations/print";
import type {Detail} from "../src/operations/model";

const context={period:"DAY",date:"2026-12-31",today:"2026-12-31",startDate:"2026-12-31",endDateExclusive:"2027-01-01",
  timezone:"America/Manaus",businessDayStart:"05:00",queriedAt:"2027-01-01T06:00:00Z"};
const summary={context,sales:{closedCount:0,tableCount:0,counterCount:0,subtotal:"0.00",serviceFeeAmount:"0.00",total:"0.00",averageTicket:"0.00"},
  receipts:{paymentCount:0,appliedAmount:"0.00",methods:["CASH","PIX","CREDIT_CARD","DEBIT_CARD"].map(method=>({method,paymentCount:0,appliedAmount:"0.00"}))},
  movements:{depositAmount:"0.00",withdrawalAmount:"0.00"},undated:{hasDecisions:true,hasClosedOrders:false,hasCancelledOrders:false,hasConfirmedPayments:false},
  cancellations:{approvedCount:0,rejectedCount:0,distinctItemCount:0,deliveredExceptionCount:0,cancelledOrderCount:0,cancelledAmount:"0.00",cancelledQuantity:0}};
const page={context,items:[],totalElements:0,page:0,size:20};
afterEach(()=>{cleanup();vi.unstubAllGlobals();});

it("valida mês, ano e corte sem usar o fuso do navegador",()=>{
  expect(step("2026-12-28","WEEK",1)).toBe("2027-01-04");
  expect(step("2024-03-01","DAY",-1)).toBe("2024-02-29");
  expect(windowLabel(context)).toContain("04:59 de 01/01/2027");
  expect(windowLabel({...context,businessDayStart:"00:00"})).toContain("23:59 de 31/12/2026");
  expect(percentage("9007199254740993.01","18014398509481986.02")).toBe(50);
  expect(percentage("0.00","0.00")).toBe(0);
  for(const raw of ["date=2026-02-30","date=2025-02-29","date=9999-12-31","period=DAY&","size=1&&page=0","page","%70age=1&page=1",
    "period=%","size=0","page=21474837","status=OPEN","tenantId=x","period=week","date=0000-01-01"])
    expect(reportQuery("orders","?"+raw)).toBeNull();
  expect(reportQuery("orders","?size=100&page=21474836")).toBe("?size=100&page=21474836");
  expect(reportQuery("summary","?page=0")).toBeNull();
  expect(reportQuery("products","?serviceType=TABLE")).toBeNull();
});

it("projeta apenas o contrato e aceita somas sem teto de 18 dígitos",()=>{
  const total="123456789012345678901234567890.01";
  const data=reports.summary({...summary,secret:true,sales:{...summary.sales,total,secret:true}});
  expect(data.sales.total).toBe(total);
  expect(JSON.stringify(data)).not.toContain("secret");
  for(const value of ["1e3","-0.00","0.0","01.00",2]) expect(()=>reports.summary({...summary,sales:{...summary.sales,total:value}})).toThrow();
  expect(()=>reports.summary({...summary,receipts:{...summary.receipts,methods:[]}})).toThrow();
});

it("descarta resposta invertida, resolve Hoje e mantém cobertura na retomada",async()=>{
  let release!:(r:Response)=>void;
  const fetch=vi.fn().mockImplementationOnce(()=>new Promise<Response>(r=>{release=r;}))
    .mockResolvedValueOnce(Response.json(summary)).mockResolvedValueOnce(new Response(null,{status:503}))
    .mockResolvedValueOnce(Response.json(page)).mockResolvedValueOnce(Response.json({...page,context:{...context,timezone:"UTC"}}));
  vi.stubGlobal("fetch",fetch);
  render(<Dashboard store="Loja"/>);
  fireEvent.click(screen.getByText("Hoje"));
  await screen.findByText("Tentar novamente");
  expect(fetch.mock.calls[1][0]).toBe("/api/reports/summary?period=DAY");
  expect(fetch.mock.calls[2][0]).toContain("date=2026-12-31");
  await act(async()=>release(Response.json({...summary,context:{...context,date:"2001-01-01"}})));
  expect((screen.getByLabelText("Data") as HTMLInputElement).value).toBe(context.date);
  fireEvent.click(screen.getByText("Tentar novamente"));
  await screen.findByText(/Nenhum resultado/);
  expect(screen.getByText("Há histórico sem data operacional")).toBeTruthy();
  fireEvent.click(screen.getByText("Turnos"));
  await screen.findByText(/configuração mudou/);
  expect(screen.queryByText(/Nenhum resultado/)).toBeNull();
});

it("troca de turno não bloqueia impressão histórica mas mudança da mesa bloqueia",async()=>{
  const verify={status:"CLOSED",orderId:crypto.randomUUID(),tableLabel:"01",activeShiftId:null,canReceive:false} as Detail;
  const changed={...verify,activeShiftId:crypto.randomUUID(),canReceive:true};
  vi.stubGlobal("fetch",vi.fn().mockResolvedValueOnce(Response.json(changed)).mockResolvedValueOnce(Response.json({...changed,tableLabel:"02"})));
  const print=vi.fn();
  vi.stubGlobal("print",print);
  render(<Print title="Pré-conta" store="Loja" fresh verify={verify}>Teste</Print>);
  fireEvent.click(screen.getByText("Imprimir pré-conta"));
  await waitFor(()=>expect(print).toHaveBeenCalledOnce());
  fireEvent.click(screen.getByText("Imprimir pré-conta"));
  await screen.findByRole("alert");
  expect(print).toHaveBeenCalledOnce();
});

it("navega por semana e abre somente comandas canceladas sem manter filtro de atendimento",async()=>{
  const fetch=vi.fn(async(url:string)=>{
    const path=new URL(url,"http://localhost");
    const date=path.searchParams.get("date")??context.today;
    const week=path.searchParams.get("period")==="WEEK";
    const window={...context,date,...(week?{period:"WEEK",startDate:"2026-12-28",endDateExclusive:"2027-01-04"}:{})};
    return Response.json({...(/summary$/.test(path.pathname)?summary:page),context:window});
  });
  vi.stubGlobal("fetch",fetch);
  render(<Dashboard store="Loja"/>);
  await screen.findByText(/Nenhum resultado/);
  fireEvent.click(screen.getByText("Semana"));
  await screen.findByText(/28.12.2026 a 03.01.2027/);
  expect(fetch.mock.calls.some(([url])=>url.endsWith("summary?period=WEEK&date=2026-12-31"))).toBe(true);
  fireEvent.click(screen.getByText("Comandas"));
  fireEvent.change(screen.getByLabelText("Atendimento"),{target:{value:"TABLE"}});
  await waitFor(()=>expect(fetch.mock.calls.at(-1)?.[0]).toContain("serviceType=TABLE"));
  fireEvent.click(screen.getByText("Cancelamentos"));
  fireEvent.click(screen.getByText("Ver comandas canceladas"));
  await screen.findByText(/Nenhum resultado/);
  expect(fetch.mock.calls.at(-1)?.[0]).toBe("/api/reports/orders?period=WEEK&date=2026-12-31&page=0&status=CANCELLED");
  fireEvent.click(screen.getByText("Hoje"));
  await screen.findByText(/Nenhum resultado/);
  expect(fetch.mock.calls.at(-2)?.[0]).toBe("/api/reports/summary?period=WEEK");
});

it("desabilita a impressão quando uma comanda ativa troca de turno",async()=>{
  const verify={status:"OPEN",orderId:crypto.randomUUID(),activeShiftId:null,canReceive:false} as Detail;
  vi.stubGlobal("fetch",vi.fn().mockResolvedValue(Response.json({...verify,activeShiftId:crypto.randomUUID()})));
  const print=vi.fn();
  vi.stubGlobal("print",print);
  render(<Print title="Pré-conta" store="Loja" fresh verify={verify}>Teste</Print>);
  fireEvent.click(screen.getByText("Imprimir pré-conta"));
  await screen.findByRole("alert");
  expect(print).not.toHaveBeenCalled();
});

const closedOrder={
  orderId:crypto.randomUUID(),serviceType:"COUNTER",customerLabel:"Almoço",number:"123456789",
  status:"CLOSED",tableLabel:null,closedOperationalDate:context.date,closedAt:context.queriedAt,
  subtotal:"10.00",serviceFeeAmount:"1.00",total:"11.00",
};
it.each([
  ["CLOSED","10.00",true,"Com serviço · 10,00%"],
  ["CLOSED","10.00",false,"Serviço dispensado · 10,00%"],
  ["CLOSED",null,null,"Pagamento anterior ao controle de turnos"],
  ["CANCELLED",null,null,"Comanda encerrada sem consumo"],
] as const)("mostra observação e serviço na tela e na impressão de %s (%s, %s)",async(status,rate,applied,description)=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
  const order={...closedOrder,status,serviceFeePercentage:rate,serviceFeeApplied:applied,serviceFeeAmount:applied?"1.00":"0.00",
    transfers:[],payments:[],paidAmount:"0.00",remainingBalance:"0.00",
    cancellations:[{itemId:"line",requestId:"request",quantity:1,status:"APPROVED",reason:"Motivo interno",
      requestedAt:context.queriedAt,decidedAt:context.queriedAt,requestedByName:"Ana",decidedByName:"Bia"}],
    items:[{itemId:"line",productName:"Pizza",notes:"Sem cebola",quantity:2,validQuantity:1,cancelledQuantity:1,
      unitPrice:"10.00",totalPrice:"20.00",validTotalPrice:"10.00"}]};
  vi.stubGlobal("fetch",vi.fn(async()=>Response.json(order)));
  const print=vi.fn(()=>document.querySelector(".paper")?.textContent);
  vi.stubGlobal("print",print);
  render(<DetailModal target={{id:order.orderId,shift:false}} zone={context.timezone} store="Loja" dismiss={vi.fn()} denied={vi.fn()}/>);
  await screen.findByText("Sem cebola");
  const dialog=screen.getByRole("dialog");
  expect(dialog.textContent).toContain(description);
  expect(dialog.textContent).toContain("02:00:00");
  fireEvent.click(screen.getByText("Imprimir pré-conta"));
  await waitFor(()=>expect(print).toHaveBeenCalledOnce());
  const copy=print.mock.results[0].value;
  expect(copy).toContain(description);
  expect(copy).toContain("Sem cebola");
  expect(copy).toContain("02:00:00");
  expect(copy).not.toContain("Motivo interno");
  fireEvent.click(screen.getByText("Atualizar"));
  await screen.findByText("Sem cebola");
});

it.each(["summary","orders"])("preserva só o mesmo contexto e bloqueia detalhe após 503 em %s",async(view)=>{
  let fail="";
  const fetch=vi.fn(async(url:string)=>{
    const path=new URL(url,"http://localhost").pathname;
    if(fail&&path.endsWith(fail))return new Response(null,{status:503});
    return Response.json(path.endsWith("summary")?summary:path.endsWith("orders")?
      {...page,items:[closedOrder],totalElements:1}:page);
  });
  vi.stubGlobal("fetch",fetch);
  render(<Dashboard store="Loja"/>);
  fireEvent.click(await screen.findByText("Comandas"));
  await screen.findByText("Ver comanda");
  fail=view;
  fireEvent.click(screen.getByText("Atualizar"));
  expect((await screen.findByRole("alert")).textContent).toContain("Dados desatualizados");
  expect(screen.getByText("Vendas fechadas")).toBeTruthy();
  expect(screen.getByText(/Almoço/)).toBeTruthy();
  const detail=screen.getByText("Ver comanda");
  expect(detail.matches(":disabled")).toBe(true);
  fireEvent.click(detail);
  expect(screen.queryByRole("dialog")).toBeNull();
  expect(screen.queryByText("Imprimir pré-conta")).toBeNull();
  fail="";
  fireEvent.click(screen.getByText("Tentar novamente"));
  expect((await screen.findByText("Ver comanda")).matches(":disabled")).toBe(false);
  fail="summary";
  fireEvent.click(screen.getByText("Semana"));
  await screen.findByRole("alert");
  expect(screen.queryByText("Vendas fechadas")).toBeNull();
  expect(screen.queryByText(/Almoço/)).toBeNull();
  expect(screen.queryByText(/desatualizados/)).toBeNull();
});
