import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("caixa");
  return user?<Workstation area="caixa" user={user}/>:<Retry/>;
}
