// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { afterEach, expect, it, vi } from "vitest";
import { PizzaManagement } from "../src/app/gestao/pizza-management";

afterEach(()=>{
  cleanup();
  vi.unstubAllGlobals();
});

it("salva só as células alteradas, preserva a revisão entre páginas e mantém a edição em conflito",async()=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
  const product={id:"pizza",name:"Pizza",version:1,active:true,categoryActive:true,available:true};
  const sizes=["P","M","G","Família"].map((name,i)=>({id:"s"+i,name,active:true}));
  const flavor={id:"f",name:"Calabresa",active:true,version:4,
    prices:[{sizeId:"s0",price:"30.00"},{sizeId:"s3",price:"70.00"}]};
  const puts:unknown[]=[];
  vi.stubGlobal("fetch",async(path:string,init:RequestInit)=>{
    const {pathname,searchParams}=new URL(path,"http://localhost");
    if(pathname.endsWith("/pizza")) return Response.json(product);
    if(pathname.endsWith("/sizes")){
      const page=Number(searchParams.get("page"));
      const size=Number(searchParams.get("size")??20);
      return Response.json({items:sizes.slice(page*size,(page+1)*size),size,page,totalElements:4});
    }
    if(pathname.endsWith("/flavors")) return Response.json({items:[flavor],totalElements:1,page:0,size:20});
    if(pathname==="/api/store/products/pizza/flavors/f"&&init.method==="PUT"){
      puts.push(JSON.parse(String(init.body)));
      if(puts.length===3) return Response.json({code:"STALE_VERSION",message:"Outra pessoa alterou este cadastro."},{status:409});
      const prices=[{sizeId:"s0",price:"32.50"}];
      if(puts.length===1) prices.push(flavor.prices[1]);
      return Response.json({...flavor,prices,version:4+puts.length});
    }
    throw new Error("Requisição inesperada");
  });
  render(<PizzaManagement product={product} close={vi.fn()}/>);
  fireEvent.click(screen.getByText("Sabores"));
  await screen.findByText("Calabresa");
  fireEvent.click(screen.getByText("Editar"));
  const editor=within(screen.getByRole("dialog",{name:"Editar sabor"}));
  const small=await editor.findByLabelText<HTMLInputElement>("Preço · P");
  expect(editor.queryByRole("alert")).toBeNull();
  expect(small.hasAttribute("aria-describedby")).toBe(false);
  expect(editor.getAllByLabelText(/^Preço ·/)).toHaveLength(3);
  const next=editor.getByText("Próxima");
  const save=()=>fireEvent.click(editor.getByText("Salvar"));
  fireEvent.change(small,{target:{value:"32,50"}});
  expect(editor.getByText(/Salve antes de mudar de página/)).toBeTruthy();
  expect(next.matches(":disabled")).toBe(true);
  save();
  await waitFor(()=>expect(next.matches(":disabled")).toBe(false));
  expect(puts).toEqual([{name:"Calabresa",version:4,prices:[{sizeId:"s0",price:"32.50"}]}]);
  fireEvent.click(next);
  const family=await editor.findByLabelText<HTMLInputElement>("Preço · Família");
  expect(family.value).toBe("70,00");
  expect(editor.getAllByLabelText(/^Preço ·/)).toHaveLength(1);
  fireEvent.change(family,{target:{value:""}});
  save();
  await waitFor(()=>expect(editor.getByText("Anterior").matches(":disabled")).toBe(false));
  expect(puts[1]).toEqual({name:"Calabresa",version:5,prices:[{sizeId:"s3",unavailable:true}]});
  fireEvent.change(family,{target:{value:"0,00"}});
  save();
  const error=editor.getByRole("alert");
  expect(error.textContent).toContain("valor positivo");
  expect(family.getAttribute("aria-describedby")).toBe(error.id);
  expect(document.activeElement).toBe(family);
  expect(puts).toHaveLength(2);
  fireEvent.change(family,{target:{value:"65,90"}});
  save();
  await editor.findByText("Outra pessoa alterou este cadastro.");
  expect(puts[2]).toEqual({name:"Calabresa",version:6,prices:[{sizeId:"s3",price:"65.90"}]});
  expect(family.value).toBe("65,90");
  expect(family.matches(":disabled")).toBe(true);
  expect(editor.getByText("Recarregar dados")).toBeTruthy();
});
