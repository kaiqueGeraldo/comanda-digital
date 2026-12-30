"use client";

import { useState, type ReactNode } from "react";
import {
  ChartColumn,
  CircleX,
  ArrowUpRight,
  BookOpen,
  Building2,
  ChefHat,
  CircleUserRound,
  Grid2X2,
  KeyRound,
  LayoutDashboard,
  Menu,
  Settings,
  Store,
  Users,
  Wallet,
  Utensils,
  type LucideIcon,
} from "lucide-react";
import { Logout } from "../components";
import { roles } from "../app/gestao/model";
import { Brand } from "./ui";
import { Modal } from "./ui/modal";

type Account = { name: string; role: string; tenantName?: string | null };
type Link = [string, string, LucideIcon, string?];
const management: Link[] = [
  ["/gestao", "Visão geral", LayoutDashboard],
  ["/gestao/cardapio", "Cardápio", BookOpen, "Organize categorias, preços e destinos de preparo."],
  ["/gestao/relatorios", "Relatórios", ChartColumn, "Confira vendas, recebimentos e turnos por período."],
  ["/gestao/cancelamentos", "Cancelamentos", CircleX, "Revise solicitações e consulte decisões."],
  ["/gestao/mesas", "Mesas", Grid2X2, "Cadastre mesas e defina a capacidade de cada uma."],
  ["/gestao/equipe", "Equipe", Users, "Gerencie os acessos e perfis da equipe."],
  ["/gestao/configuracoes", "Configurações", Settings, "Consulte as preferências e os horários da unidade."],
];
const operation: Link[] = [
  ["/salao", "Salão", Utensils, "Atenda mesas e balcão e acompanhe as entregas."],
  ["/cozinha", "Cozinha", ChefHat, "Veja a fila e atualize o preparo de cada item."],
  ["/caixa", "Caixa", Wallet, "Confira o consumo e registre pagamentos."],
];
const admin: Link[] = [
  ["/admin", "Visão geral", LayoutDashboard],
  ["/admin/empresas", "Unidades", Building2],
];

export function Shortcuts() {
  function cards(title: string, links: Link[]) {
    return (
      <nav aria-label={title}>
        <h2>{title}</h2>
        <div className="shortcuts">
          {links.map(([href, name, Icon, description]) => (
            <a key={href} href={href} className="card">
              <div className="row">
                <span>
                  <Icon />
                </span>
                <ArrowUpRight />
              </div>
              <strong>{name}</strong>
              <p>{description}</p>
            </a>
          ))}
        </div>
      </nav>
    );
  }
  return (
    <>
      {cards("Gestão da loja", management.slice(1))}
      {cards("Acessar operação", operation)}
    </>
  );
}

function Profile({ user }: { user: Account }) {
  return (
    <footer>
      <div className="profile">
        <CircleUserRound />
        <div>
          <strong>{user.name}</strong>
          <p>{roles[user.role] ?? "Administrador global"}</p>
        </div>
      </div>
      <a href="/alterar-senha">
        <KeyRound />
        Alterar senha
      </a>
      <Logout />
    </footer>
  );
}

export function AccountMenu({ user }: { user: Account }) {
  const [open, setOpen] = useState(false);
  return (
    <>
      <button aria-label="Minha conta" onClick={() => setOpen(true)}>
        <CircleUserRound />
      </button>
      {open && (
        <Modal title="Minha conta" dismiss={() => setOpen(false)} closeButton>
          {["OWNER", "MANAGER"].includes(user.role) && <a href="/gestao">← Voltar à gestão</a>}
          <Profile user={user} />
        </Modal>
      )}
    </>
  );
}

export function Shell({ user, path, children }: { user: Account; path: string; children: ReactNode }) {
  const [open, setOpen] = useState(false);
  const global = user.role === "ADMIN";
  const unit = user.tenantName ?? "Administração";
  const group = (title: string, links: Link[]) => (
    <nav aria-label={title}>
      <h3>{title}</h3>
      {links.map(([href, label, Icon]) => (
        <a key={href} href={href} aria-current={path === href ? "page" : undefined}>
          <Icon />
          {label}
        </a>
      ))}
    </nav>
  );
  const content = (
    <div className="sidebar">
      <div className="unit">
        <Store />
        {unit}
      </div>
      {global ? (
        group("Administração", admin)
      ) : (
        <>
          {["OWNER","MANAGER"].includes(user.role) && group("Gestão", management)}
          {group("Operação", user.role === "CASHIER" ? operation.slice(2) : operation)}
        </>
      )}
      <Profile user={user} />
    </div>
  );
  return (
    <div className="shell">
      <aside>
        <Brand />
        {content}
      </aside>
      <div className="mobile-bar">
        <button aria-label="Abrir menu" onClick={() => setOpen(true)}>
          <Menu />
        </button>
        <strong>{unit}</strong>
      </div>
      {open && (
        <Modal title="Comanda Digital" variant="drawer" closeButton dismiss={() => setOpen(false)}>
          {content}
        </Modal>
      )}
      <div className="workspace">{children}</div>
    </div>
  );
}
