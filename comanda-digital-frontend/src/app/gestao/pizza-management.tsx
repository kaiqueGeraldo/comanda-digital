import { useId, useRef, useState, type FormEvent } from "react";
import { Button, Input, Select, EmptyState, Badge, Toast } from "../../components/ui";
import { Modal } from "../../components/ui/modal";
import { Pager, useStore } from "./pagination";
import { decimal, localized, type Row, type Page } from "./model";

const tabs={sizes:"Tamanhos",flavors:"Sabores",options:"Bordas e adicionais"};
const singular={sizes:"tamanho",flavors:"sabor",options:"opção"};
type Section=keyof typeof tabs;
type Edit={row?:Row;status?:boolean};
export function PizzaManagement({product,close}:{product:Row;close:()=>void}){
  const [section,select]=useState<Section>("sizes");
  const [page,go]=useState(0);
  const [revision,refresh]=useState(0);
  const [edit,open]=useState<Edit>();
  const [message,announce]=useState("");
  const base="products/"+product.id;
  const {data,notice}=useStore<Page>(base+"/"+section+"?page="+page,revision);
  const parent=useStore<Row>(base,revision);
  return <Modal title={product.name!} dismiss={close} closeButton variant="sheet">
    <div className="stack">
      {parent.notice}
      {parent.data&&<p>{parent.data.available?"Disponível para venda":!parent.data.categoryActive?"Categoria inativa":
        !parent.data.active?"Produto inativo":"Cadastre um tamanho e um sabor com preço para começar a vender"}</p>}
      <div className="actions">{(Object.keys(tabs) as Section[]).map(key=>
        <button key={key} aria-pressed={section===key} className={key===section?"primary":""}
          onClick={()=>{select(key);go(0);announce("");}}>{tabs[key]}</button>)}</div>
      {message&&<Toast>{message}</Toast>}
      <Button onClick={()=>open({})}>Cadastrar {singular[section]}</Button>
      {notice}
      {data&&!data.items.length&&<EmptyState>Nenhum cadastro nesta página.</EmptyState>}
      {data?.items.map(row=><article className="card" key={row.id}>
        <strong>{row.name}</strong> <Badge state={row.active?"ACTIVE":"INACTIVE"}>{row.active?"Ativo":"Inativo"}</Badge>
        <p>{section==="sizes"?"Máximo de sabores · "+row.maxFlavors:
          (section==="options"?(row.kind==="CRUST"?"Borda · ":"Adicional · "):"")+row.prices!.length+" preço(s)"}</p>
        <div className="actions"><button onClick={()=>open({row})}>Editar</button>
          <button onClick={()=>open({row,status:true})}>{row.active?"Desativar":"Ativar"}</button></div>
      </article>)}
      {data&&<Pager data={data} setPage={go}/>}
    </div>
    {edit&&<ComponentEditor {...edit} section={section} base={base} finish={message=>{
      open(undefined);
      if(message!==undefined){refresh(revision+1);announce(message);}
    }}/>}
  </Modal>;
}

