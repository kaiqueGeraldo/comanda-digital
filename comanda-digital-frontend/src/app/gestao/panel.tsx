import { access } from "../../access";
import { Retry } from "../../retry";
import { Shell, Shortcuts } from "../../components/shell";
import { Management } from "./management";
import { HistoryGuard } from "./history";

const areas = {
  configuracoes: "Configurações da loja",
  equipe: "Equipe",
  mesas: "Mesas",
  cardapio: "Cardápio",
};

export async function Panel({ area }: { area?: keyof typeof areas }) {
  const user = await access("gestao");
  if (!user) return <Retry />;
  const owner = user.role === "OWNER";
  const descriptions = {
    configuracoes: "Confira as regras da unidade e o início do dia operacional.",
    equipe: "Organize os perfis e acessos da equipe.",
    mesas: "Defina a identificação e a capacidade das mesas.",
    cardapio: "Organize as categorias e os produtos oferecidos na loja.",
  };
  return (
    <Shell
      user={{ name: user.name, role: user.role, tenantName: user.tenantName }}
      path={area ? "/gestao/" + area : "/gestao"}
    >
      <HistoryGuard />
      <h1>{area ? areas[area] : "Visão geral"}</h1>
      <p className="subtitle">
        {area ? descriptions[area] : "Olá, " + user.name + ". Escolha uma área para começar."}
      </p>
      {area ? <Management area={area} owner={owner} /> : <Shortcuts />}
    </Shell>
  );
}
