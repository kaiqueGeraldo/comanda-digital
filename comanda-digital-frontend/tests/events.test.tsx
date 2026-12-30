// @vitest-environment jsdom
import {act,cleanup,fireEvent,render,screen} from "@testing-library/react";
import {beforeEach,afterEach,it,expect,vi} from "vitest";
import {Workstation} from "../src/operations/workstation";
import type {Identity} from "../src/session";

const id=crypto.randomUUID();
const user:Identity={id,name:"Ana",email:"a@example.test",role:"CASHIER",tenantId:id,tenantName:"Loja",mustChangePassword:false};
const item={itemId:id,destination:"BAR",productionStatus:"READY",version:1,sentAt:new Date().toISOString(),unitPrice:"6.00",totalPrice:"6.00"};
const summary={orderId:id,serviceType:"TABLE",tableLabel:"01",status:"OPEN",version:1,number:"123456789",subtotal:"6.00"};
const paths:string[]=[];
let reject=0;
let version=1;
let block:Promise<void>|undefined;
const sources:Source[]=[];
class Source extends EventTarget {
  onopen?:()=>void;
  onerror?:()=>void;
  close=vi.fn();
  constructor(readonly url:string) {super();sources.push(this);}
  open(){this.onopen?.();this.dispatchEvent(new MessageEvent("heartbeat",{data:"{}"}));}
  signal(type="ITEM_READY",eventId=crypto.randomUUID()){
    this.dispatchEvent(new MessageEvent("change",{data:JSON.stringify({
      type,eventId,occurredAt:new Date().toISOString(),orderId:id,itemId:id,destination:"BAR",...(type==="ORDER_BATCH_SENT"?{batchId:id,items:[item]}:{}),
    })}));
  }
}
const tick=(ms=0)=>act(()=>vi.advanceTimersByTimeAsync(ms));
beforeEach(()=>{
  vi.useFakeTimers();
  vi.spyOn(Math,"random").mockReturnValue(0.5);
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
  vi.stubGlobal("EventSource",Source);
  vi.stubGlobal("fetch",async(path:string)=>{
    paths.push(path);
    if(path.endsWith("/tickets")) return reject?new Response(null,{status:reject}):
      Response.json({ticket:crypto.randomUUID(),streamUrl:"https://api.example.test/events/stream"},{status:201});
    if(block) await block;
    if(path.startsWith("/api/cancellations")) return Response.json({page:0,size:20,totalElements:1,items:[{
      ...summary,orderVersion:version,itemVersion:1,validQuantity:1,cancelledQuantity:0,quantity:1,productName:"Café",
      request:{requestId:id,itemId:id,version:0,requestedByName:"Ana",requestedAt:new Date().toISOString(),
        quantity:1,status:"REQUESTED",reason:"Duplicado"}}]});
    if(path.endsWith(id)) return Response.json({...summary,version,items:[item],canReceive:true,activeShiftId:id,payments:[],serviceFeePercentage:"10.00"});
    return Response.json({items:path.startsWith("/api/kitchen")?[item]:path.startsWith("/api/orders?")?[summary]:[],
      page:0,size:100,totalElements:1});
  });
});
afterEach(()=>{
  cleanup();vi.useRealTimers();vi.restoreAllMocks();vi.unstubAllGlobals();
  paths.length=sources.length=reject=0;version=1;block=undefined;
});