function ComponentEditor({row,status,section,base,finish}:Edit&{section:Section;base:string;finish:(message?:string)=>void}){
  const [busy,setBusy]=useState(false);
  const lock=useRef(false);
  const errorId=useId();
  const [error,fail]=useState("");
  const [reload,stale]=useState(false);
  const [page,go]=useState(0);
  const [current,setCurrent]=useState(row);
  const [values,set]=useState<Record<string,string>>({});
  const [saved,mark]=useState(false);
  const [name,rename]=useState(row?.name??"");
  const grid=!status&&section!=="sizes";
  const sizes=useStore<Page>(base+"/sizes?size=3&page="+page,0,grid);
  const original=new Map(current?.prices?.map(c=>[c.sizeId,c.price]));
  const changed=Object.entries(values).filter(([id,v])=>(v?decimal(v):undefined)!==original.get(id));
  const dirty=changed.length>0||name!==(current?.name??"");
  const verb=status?row?.active?"Desativar":"Ativar":current?"Editar":"Cadastrar";
  const close=()=>{if(!lock.current)finish(current!==row||reload?"":undefined);};
  async function submit(event:FormEvent<HTMLFormElement>){
    event.preventDefault();
    if(lock.current||reload) return;
    const form=event.currentTarget;
    const fields=new FormData(form);
    const body:Record<string,unknown>=status?{active:!row!.active}:{name};
    if(current) body.version=current.version;
    if(!status&&section==="sizes") body.maxFlavors=Number(fields.get("maxFlavors"));
    if(!status&&section==="options"&&!current) body.kind=fields.get("kind");
    if(grid){
      const prices=[];
      for(const [sizeId,value] of changed){
        const price=decimal(value);
        if(value&&(!price||price.length>15||section==="flavors"&&price==="0.00")){
          const field=form.elements.namedItem(sizeId) as HTMLInputElement;
          field.setAttribute("aria-invalid","true");
          field.focus();
          fail("Confira o preço. Use até duas casas decimais e valor positivo para sabores.");
          return;
        }
        prices.push(value?{sizeId,price}:{sizeId,unavailable:true});
      }
      body.prices=prices;
    }
    lock.current=true;setBusy(true);fail("");
    try{
      const response=await fetch("/api/store/"+base+"/"+section+(current?"/"+current.id:"")+(status?"/status":""),{
        method:status?"PATCH":current?"PUT":"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(body)});
      if(response.status===401) return location.replace("/login");
      if(response.status===403) return location.reload();
      if(response.status>=500) throw new Error();
      const data=await response.json();
      if(!response.ok){fail(data.message);stale(["STALE_VERSION","NOT_FOUND"].includes(data.code));return;}
      if(grid&&sizes.data!.totalElements>sizes.data!.size){
        setCurrent(data);set({});mark(true);
      }else finish("Cadastro atualizado.");
    }catch{fail("Resultado incerto. Recarregue os dados.");stale(true);}
    finally{lock.current=false;setBusy(false);}
  }
  return <Modal title={verb+" "+singular[section]} dismiss={close}>
    <form onSubmit={submit} className="stack">
      <fieldset disabled={busy||reload} className="stack">
        {status?<p>{verb} <strong>{row?.name}</strong>?</p>:<>
          <label>Nome<Input required maxLength={150} pattern="\S(.*\S)?" title="Use um nome sem espaços no início ou no fim." value={name} onChange={e=>rename(e.target.value)}/></label>
          {section==="sizes"&&<label>Máximo de sabores<Select name="maxFlavors" defaultValue={row?.maxFlavors??1}>
            {[1,2,3,4].map(n=><option key={n}>{n}</option>)}</Select></label>}
          {section==="options"&&!current&&<label>Tipo<Select name="kind"><option value="CRUST">Borda</option>
            <option value="ADDON">Adicional</option></Select></label>}
          {grid&&<>
            <p>Deixe em branco para indisponível. {section==="options"&&"0,00 é grátis."} Desativar um tamanho preserva o preço.</p>
            {sizes.notice}
            {sizes.data&&<>
              {!sizes.data.items.length&&<p>Sem tamanhos cadastrados.</p>}
              <table className="price-grid"><thead><tr>{sizes.data.items.map(s=><th key={s.id}>{s.name}{!s.active&&" (inativo)"}</th>)}</tr></thead>
                <tbody><tr>{sizes.data.items.map(s=>{
                  const id=s.id!,before=localized(original.get(id)),value=values[id]??before;
                  return <td key={id} data-label={s.name+(s.active?"":" (inativo)")}>
                    <Input name={id} aria-label={"Preço · "+s.name} inputMode="decimal" value={value} aria-describedby={error ? errorId : undefined}
                      onChange={e=>{e.target.removeAttribute("aria-invalid");set({...values,[id]:e.target.value});mark(false);}}/>
                    {before!==value&&<small>{before||"Indisponível"} → {value||"Indisponível"}</small>}
                  </td>;
                })}</tr></tbody></table>
              {sizes.data.totalElements>sizes.data.size&&<>
                {dirty&&<p>Salve antes de mudar de página.</p>}
                <fieldset disabled={dirty}><Pager data={sizes.data} setPage={go}/></fieldset>
              </>}
            </>}
          </>}
        </>}
      </fieldset>
      {saved&&<Toast>Preços salvos.</Toast>}
      {error && <p id={errorId} role="alert" className="error">{error}</p>}
      <div className="actions"><button type="button" disabled={busy} onClick={close}>{reload?"Recarregar dados":saved?"Concluir":"Cancelar"}</button>
        {!reload&&<Button type="submit" disabled={busy||grid&&!sizes.data}>{status?"Confirmar":"Salvar"}</Button>}</div>
    </form>
  </Modal>;
}
