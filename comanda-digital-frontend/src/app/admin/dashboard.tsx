"use client";

import { useEffect, useRef, useState } from "react";
import { Shell } from "../../components/shell";
import { Toast, Badge } from "../../components/ui";
import type { Page, Summary, Tenant } from "../../contracts";
import { Editor, type Operation } from "./editor";

function Totals({ data }: { data: Summary }) {
  return <dl className="totals">
    <div><dt>Cadastradas</dt><dd>{data.totalTenants}</dd></div>
    <div><dt>Ativas</dt><dd>{data.activeTenants}</dd></div>
    <div><dt>Inativas</dt><dd>{data.inactiveTenants}</dd></div>
  </dl>;
}

function Units({ data, open, go }: {
  data: Page; open: (action: Operation) => void; go: (page: number) => void;
}) {
  const actions = (unit: Tenant) => <>
    <button onClick={() => open({ type:"edit", unit })}>Editar</button>
    <button onClick={() => open({ type:"status", unit })}>{unit.active ? "Desativar" : "Ativar"}</button>
  </>;
  if (!data.totalElements) return <p>Nenhuma unidade cadastrada. Use “Cadastrar unidade” para começar.</p>;
  return <>
    <table aria-label="Unidades cadastradas">
      <thead><tr><th>Unidade</th><th>Slug</th><th>Fuso horário</th><th>Situação</th><th>Ações</th></tr></thead>
      <tbody>{data.items.map(unit => <tr key={unit.id}>
        <th scope="row"><strong>{unit.displayName}</strong><br />{unit.name}</th>
        <td data-label="Slug">{unit.slug}</td>
        <td data-label="Fuso">{unit.timezone}</td>
        <td><Badge state={unit.active?"ACTIVE":"INACTIVE"}>{unit.active ? "Ativa" : "Inativa"}</Badge></td>
        <td><div className="actions">{actions(unit)}</div></td>
      </tr>)}</tbody>
    </table>
    <nav aria-label="Paginação">
      <button disabled={!data.page} onClick={() => go(data.page - 1)}>Anterior</button>
      Página {data.page + 1} de {Math.ceil(data.totalElements / data.size)}
      <button disabled={(data.page+1)*data.size >= data.totalElements} onClick={() => go(data.page + 1)}>Próxima</button>
    </nav>
  </>;
}

export function Dashboard({ name, companies = false }: { name: string; companies?: boolean }) {
  const [data, setData] = useState<Summary | Page | null>();
  const [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0);
  const [operation, open] = useState<Operation>();
  const [notice, notify] = useState("");
  const heading = useRef<HTMLHeadingElement>(null);
  useEffect(() => {
    const controller = new AbortController();
    const path = companies ? "/api/admin/tenants?page=" + page : "/api/admin/summary";
    fetch(path, { cache:"no-store", signal:controller.signal }).then(async response => {
      if (response.status === 401) return location.replace("/login");
      if (response.status === 403) return location.reload();
      if (!response.ok) throw new Error();
      const result = await response.json();
      if (!controller.signal.aborted) setData(result);
    }).catch(() => { if (!controller.signal.aborted) setData(null); });
    function restore(event: PageTransitionEvent) {
      if (event.persisted) location.reload();
    }
    window.addEventListener("pageshow", restore);
    return () => {
      controller.abort();
      window.removeEventListener("pageshow", restore);
    };
  }, [companies, page, revision]);

  function reload(index: number, message = "") {
    open(undefined);
    setData(undefined);
    notify(message);
    setPage(index);
    setRevision(value => value + 1);
    heading.current?.focus();
  }

  return <Shell user={{name,role:"ADMIN"}} path={companies?"/admin/empresas":"/admin"}>
    <div className="toolbar">
      <div><h1 ref={heading} tabIndex={-1}>{companies ? "Unidades" : "Resumo de unidades"}</h1><p className="subtitle">{companies?"Gerencie os dados e o acesso das unidades.":"Acompanhe a situação das unidades cadastradas."}</p></div>
      {companies ? <button className="primary" disabled={!data} onClick={() => open({type:"create"})}>Cadastrar unidade</button>
        : <a className="primary" href="/admin/empresas">Gerenciar unidades</a>}
    </div>
    {notice && <Toast>{notice}</Toast>}
    {data === undefined ? <p role="status">Carregando…</p> : !data ? <>
      <p role="alert">Não foi possível carregar os dados.</p>
      <button onClick={() => reload(page)}>Tentar novamente</button>
    </> : "items" in data ? <Units data={data} open={open} go={reload} /> : <Totals data={data} />}
    {operation && <Editor action={operation} cancel={() => open(undefined)}
      refresh={message => reload(operation.type === "create" ? 0 : page, message)} />}
  </Shell>;
}