it("bloqueia em T=0, agrega 150 ms e descarta a leitura em voo",async()=>{
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  fireEvent.click(screen.getByText(/Mesa 01/));
  await tick();
  fireEvent.click(screen.getByLabelText("Pix"));
  fireEvent.click(screen.getByLabelText("Sem serviço"));
  fireEvent.change(screen.getByLabelText("Valor recebido"),{target:{value:"6"}});
  fireEvent.click(screen.getByText("Quitar comanda"));
  const confirm=screen.getByText("Confirmar");
  expect(confirm.matches(":disabled")).toBe(false);
  paths.length=0;
  act(()=>sources[0].signal());
  expect(confirm.matches(":disabled")).toBe(true);
  await tick(100);
  act(()=>sources[0].signal());
  await tick(49);
  expect(paths).toHaveLength(0);
  let release!:()=>void;
  block=new Promise(resolve=>{release=resolve;});
  await tick(1);
  expect(paths).toHaveLength(1);
  act(()=>sources[0].signal());
  version++;
  release();
  await tick();
  expect(paths).toEqual(Array(2).fill("/api/orders/"+id));
  expect(confirm.matches(":disabled")).toBe(true);
});

it("suspende o polling, troca ticket com backoff e pausa em aba oculta",async()=>{
  render(<Workstation user={{...user,role:"WAITER"}} area="salao"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  paths.length=0;
  await tick(15000);
  expect(paths).toEqual([]);
  act(()=>sources[0].signal());
  await tick(150);
  expect(paths).toEqual(["/api/orders/ready-items?size=1"]);
  for(const delay of [1000,2000,4000,8000,16000,30000]){
    const n=sources.length;
    act(()=>sources[n-1].onerror?.());
    expect(sources[n-1].close).toHaveBeenCalledOnce();
    await tick(delay-1);
    expect(sources).toHaveLength(n);
    await tick(1);
    expect(sources).toHaveLength(n+1);
    expect(sources[n].url!==sources[n-1].url).toBe(true);
  }
  const hidden=vi.spyOn(document,"hidden","get").mockReturnValue(true);
  fireEvent(document,new Event("visibilitychange"));
  paths.length=0;
  await tick(45000);
  expect(paths).toEqual([]);
  hidden.mockReturnValue(false);
  fireEvent(document,new Event("visibilitychange"));
  await tick();
  expect(screen.getByRole("status").textContent).toBe("Conectando");
  expect(paths).toContain("/api/events/tickets");
});

it.each([401,403])("interrompe todas as leituras após %i",async(status)=>{
  reject=status;
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  paths.length=0;
  await tick(60000);
  expect(paths).toEqual([]);
  expect(screen.getByRole("alert")).toBeTruthy();
});

it("emite um pulso por lote compatível e expira o destaque sem mover a página",async()=>{
  const start=vi.fn(),close=vi.fn(async()=>{});
  vi.stubGlobal("AudioContext",class {
    state="running";close=close;
    async resume(){}
    createOscillator(){return {frequency:{value:0},connect:vi.fn(),start,stop:vi.fn()};}
    createGain(){return {gain:{setValueAtTime:vi.fn(),exponentialRampToValueAtTime:vi.fn()},connect:vi.fn()};}
  });
  render(<Workstation user={{...user,role:"KITCHEN"}} area="cozinha"/>);
  await tick();
  act(()=>sources[0].open());
  fireEvent.click(screen.getByText("Ativar som"));
  await tick();
  expect(start).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole("button",{name:"Cozinha"}));
  act(()=>sources[0].signal("ORDER_BATCH_SENT"));
  expect(start).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole("button",{name:"Bar"}));
  act(()=>{sources[0].signal("ORDER_BATCH_SENT",id);sources[0].signal("ORDER_BATCH_SENT",id);});
  await tick();
  expect(start).toHaveBeenCalledOnce();
  expect(screen.getByText("Novo")).toBeTruthy();
  await tick(10000);
  expect(screen.queryByText("Novo")).toBeNull();
  fireEvent.click(screen.getByText("Som ativo"));
  expect(close).toHaveBeenCalledOnce();
});

