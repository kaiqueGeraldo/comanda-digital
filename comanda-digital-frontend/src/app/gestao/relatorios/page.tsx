import {HistoryGuard} from "../history";
import {access} from "../../../access";
import {Retry} from "../../../retry";
import {Shell} from "../../../components/shell";
import {Dashboard} from "./dashboard";
import "./reports.css";

export default async function Page(){
  const user=await access("gestao");
  return user?<Shell user={{name:user.name,role:user.role,tenantName:user.tenantName}} path="/gestao/relatorios"><HistoryGuard/><Dashboard store={user.tenantName??""}/></Shell>:<Retry/>;
}
