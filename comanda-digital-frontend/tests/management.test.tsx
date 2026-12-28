// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, it, vi, expect } from "vitest";
import { Editor } from "../src/app/gestao/editor";
import { Management } from "../src/app/gestao/management";

beforeEach(()=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
});
afterEach(()=>{cleanup();vi.unstubAllGlobals();});

it("mantém a seleção de categoria da segunda página e converte o preço",async()=>{
  const api=vi.fn()
    .mockResolvedValueOnce(Response.json({items:[{id:"a",name:"Primeira"}],page:0,size:1,totalElements:2}))
    .mockResolvedValueOnce(Response.json({items:[{id:"b",name:"Segunda"}],page:1,size:1,totalElements:2}))
    .mockResolvedValueOnce(Response.json({},{status:201}));
  vi.stubGlobal("fetch",api);
  const finish=vi.fn();
  render(<Editor owner action={{resource:"products"}} finish={finish} />);
  fireEvent.click(await screen.findByText("Próxima"));
  await screen.findByText("Segunda");
  fireEvent.change(screen.getByLabelText("Categoria"),{target:{value:"b"}});
  fireEvent.change(screen.getByLabelText("Nome"),{target:{value:"Café"}});
  fireEvent.change(screen.getByLabelText("Preço (R$)"),{target:{value:"1.234,50"}});
  fireEvent.click(screen.getByText("Salvar"));
  await waitFor(()=>expect(finish).toHaveBeenCalledOnce());
  expect(JSON.parse(api.mock.lastCall?.[1].body)).toEqual({categoryId:"b",name:"Café",price:"1234.50",destination:"KITCHEN"});
});

it("mantém o gerente em leitura e recupera a consulta após falha",async()=>{
  vi.stubGlobal("fetch",vi.fn().mockRejectedValueOnce(new Error()).mockResolvedValueOnce(Response.json({
    displayName:"Loja",timezone:"America/Manaus",serviceFeePercentage:"10.00",businessDayStart:"05:00",
    pizzaPricingRule:"HIGHEST_PRICE",allowWaiterCloseOrder:false,version:0,
  })));
  render(<Management area="configuracoes" owner={false} />);
  fireEvent.click(await screen.findByText("Tentar novamente"));
  await screen.findByText("05:00");
  expect(screen.queryByRole("button")).toBeNull();
});

it("limita opções, bloqueia duplo envio e descarta a senha após timeout",async()=>{
  const pending=Promise.withResolvers<Response>();
  const api=vi.fn(()=>pending.promise);
  vi.stubGlobal("fetch",api);
  render(<Editor owner={false} action={{resource:"team"}} finish={vi.fn()} />);
  expect(screen.queryByText("Gerente")).toBeNull();
  const password=screen.getByLabelText("Senha temporária") as HTMLInputElement;
  fireEvent.change(password,{target:{value:"sentinel"}});
  fireEvent.change(screen.getByLabelText("Nome"),{target:{value:"Ana"}});
  fireEvent.change(screen.getByLabelText("E-mail"),{target:{value:"a@example.test"}});
  fireEvent.click(screen.getByText("Salvar"));
  fireEvent.submit(password.form!);
  pending.reject(new Error());
  await screen.findByText("Recarregar dados");
  expect(api).toHaveBeenCalledOnce();
  expect(password.value.length).toBe(0);
  expect(screen.queryByText("Salvar")).toBeNull();
});