it("respeita Retry-After mesmo em online, expira heartbeat e ignora callbacks antigos",async()=>{
  const api=globalThis.fetch;
  let limited=true;
  vi.stubGlobal("fetch",async(path:string,opts?:RequestInit)=>{
    if(limited && path.endsWith("/tickets")){
      limited=false;
      return new Response(null,{status:429,headers:{"Retry-After":"7"}});
    }
    return api(path,opts);
  });
  render(<Workstation user={user} area="caixa"/>);
  await tick(2000);
  fireEvent(window,new Event("online"));
  await tick(4999);
  expect(sources).toHaveLength(0);
  await tick(1);
  expect(sources).toHaveLength(1);
  act(()=>sources[0].onopen?.());
  await tick(10000);
  expect(sources[0].close).toHaveBeenCalledOnce();
  await tick(2000);
  act(()=>sources[1].open());
  await tick();
  paths.length=0;
  act(()=>sources[0].onerror?.());
  await tick(34999);
  expect(paths).toEqual([]);
  await tick(1);
  expect(sources[1].close).toHaveBeenCalledOnce();
  expect(paths.sort()).toEqual(["/api/cash-register/shifts/current","/api/orders?size=100&page=0"]);
});

it.each([401,403])("para ao receber %i na leitura mesmo com canal saudável",async(status)=>{
  const api=globalThis.fetch;
  let denied=false;
  vi.stubGlobal("fetch",(path:string,opts?:RequestInit)=> denied ? Promise.resolve(Response.json({}, {status})) : api(path,opts));
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  denied=true;
  act(()=>sources[0].open());
  await tick();
  expect(sources[0].close).toHaveBeenCalledOnce();
  paths.length=0;
  await tick(60000);
  expect(paths).toEqual([]);
  expect(screen.getByRole("alert")).toBeTruthy();
});

it("rejeita páginas inconsistentes e tenta só a leitura com falha",async()=>{
  const api=globalThis.fetch;
  let cycles=0;
  vi.stubGlobal("fetch",(path:string,opts?:RequestInit)=>{
    if(!path.includes("/orders?")) return api(path,opts);
    const page=Number(new URL(path,"https://example.test").searchParams.get("page"));
    if(!page) cycles++;
    const row=page && cycles>2 ? {...summary,orderId:crypto.randomUUID(),tableLabel:"02"} : summary;
    return Promise.resolve(Response.json({page,size:1,totalElements:2,items:[row]}));
  });
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  expect(screen.getByRole("alert")).toBeTruthy();
  expect(screen.queryByText(/Mesa 01/)).toBeNull();
  await tick(2000);
  expect(screen.getByText(/Mesa 02/)).toBeTruthy();
  expect(cycles).toBe(3);
  expect(sources).toHaveLength(1);
});

