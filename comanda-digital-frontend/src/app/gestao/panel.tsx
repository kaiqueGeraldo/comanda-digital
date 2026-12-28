import { access } from "../../access";
import { Retry } from "../../retry";
import { Logout } from "../../components";
import { Management } from "./management";
import { HistoryGuard } from "./history";

const areas = {
  configuracoes:"Configurações da loja", equipe:"Equipe", mesas:"Mesas", cardapio:"Cardápio",
};

export async function Panel({ area }: { area?: keyof typeof areas }) {
  const user = await access("gestao");
  if (!user) return <Retry />;
  const owner = user.role === "OWNER";
  return <div className="admin store">
    <HistoryGuard />
    <nav aria-label="Conta">
      <div><strong>{user.tenantName}</strong><br />{user.name} · {owner ? "Proprietário" : "Gerente"}</div>
      <div className="actions"><a href="/alterar-senha">Alterar senha</a><Logout /></div>
    </nav>
    {area && <a href="/gestao">← Voltar à gestão</a>}
    <h1>{area ? areas[area] : "Gestão da loja"}</h1>
    {area ? <Management area={area} owner={owner} /> :
      <nav className="areas" aria-label="Gestão">{Object.entries(areas).map(([path,title]) =>
        <a key={path} href={"/gestao/"+path}>{title}<span aria-hidden>→</span></a>)}
        <a href="/salao">Salão<span aria-hidden>→</span></a>
        <a href="/cozinha">Cozinha<span aria-hidden>→</span></a>
        <a href="/caixa">Caixa<span aria-hidden>→</span></a></nav>}
  </div>;
}
