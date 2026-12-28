"use client";

import { type FormEvent, useEffect, useId, useRef, useState } from "react";
import type { Tenant } from "../../contracts";
import { Submit } from "../../components";

export type Operation = { type:"create"; unit?: undefined } | { type:"edit" | "status"; unit: Tenant };
type Problem = { code:string; message:string; fields?:Record<string,string> };
const zones = Intl.supportedValuesOf("timeZone").filter(zone =>
  zone.includes("/") && !zone.startsWith("Etc/") && !zone.startsWith("SystemV/"));

export function Editor({ action, cancel, refresh }: {
  action: Operation; cancel: () => void; refresh: (message?:string) => void;
}) {
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const lock = useRef(false);
  const [busy, setBusy] = useState(false);
  const [failure, setFailure] = useState<Problem>();
  const { type, unit } = action;
  const status = type === "status";
  const verb = status ? unit.active ? "Desativar" : "Ativar" : type === "create" ? "Cadastrar" : "Editar";
  const reload = failure && ["STALE_VERSION","INVALID_TRANSITION","UNCERTAIN","TENANT_NOT_FOUND"].includes(failure.code);

  useEffect(() => {
    const element = dialog.current!;
    element.showModal();
    return () => element.close();
  }, []);

  useEffect(() => {
    if (busy || !failure) return;
    const root = dialog.current!;
    const inputs = Array.from(root.querySelectorAll<HTMLInputElement>("input:enabled"));
    const invalid = inputs.find(input => failure.fields?.[input.name]);
    (invalid ?? root.querySelector<HTMLElement>('[role="alert"]'))?.focus();
  }, [failure, busy]);

  function clearPassword() {
    const password = dialog.current?.querySelector<HTMLInputElement>('input[type="password"]');
    if (password) password.value = "";
  }
  function close() {
    if (lock.current) return;
    clearPassword();
    dialog.current?.close();
    if (reload) refresh();
    else cancel();
  }
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (lock.current || reload) return;
    const form = event.currentTarget;
    const fields = Object.fromEntries(new FormData(form));
    const details = { name:fields.name, displayName:fields.displayName, slug:fields.slug, timezone:fields.timezone };
    const body = status ? { active:!unit.active, version:unit.version }
      : unit ? { ...details, version:unit.version }
      : { ...details, owner:{ name:fields["owner.name"], email:fields["owner.email"],
          temporaryPassword:fields["owner.temporaryPassword"] } };
    lock.current = true;
    setBusy(true);
    setFailure(undefined);
    try {
      const response = await fetch("/api/admin/tenants" + (unit ? "/" + unit.id : "") + (status ? "/status" : ""), {
        method:status ? "PATCH" : unit ? "PUT" : "POST",
        headers:{ "Content-Type":"application/json" }, body:JSON.stringify(body),
      });
      if (response.status === 401) return location.replace("/login");
      if (response.status === 403) return location.reload();
      if (response.ok) {
        clearPassword();
        dialog.current?.close();
        refresh(status ? unit.active ? "Unidade desativada." : "Unidade ativada."
          : unit ? "Unidade atualizada." : "Unidade cadastrada.");
        return;
      }
      if (response.status >= 500) throw new Error();
      const problem: Problem = await response.json();
      setFailure(problem);
    } catch {
      clearPassword();
      setFailure({code:"UNCERTAIN",message:"Resultado incerto. Recarregue os dados antes de tentar novamente."});
    } finally {
      lock.current = false;
      setBusy(false);
    }
  }

  function field(name:string, label:string, value = "", kind = "text") {
    const error = failure?.fields?.[name];
    return <div>
      <label htmlFor={name}>{label}</label>
      <input id={name} name={name} type={kind} defaultValue={value} required
        list={name === "timezone" ? "zones" : undefined}
        autoComplete={kind === "password" ? "new-password" : "off"}
        aria-invalid={!!error} aria-describedby={error ? name+"-error" : undefined} />
      {error && <p className="error" id={name+"-error"}>{error}</p>}
    </div>;
  }

  return <dialog ref={dialog} className="editor" aria-labelledby={titleId}
    onCancel={e => { e.preventDefault(); close(); }}>
    <h2 id={titleId}>{verb} unidade</h2>
    <form method="post" noValidate onSubmit={submit}>
      {status ? <p>{verb} <strong>{unit.displayName}</strong>?
        {unit.active && " Todos perderão o acesso e precisarão entrar novamente após a reativação."}</p> : <>
        <fieldset disabled={busy || reload}>
          <legend>Unidade</legend>
          {field("name","Nome cadastral",unit?.name)}
          {field("displayName","Nome de exibição",unit?.displayName)}
          {field("slug","Slug",unit?.slug)}
          {field("timezone","Fuso horário",unit?.timezone ?? "America/Sao_Paulo")}
          <datalist id="zones">{zones.map(zone => <option key={zone} value={zone} />)}</datalist>
        </fieldset>
        {!unit && <fieldset disabled={busy || reload}>
          <legend>Primeiro proprietário</legend>
          {field("owner.name","Nome do proprietário")}
          {field("owner.email","E-mail do proprietário","","email")}
          {field("owner.temporaryPassword","Senha temporária","","password")}
          <p>Use pelo menos 8 caracteres e até 72 bytes. A troca será obrigatória no primeiro acesso.</p>
        </fieldset>}
      </>}
      {failure && <p className="error" role="alert" tabIndex={-1}>{failure.message}</p>}
      <div className="actions">
        {reload ? <button type="button" className="primary" onClick={close}>Recarregar dados</button> : <>
          <button type="button" disabled={busy} onClick={close}>Cancelar</button>
          <Submit busy={busy}>{status ? "Confirmar" : "Salvar"}</Submit>
        </>}
      </div>
    </form>
  </dialog>;
}
