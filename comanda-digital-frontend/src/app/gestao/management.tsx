"use client";

import { Badge, Toast, Select, EmptyState } from "../../components/ui";
import { Plus } from "lucide-react";
import { useState } from "react";
import type { Resource } from "../../store-contracts";
import { type Action, type Page, type Row, roles, names, rules, destinations, localized } from "./model";
import { Pager, useStore } from "./pagination";
import { PizzaManagement } from "./pizza-management";
import { Editor } from "./editor";

type Open = (action: Action) => void;

export function Management({ area, owner }: {area:string; owner:boolean}) {
  const [action,open] = useState<Action>();
  const [revision,refresh] = useState(0);
  const [toast,announce] = useState("");
  const props = {owner,revision,open:(next:Action) => { announce(""); open(next); }};
  return <>
    {toast && <Toast>{toast}</Toast>}
    {area === "configuracoes" ? <Settings {...props} /> : area === "cardapio" ? <>
      <h2>Categorias</h2><Collection {...props} resource="categories" />
      <h2>Produtos</h2><Collection {...props} resource="products" />
    </> : <Collection {...props} resource={area === "equipe" ? "team" : "tables"} />}
    {action && <Editor action={action} owner={owner} finish={message => {
      open(undefined);
      if (message !== undefined) { announce(message); refresh(revision+1); }
    }} />}
  </>;
}

type Props = { revision:number; owner:boolean; open:Open };

function Settings({revision,owner,open}: Props) {
  const {data:row,notice} = useStore<Row>("settings",revision);
  if (!row) return notice;
  return <>
    <p className="subtitle">Maior preço e Preço médio afetam apenas novos envios de pizza.</p>
    <div className="actions">{owner ? <button className="primary" onClick={() => open({resource:"settings",row})}>Editar configurações</button> :
      <p className="subtitle">Somente o proprietário pode editar as configurações.</p>}</div>
    <dl className="settings">
      <dt>Unidade</dt><dd>{row.displayName}</dd>
      <dt>Fuso horário</dt><dd>{row.timezone}</dd>
      <dt>Taxa de serviço (%)</dt><dd>{localized(row.serviceFeePercentage)}%</dd>
      <dt>Preço da pizza</dt><dd>{rules[row.pizzaPricingRule!]}</dd>
      <dt>Permitir que o garçom receba e feche a comanda</dt><dd>{row.allowWaiterCloseOrder?"Sim":"Não"}</dd>
      <dt>Início do dia operacional</dt><dd>{row.businessDayStart}</dd>
      <dt>Vigência</dt><dd>A primeira parcela fixa o serviço. A autorização do garçom vale a cada recebimento. Alterações do corte afetam somente novos lançamentos.</dd>
    </dl>

  </>;
}

const columns = {
  team:["E-mail","Perfil"], tables:["Capacidade"], categories:[], products:["Categoria","Preço","Destino"],
};
const listTitles = {team:"Equipe",tables:"Mesas",categories:"Categorias",products:"Produtos"};

function Collection({resource,revision,open}: Props & {resource:Exclude<Resource,"settings">}) {
  const [pizza,configure]=useState<Row>();
  const [changes,update]=useState(0);
  const [page,setPage] = useState(0);
  const [filter,setFilter] = useState("");
  const {data,notice} = useStore<Page>(resource+"?page="+page+(filter?"&active="+filter:""),revision+changes);
  const headers = columns[resource];
  return <>
    {pizza&&<PizzaManagement product={pizza} close={()=>{configure(undefined);update(changes+1);}}/>}
    <div className="toolbar">
      <button className="primary" onClick={() => open({resource})}><Plus/>Cadastrar {names[resource]}</button>
      <label>Situação <Select value={filter} onChange={e => {setFilter(e.target.value);setPage(0);}}>
        <option value="">Todas</option><option value="true">Ativos</option><option value="false">Inativos</option>
      </Select></label>
    </div>
    {notice}
    {data && <>
      {!data.items.length ? <EmptyState>Nenhum cadastro nesta página.</EmptyState> :
        <table aria-label={listTitles[resource]}><thead><tr>
          <th>{resource === "tables" ? "Identificação" : "Nome"}</th>
          {headers.map(title => <th key={title}>{title}</th>)}<th>Situação</th><th>Ações</th>
        </tr></thead><tbody>{data.items.map(row => {
          const values = resource === "team" ? [row.email,roles[row.role!]] : resource === "tables" ? [row.capacity] :
            resource === "products" ? [row.categoryName,row.type==="PIZZA"?"Pizza":"R$ "+localized(row.price),destinations[row.destination!]] : [];
          return <tr key={row.id}>
            <th scope="row">{row.label ?? row.name}
              {row.type==="PIZZA"&&row.active&&row.categoryActive&&!row.available&&<p>Cadastre um tamanho e um sabor com preço para começar a vender</p>}</th>
            {values.map((value,i) => <td key={headers[i]} data-label={headers[i]}>{value}</td>)}
            <td><Badge state={row.active?"ACTIVE":"INACTIVE"}>{row.active?"Ativo":"Inativo"}</Badge>
              {row.active && row.categoryActive === false && <p>Indisponível por categoria inativa</p>}</td>
            <td>{row.role !== "OWNER" && <div className="actions">
              {row.type==="PIZZA"&&<button onClick={()=>configure(row)}>Configurar pizza</button>}
              <button onClick={() => open({resource,row})}>Editar</button>
              <button onClick={() => open({resource,row,status:true})}>{row.active?"Desativar":"Ativar"}</button>
            </div>}</td>
          </tr>;
        })}</tbody></table>}
      <Pager data={data} setPage={setPage} />
    </>}
  </>;
}