it("reconcilia na queda e só no ciclo de 5 s durante as falhas em 1 e 3 s",async()=>{
  render(<Workstation user={{...user,role:"KITCHEN"}} area="cozinha"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  const status=screen.getByText("Conectado",{selector:'[role="status"]'});
  expect(status.closest("button")).toBeNull();
  expect(status.parentElement?.querySelectorAll("button")).toHaveLength(1);
  paths.length=0;
  const reads=()=>paths.filter(path=>path.startsWith("/api/kitchen/items"));
  for (const [index,delay] of [0,1000,2000].entries()) {
    await tick(delay);
    act(()=>sources[index].onerror?.());
    await tick();
    expect(reads()).toHaveLength(1);
  }
  await tick(1999);
  expect(reads()).toHaveLength(1);
  await tick(1);
  expect(reads()).toHaveLength(2);
});

it("volta da aba oculta em Conectando até a abertura da nova assinatura",async()=>{
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  const status=screen.getByRole("status");
  expect(status.textContent).toBe("Conectado");
  const hidden=vi.spyOn(document,"hidden","get").mockReturnValue(true);
  fireEvent(document,new Event("visibilitychange"));
  hidden.mockReturnValue(false);
  fireEvent(document,new Event("visibilitychange"));
  await tick();
  expect(status.textContent).toBe("Conectando");
  act(()=>sources[1].open());
  await tick();
  expect(status.textContent).toBe("Conectado");
});

it("libera o áudio e mantém o botão desligado quando resume é recusado",async()=>{
  const close=vi.fn(async()=>{});
  vi.stubGlobal("AudioContext",class {
    close=close;
    async resume(){throw new Error("Som bloqueado");}
  });
  render(<Workstation user={{...user,role:"KITCHEN"}} area="cozinha"/>);
  await tick();
  const button=screen.getByRole("button",{name:"Ativar som"});
  fireEvent.click(button);
  await tick();
  expect(screen.getByText("Som indisponível")).toBeTruthy();
  expect(button.getAttribute("aria-pressed")).toBe("false");
  expect(close).toHaveBeenCalledOnce();
});

it("fecha imediatamente ao receber change com JSON malformado",async()=>{
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  act(()=>{sources[0].dispatchEvent(new MessageEvent("change",{data:"{"}));});
  expect(sources[0].close).toHaveBeenCalledOnce();
  expect(sources).toHaveLength(1);
  await tick(1000);
  expect(sources).toHaveLength(2);
});

it.each(["caixa","cancelamentos","cozinha"] as const)("CD-008 · %s bloqueia clique e Enter já em T=0",async area=>{
  render(<Workstation user={{...user,role:"MANAGER"}} area={area}/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  if(area==="caixa"){
    fireEvent.click(screen.getByText(/Mesa 01/));
    await tick();
    fireEvent.click(screen.getByLabelText("Pix"));
    fireEvent.click(screen.getByLabelText("Sem serviço"));
    fireEvent.change(screen.getByLabelText("Valor recebido"),{target:{value:"6"}});
    fireEvent.click(screen.getByText("Quitar comanda"));
  }
  if(area==="cancelamentos") fireEvent.click(screen.getByText("Aprovar"));
  const button=screen.getByText(area==="cozinha"?"Marcar como pronto":"Confirmar");
  expect(button.matches(":disabled")).toBe(false);
  paths.length=0;
  act(()=>sources[0].signal("CANCELLATION_REQUESTED"));
  expect(button.matches(":disabled")).toBe(true);
  fireEvent.keyDown(button,{key:"Enter"});
  fireEvent.click(button);
  if(area==="cozinha") expect(screen.getByText(/consultando quantidade/)).toBeTruthy();
  await tick(100);
  act(()=>sources[0].signal("CANCELLATION_APPROVED"));
  version++;
  await tick(49);
  expect(paths).toEqual([]);
  await tick(1);
  expect(paths.length).toBe(area==="caixa"?2:1);
  expect(screen.queryByText(/consultando quantidade/)).toBeNull();
  expect(button.matches(":disabled")).toBe(area!=="cozinha");
});

it("CD-008 não libera decisão após GET anterior à invalidação ou falha REST",async()=>{
  const api=globalThis.fetch;
  let failure=false;
  vi.stubGlobal("fetch",async(path:string,init?:RequestInit)=>{
    if(failure&&path.startsWith("/api/cancellations")) return Response.json({}, {status:503});
    return api(path,init);
  });
  render(<Workstation user={{...user,role:"MANAGER"}} area="cancelamentos"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  fireEvent.click(screen.getByText("Aprovar"));
  const confirm=screen.getByText("Confirmar");
  let release!:()=>void;
  block=new Promise(resolve=>{release=resolve;});
  act(()=>sources[0].signal("ITEM_READY"));
  await tick(150);
  act(()=>sources[0].signal("CANCELLATION_APPROVED"));
  failure=true;
  release();
  await tick();
  expect(confirm.matches(":disabled")).toBe(true);
  fireEvent.click(confirm);
  expect(paths.some(path=>path.endsWith("/decision"))).toBe(false);
  failure=false;
  version++;
  await tick(1000);
  expect(confirm.matches(":disabled")).toBe(true);
});
