// @vitest-environment jsdom
import {cleanup,fireEvent,render,screen,within} from "@testing-library/react";
import {afterEach,beforeEach,it,expect,vi} from "vitest";
import {Checkout} from "../src/operations/checkout";
import {Reconciliation,Register,type Report} from "../src/operations/register";
import type {Detail} from "../src/operations/model";

beforeEach(()=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
});
afterEach(cleanup);
it("descarta dados do suprimento cancelado antes de abrir uma sangria",()=>{
  const shift={shiftId:crypto.randomUUID(),status:"OPEN",version:0,openingFloat:"0.00",
    openedAt:new Date().toISOString(),closedAt:"",operationalDate:"2026-12-29"};
  const confirm=vi.fn();
  render(<Register current={{shift,lastClosedShiftId:null}} confirm={confirm} select={vi.fn()} disabled={false}/>);
  fireEvent.click(screen.getByText("Suprimento"));
  fireEvent.change(screen.getByLabelText("Valor"),{target:{value:"50"}});
  fireEvent.change(screen.getByLabelText("Motivo"),{target:{value:"Fundo adicional"}});
  fireEvent.click(screen.getByRole("button",{name:"Fechar"}));
  fireEvent.click(screen.getByText("Sangria"));
  for(const field of ["Valor","Motivo"]) expect((screen.getByLabelText(field) as HTMLInputElement).value).toBe("");
  expect(screen.getByText("Revisar").matches(":disabled")).toBe(true);
  expect(confirm).not.toHaveBeenCalled();
});
const order:Detail={tableId:crypto.randomUUID(),hasPendingCancellation:false,transfers:[],cancellations:[],orderId:crypto.randomUUID(),status:"OPEN",tableLabel:"01",number:"123456789",
  customerLabel:null,serviceType:"TABLE",version:1,subtotal:"156.00",serviceFeeApplied:null,serviceFeeAmount:"0.00",
  serviceFeePercentage:"10.00",activeShiftId:crypto.randomUUID(),total:"156.00",paidAmount:"0.00",
  remainingBalance:"156.00",payments:[],canReceive:true,items:[{itemType:"SIMPLE",validTotalPrice:"156.00",validQuantity:26,cancelledQuantity:0,pendingCancellation:null,quantity:26,productName:"Café",
    sentAt:new Date().toISOString(),itemId:crypto.randomUUID(),notes:null,unitPrice:"6.00",totalPrice:"156.00",
    productionStatus:"PENDING",version:0,destination:"BAR"}]};
it("identifica encerramento por cancelamento total sem indicar pagamento legado",()=>{
  const cancelled:Detail={...order,status:"CANCELLED",serviceFeePercentage:null,canReceive:false,
    subtotal:"0.00",total:"0.00",remainingBalance:"0.00",payments:[],
    items:[{...order.items[0],validQuantity:0,cancelledQuantity:26,validTotalPrice:"0.00"}]};
  render(<Checkout order={cancelled} store="Loja" manager checkout act={vi.fn()} fresh disabled={false}/>);
  expect(screen.getByText(/Comanda encerrada sem consumo/)).toBeTruthy();
  expect(screen.queryByText(/Pagamento anterior ao controle de turnos/)).toBeNull();
});

it("garçom recebe parcial em sheet sem exceção e sem controles do turno",()=>{
  const act=vi.fn();
  render(<Checkout order={order} store="Loja" manager={false} checkout={false} act={act} fresh disabled={false}/>);
  fireEvent.click(screen.getByText("Receber"));
  const sheet=within(screen.getByRole("dialog"));
  fireEvent.click(sheet.getByLabelText("Com serviço"));
  fireEvent.click(sheet.getByLabelText("Pix"));
  fireEvent.change(sheet.getByLabelText("Valor recebido"),{target:{value:"60"}});
  fireEvent.click(sheet.getByText("Registrar parcial"));
  expect(act).toHaveBeenCalledWith("payments",{shiftId:order.activeShiftId,version:1,applyServiceFee:true,
    expectedServiceFeePercentage:"10.00",receivedAmount:"60.00",method:"PIX"},expect.stringContaining("111,60"));
  fireEvent.click(screen.getByText("Receber"));
  fireEvent.change(screen.getByLabelText("Valor recebido"),{target:{value:"171,60"}});
  expect(screen.getByText("Quitar comanda").matches(":disabled")).toBe(true);
  expect(screen.queryByText(/Fechar com preparo|Sangria/)).toBeNull();
});
it("gestor precisa justificar preparo pendente e confere troco",()=>{
  const act=vi.fn();
  render(<Checkout order={order} store="Loja" manager checkout act={act} fresh disabled={false}/>);
  fireEvent.click(screen.getByLabelText("Sem serviço"));
  fireEvent.click(screen.getByLabelText("Dinheiro"));
  fireEvent.change(screen.getByLabelText("Valor recebido"),{target:{value:"160"}});
  fireEvent.click(screen.getByLabelText("Fechar com preparo pendente"));
  fireEvent.change(screen.getByLabelText("Motivo da exceção"),{target:{value:"Viagem"}});
  fireEvent.click(screen.getByText("Quitar comanda"));
  expect(act).toHaveBeenCalledWith("payments",expect.objectContaining({overrideReason:"Viagem",
    overridePendingProduction:true}),expect.stringContaining("Troco R$ 4,00"));
});
it("conferência preserva contagens e exige revisão de mudança compensada",()=>{
  const report={shift:{shiftId:crypto.randomUUID(),status:"OPEN",openingFloat:"100.00",version:0},
    totals:{paymentCount:0,movementCount:0,cashAppliedAmount:"0.00",depositAmount:"0.00",withdrawalAmount:"0.00",
      expectedAmounts:{CASH:"100.00",PIX:"0.00",CREDIT_CARD:"0.00",DEBIT_CARD:"0.00"}},reconciliation:[]} as unknown as Report;
  const confirm=vi.fn();
  const view=(data:Report)=><Reconciliation report={data} store="Loja" fresh confirm={confirm} disabled={false}/>;
  const {rerender}=render(view(report));
  for(const field of screen.getAllByRole("textbox")) fireEvent.change(field,{target:{value:"0"}});
  rerender(view({...report,totals:{...report.totals,movementCount:2,depositAmount:"10.00",withdrawalAmount:"10.00"}}));
  expect(screen.getByText("Fechar turno").matches(":disabled")).toBe(true);
  fireEvent.click(screen.getByText("Revisei os lançamentos"));
  fireEvent.click(screen.getByText("Fechar turno"));
  expect(confirm).toHaveBeenCalledWith(expect.stringContaining("/close"),expect.objectContaining({
    countedAmounts:{CASH:"0.00",PIX:"0.00",CREDIT_CARD:"0.00",DEBIT_CARD:"0.00"}}),expect.any(String));
});
