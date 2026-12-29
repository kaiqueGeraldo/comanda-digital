"use client";

import { type FormEvent, useEffect, useId, useRef, useState } from "react";
import { Submit } from "../../components";
import { type Action, type Page, type Row, decimal, localized, names, roles, rules, destinations } from "./model";
import { Pager, useStore } from "./pagination";

type Failure = {code:string; message:string; fields?:Record<string,string>};

function CategoryPicker({row,error}:{row?:Row; error?:string}) {
  const [page,setPage] = useState(0);
  const [choice,choose] = useState({id:row?.categoryId,name:row?.categoryName});
  const {data,notice} = useStore<Page>("categories?active=true&page="+page,0);
  return <div>
    <label htmlFor="categoryId">Categoria</label>
    <select name="categoryId" id="categoryId" value={choice.id ?? ""} aria-invalid={!!error}
      aria-describedby={error?"categoryId-error":undefined} onChange={event => {
        const selected = event.target.selectedOptions[0];
        choose({id:selected.value,name:selected.text});
      }}>
      <option value="">Escolha uma categoria</option>
      {choice.id && !data?.items.some(c => c.id===choice.id) && <option value={choice.id}>{choice.name}</option>}
      {data?.items.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
    </select>
    {error && <p className="error" id="categoryId-error">{error}</p>}
    {notice}
    {data && !data.totalElements && <p>Crie ou reative uma categoria para cadastrar produtos.</p>}
    {data && data.totalElements>data.size && <Pager data={data} setPage={setPage} />}
  </div>;
}

export function Editor({action,owner,finish}:{action:Action; owner:boolean; finish:(message?:string)=>void}) {
  const {resource,row,status} = action;
  const [type,chooseType]=useState(row?.type??"SIMPLE");
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const pending = useRef(false);
  const [busy,setBusy] = useState(false);
  const [failure,fail] = useState<Failure>();
  const [confirm,ask] = useState(false);
  const reload = failure && ["STALE_VERSION","UNCERTAIN","NOT_FOUND","INVALID_TRANSITION","CATEGORY_INACTIVE"].includes(failure.code);
  const verb = status ? row?.active ? "Desativar" : "Ativar" : row ? "Editar" : "Cadastrar";
  const target = row?.name ?? row?.label;

  useEffect(() => {
    const modal = dialog.current!;
    modal.showModal();
    return () => modal.close();
  },[]);
  useEffect(() => {
    const modal = dialog.current!;
    if (busy) return;
    if (failure) (modal.querySelector<HTMLElement>('[aria-invalid="true"]') ?? modal.querySelector<HTMLElement>('[role="alert"]'))?.focus();
    else if (confirm) modal.querySelector<HTMLElement>('[data-confirm]')?.focus();
  },[failure,busy,confirm]);

  function forget() {
    const password = dialog.current?.querySelector<HTMLInputElement>('input[type="password"]');
    if (password) password.value="";
  }
  function close(message?:string) {
    forget();
    dialog.current?.close();
    finish(message);
  }

  async function submit(event:FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (pending.current || reload) return;
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form));
    const body: Record<string,unknown> = status ? {active:!row!.active} : {...values};
    if (row) body.version=row.version;
    const fields:Record<string,string> = {};
    for (const [key,value] of Object.entries(values)) {
      const text = String(value);
      if (!text.trim()) fields[key]="Preencha este campo.";
      if (key === "price" || key === "serviceFeePercentage") {
        const amount = decimal(text);
        if (!amount || (key==="price" ? amount==="0.00" || amount.length>15 :
          amount.length>6 || (amount.length===6 && amount!=="100.00")))
          fields[key]=key==="price"?"Informe um preço positivo com até duas casas decimais.":"Informe de 0 a 100 com até duas casas decimais.";
        body[key]=amount;
      }
      if (key==="capacity") {
        if (!/^\d+$/.test(text) || Number(text)<1 || Number(text)>2147483647) fields[key]="Use um inteiro positivo até 2147483647.";
        body[key]=Number(text);
      }
    }
    if (resource==="settings") body.allowWaiterCloseOrder=values.allowWaiterCloseOrder==="true";
    if (Object.keys(fields).length) {
      forget();
      fail({code:"VALIDATION_ERROR",message:"Confira os dados informados.",fields});
      return;
    }
    if (!status && resource==="team" && row && !confirm &&
        (row.role!==values.role || row.email!==String(values.email).trim().toLowerCase())) {
      fail(undefined);
      ask(true);
      return;
    }
    pending.current=true;
    setBusy(true);
    fail(undefined);
    try {
      const path="/api/store/"+resource+(row?.id?"/"+row.id:"")+(status?"/status":"");
      const response=await fetch(path,{method:status?"PATCH":row?"PUT":"POST",
        headers:{"Content-Type":"application/json"},body:JSON.stringify(body)});
      if (response.status===401) return location.replace("/login");
      if (response.status===403) return location.reload();
      if (response.ok) return close(status?"Situação atualizada.":"Dados salvos.");
      if (response.status>=500) throw new Error();
      fail(await response.json());
    } catch {
      fail({code:"UNCERTAIN",message:"Resultado incerto. Recarregue os dados antes de tentar novamente."});
    } finally {
      forget();
      pending.current=false;
      setBusy(false);
      ask(false);
    }
  }

  function field(name:string,label:string,value?:string|number,options?:Record<string,string>) {
    const error=failure?.fields?.[name];
    const props={name,id:name,defaultValue:value,required:true,"aria-invalid":!!error,"aria-describedby":error?name+"-error":undefined};
    const password=name==="temporaryPassword";
    return <div>
      <label htmlFor={name}>{label}</label>
      {options ? <select {...props}>{Object.entries(options).map(([key,title]) => <option key={key} value={key}>{title}</option>)}</select> :
        <input {...props} type={password?"password":name==="email"?"email":name==="businessDayStart"?"time":"text"}
          inputMode={name==="capacity"?"numeric":["price","serviceFeePercentage"].includes(name)?"decimal":undefined}
          autoComplete={password?"new-password":"off"} />}
      {error && <p id={name+"-error"} className="error">{error}</p>}
    </div>;
  }

  return <dialog className="editor" ref={dialog} aria-labelledby={titleId} onCancel={event => {
    event.preventDefault();
    if (!pending.current) close(reload?"":undefined);
  }}>
    <h2 id={titleId}>{verb} {names[resource]}</h2>
    <form noValidate onSubmit={submit}>
      {status ? <p>{verb} <strong>{target}</strong>?
        {resource==="categories" && row?.active && " Os produtos desta categoria ficarão indisponíveis."}
        {resource==="team" && row?.active && " Todas as sessões desta pessoa serão encerradas."}</p> :
        <div className={confirm?"hidden":""}>
        <fieldset disabled={busy || reload}>
          {resource==="settings" ? <>
            <p>O primeiro pagamento fixa o percentual e a escolha de serviço. A permissão vale para as próximas operações do garçom. O novo corte só afeta lançamentos futuros.</p>
            {field("serviceFeePercentage","Taxa de serviço (%)",localized(row?.serviceFeePercentage))}
            {field("pizzaPricingRule","Preço da pizza",row?.pizzaPricingRule,rules)}
            {field("allowWaiterCloseOrder","Permitir que o garçom receba e feche a comanda",String(row?.allowWaiterCloseOrder),{false:"Não",true:"Sim"})}
            {field("businessDayStart","Início do dia operacional",row?.businessDayStart)}
          </> : resource==="tables" ? <>
            {field("label","Identificação",row?.label)}
            {field("capacity","Capacidade",row?.capacity)}
          </> : field("name","Nome",row?.name)}
          {resource==="team" && <>
            {field("email","E-mail",row?.email)}
            {field("role","Perfil",row?.role ?? "WAITER",Object.fromEntries(Object.entries(roles).filter(([key]) =>
              key!=="OWNER" && (key!=="MANAGER" || owner))))}
            {!row && <>{field("temporaryPassword","Senha temporária")}
              <p>Use pelo menos 8 caracteres e até 72 bytes. Entregue a senha fora do sistema. A troca será obrigatória no primeiro acesso.</p></>}
          </>}
          {resource==="products" && <>
            <CategoryPicker row={row} error={failure?.fields?.categoryId} />
            {field("destination","Destino",row?.destination,destinations)}
            {row?<p>{type==="PIZZA"?"Pizza":"Simples"}</p>:<label>Tipo<select name="type" value={type} onChange={e=>chooseType(e.target.value)}>
              <option value="SIMPLE">Simples</option><option value="PIZZA">Pizza</option></select></label>}
            {type==="SIMPLE"&&field("price","Preço (R$)",localized(row?.price))}
          </>}
        </fieldset>
        </div>}
      {confirm && <p tabIndex={-1} data-confirm>Alterar o perfil ou e-mail de {target} encerrará todas as sessões dessa pessoa.</p>}
      {failure && <p role="alert" tabIndex={-1} className="error">{failure.message}</p>}
      <div className="actions">
        {reload ? <button type="button" onClick={() => close("")}>Recarregar dados</button> : <>
          <button type="button" disabled={busy} onClick={() => close()}>Cancelar</button>
          <Submit busy={busy}>{status || confirm?"Confirmar":"Salvar"}</Submit>
        </>}
      </div>
    </form>
  </dialog>;
}
